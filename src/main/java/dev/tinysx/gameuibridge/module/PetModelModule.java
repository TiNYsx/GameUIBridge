package dev.tinysx.gameuibridge.module;

import dev.hexacore.gameui.api.GameUIApiProvider;
import dev.hexacore.gameui.api.event.GuiCloseEvent;
import dev.hexacore.gameui.api.event.GuiOpenEvent;
import dev.hexacore.gameui.api.model.part.ScreenElementPart;
import dev.hexacore.gameui.api.model.pin.DisplayPinHandle;
import dev.hexacore.gameui.api.model.pin.DisplayPinMath;
import dev.hexacore.gameui.api.model.pin.DisplayPinRequest;
import dev.tinysx.gameuibridge.GameUIBridge;
import kr.toxicity.model.api.BetterModel;
import kr.toxicity.model.api.bukkit.platform.BukkitAdapter;
import kr.toxicity.model.api.data.renderer.ModelRenderer;
import kr.toxicity.model.api.nms.ModelDisplay;
import kr.toxicity.model.api.tracker.DummyTracker;
import kr.toxicity.model.api.tracker.TrackerModifier;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.OfflinePlayer;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.scheduler.BukkitTask;

import java.io.File;
import java.nio.file.Files;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * The active MCPets pet's own 3D model (BetterModel, animated) on a GameUI screen, in the box of an element with the
 * id {@code gub_pet_model}. MCPets pet -> its MythicMob -> the BetterModel model the mob's skills put on it.
 * The model is pinned to the screen with GameUI's DisplayPinApi and only the viewer sees it.
 * <ul>
 *   <li>{@code %gub_petmodel_shown%} - yes while the model is on the viewer's screen (screens hide their picture then)</li>
 * </ul>
 */
public final class PetModelModule implements BridgeModule, Listener {

    public static final String MARKER = "gub_pet_model";

    private record Shown(String screen, String pet, DummyTracker tracker, DisplayPinHandle pin) {}

    private GameUIBridge plugin;
    private final Map<UUID, Shown> shown = new HashMap<>();
    private final Map<UUID, ScreenElementPart> boxes = new HashMap<>();
    private final Map<UUID, String> screens = new HashMap<>();
    private final Map<String, Integer> clipWindows = new HashMap<>();
    /** BetterModel model per MythicMob type, read from MythicMobs' mob files */
    private final Map<String, String> mobModels = new HashMap<>();
    /** model height (blocks) and lowest point, per model name, from the .bbmodel */
    private final Map<String, double[]> sizes = new HashMap<>();
    private BukkitTask ticker;
    /** pets whose model is in GameUI's contents/items as gub_pet_<pet id> (an ITEM element can show it) */
    private final Set<String> icons = new HashSet<>();

    @Override public String id() { return "petmodel"; }
    @Override public String configKey() { return "pet-model"; }
    @Override public String requiredPlugin() { return "BetterModel"; }

    @Override
    public void enable(GameUIBridge plugin) {
        this.plugin = plugin;
        if (!Bukkit.getPluginManager().isPluginEnabled("MCPets")) return;
        Bukkit.getPluginManager().registerEvents(this, plugin);
        readMobModels();
        registerClips();
        icons.clear(); icons.addAll(EARLY_ICONS);
        // the pet can change while the screen is open (summon / send back): look every half second
        ticker = Bukkit.getScheduler().runTaskTimer(plugin, this::tick, 10L, 10L);
    }

    @Override
    public void disable() {
        HandlerList.unregisterAll(this);
        if (ticker != null) ticker.cancel();
        for (UUID id : new ArrayList<>(shown.keySet())) clear(id);
        boxes.clear();
        screens.clear();
    }

    @Override
    public String placeholder(OfflinePlayer player, String params) {
        if (player == null) return null;
        if (params.equalsIgnoreCase("shown")) return shown.containsKey(player.getUniqueId()) ? "yes" : "no";
        if (params.toLowerCase(Locale.ROOT).startsWith("icon_")) return icons.contains(params.substring(5).toLowerCase(Locale.ROOT)) ? "yes" : "no";
        return null;
    }

    @Override public boolean action(Player player, String[] args) { return false; }

    @EventHandler
    public void onOpen(GuiOpenEvent e) {
        Player p = e.getPlayer();
        clear(p.getUniqueId());
        boxes.remove(p.getUniqueId());
        screens.remove(p.getUniqueId());
        if (e.getCustomGui() == null) return;
        for (ScreenElementPart part : e.getCustomGui().getElements()) {
            if (MARKER.equals(part.getId())) {
                boxes.put(p.getUniqueId(), part);
                screens.put(p.getUniqueId(), e.getScreenId());
                Bukkit.getScheduler().runTask(plugin, () -> update(p));   // the screen is still being built
                return;
            }
        }
    }

    @EventHandler
    public void onClose(GuiCloseEvent e) {
        UUID id = e.getPlayer().getUniqueId();
        if (!Objects.equals(screens.get(id), e.getScreenId())) return;
        clear(id);
        boxes.remove(id);
        screens.remove(id);
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent e) {
        UUID id = e.getPlayer().getUniqueId();
        clear(id);
        boxes.remove(id);
        screens.remove(id);
    }

    private void tick() {
        for (UUID id : new ArrayList<>(boxes.keySet())) {
            Player p = Bukkit.getPlayer(id);
            if (p == null) { clear(id); boxes.remove(id); screens.remove(id); continue; }
            update(p);
        }
    }

    /** show the model of the player's active pet (or nothing), if it is not shown already */
    private void update(Player p) {
        UUID id = p.getUniqueId();
        ScreenElementPart box = boxes.get(id);
        if (box == null || !p.isOnline()) return;
        String pet = activePet(p);
        Shown s = shown.get(id);
        if (s != null && Objects.equals(s.pet(), pet) && s.pin().alive() && !s.tracker().isClosed()) return;
        clear(id);
        if (pet == null) return;
        String model = modelOf(pet);
        if (model == null) return;
        ModelRenderer renderer = BetterModel.modelOrNull(model);
        if (renderer == null) return;
        var gui = GameUIApiProvider.find().orElse(null);
        var pins = gui == null ? null : gui.getDisplayPinApi();
        if (pins == null) return;
        ConfigurationSection c = cfg();
        try {
            double[] sz = size(model);                    // {height, lowest y} in blocks
            double h = Math.max(0.1, sz[0]);
            double heightPx = box.getHeight() * c.getDouble("fill", 0.8);   // how tall the model is drawn
            double dist = Math.max(DisplayPinMath.MIN_VIEW_DISTANCE, Math.min(DisplayPinMath.MAX_VIEW_DISTANCE, c.getDouble("view-distance", 6)));
            // measured in game: a pinned BetterModel rig draws `calibration` times the height DisplayPinMath gives,
            // with its feet `feet-correction` of its drawn height above screenY
            double drawn = DisplayPinMath.heightPxFor(h, dist) * c.getDouble("calibration", 0.741);
            float scale = (float) (heightPx / drawn);
            double bottom = box.getY() - box.getHeight() / 2.0 + box.getHeight() * c.getDouble("feet", 0.1);
            double feet = bottom - sz[1] / h * heightPx - c.getDouble("feet-correction", 0.283) * heightPx;
            // the dummy stands near the viewer (the pin draws it on the screen wherever it is), facing them
            Location at = p.getLocation().clone();
            at.setPitch(0);
            at.setYaw((float) c.getDouble("yaw", 0));   // a pinned rig shows its world turn whatever way the player looks: yaw 0 faces the viewer
            DummyTracker tracker = renderer.create(BukkitAdapter.adapt(at), TrackerModifier.DEFAULT);
            tracker.scaler(kr.toxicity.model.api.tracker.ModelScaler.value(scale));
            Set<Integer> ids = new HashSet<>();
            tracker.displays().map(ModelDisplay::id).forEach(ids::add);
            DisplayPinRequest.DisplayPinRequestBuilder b = DisplayPinRequest.builder()
                    .entityIds(ids)
                    .screenX(box.getX() + c.getDouble("offset-x", 0))
                    .screenY(feet + c.getDouble("offset-y", 0))
                    .viewDistance(dist);
            int clip = c.getBoolean("clip", true) ? clipFor(box.getX(), box.getY(), box.getWidth(), box.getHeight()) : 0;
            if (clip > 0) b.clipWindow(clip);
            DisplayPinHandle pin = pins.pin(p, b.build());      // before the spawn packets go out
            tracker.spawn(BukkitAdapter.adapt(p));
            String anim = c.getString("animation", "idle");
            if (anim != null && !anim.isBlank()) tracker.animate(anim);
            shown.put(id, new Shown(screens.get(id), pet, tracker, pin));
            if (c.getBoolean("debug", false))
                plugin.getLogger().info("pet model " + model + " for " + p.getName() + ": " + ids.size() + " bones, height "
                        + sz[0] + " blocks, scale " + scale + ", view distance " + dist + ", feet y " + feet + ", clip " + clip);
        } catch (Throwable t) {
            plugin.getLogger().warning("Could not show the pet model " + model + ": " + t);
        }
    }

    private void clear(UUID id) {
        Shown s = shown.remove(id);
        if (s == null) return;
        try { s.pin().release(); } catch (Throwable ignored) {}
        try { s.tracker().close(); } catch (Throwable ignored) {}
    }

    private static String activePet(Player p) {
        try {
            var active = fr.nocsy.mcpets.data.Pet.getActivePetsForOwner(p.getUniqueId());
            if (active == null) return null;
            for (var pet : active) if (pet.isStillHere()) return pet.getId();
        } catch (Throwable ignored) {}
        return null;
    }

    /** pet id -> BetterModel model: pet-model.models.<pet id> in config.yml, else via the pet's MythicMob */
    private String modelOf(String pet) {
        String set = cfg().getString("models." + pet);
        if (set != null && !set.isBlank()) return set;
        try {
            var p = fr.nocsy.mcpets.data.Pet.getFromId(pet);
            String mob = p == null ? null : p.getMythicMobName();
            if (mob == null) return BetterModel.modelOrNull(pet) != null ? pet : null;
            String m = mobModels.get(mob.toLowerCase(Locale.ROOT));
            if (m != null) return m;
            return BetterModel.modelOrNull(mob) != null ? mob : null;
        } catch (Throwable t) {
            return null;
        }
    }

    private static final Pattern MODEL_SKILL = Pattern.compile("model\\{[^}]*?\\b(?:mid|m|model|modelid)=([A-Za-z0-9_\\-]+)", Pattern.CASE_INSENSITIVE);

    /** MythicMobs mob files: <mob>: { Skills: [ - model{m=<model>} ... ] } */
    private void readMobModels() {
        mobModels.clear();
        File dir = new File(plugin.getDataFolder().getParentFile(), "MythicMobs");
        if (!dir.isDirectory()) return;
        try (var files = Files.walk(dir.toPath())) {
            files.filter(f -> f.toString().endsWith(".yml")).forEach(f -> {
                try {
                    var y = org.bukkit.configuration.file.YamlConfiguration.loadConfiguration(f.toFile());
                    for (String mob : y.getKeys(false)) {
                        if (!y.isConfigurationSection(mob) || !y.isList(mob + ".Skills")) continue;
                        for (Object skill : y.getList(mob + ".Skills", List.of())) {
                            Matcher m = MODEL_SKILL.matcher(String.valueOf(skill));
                            if (m.find()) { mobModels.putIfAbsent(mob.toLowerCase(Locale.ROOT), m.group(1)); break; }
                        }
                    }
                } catch (Throwable ignored) {}
            });
        } catch (Exception e) {
            plugin.getLogger().warning("Could not read MythicMobs' mob files: " + e);
        }
    }

    /** {height, lowest y} in blocks, from the model's .bbmodel in BetterModel's models folder (fallback: 2 blocks) */
    private double[] size(String model) {
        return sizes.computeIfAbsent(model, k -> {
            double[] fallback = {cfg().getDouble("height-blocks", 2.0), 0};
            File dir = new File(plugin.getDataFolder().getParentFile(), "BetterModel/models");
            if (!dir.isDirectory()) return fallback;
            try (var files = Files.walk(dir.toPath())) {
                var f = files.filter(x -> x.getFileName().toString().equalsIgnoreCase(k + ".bbmodel")).findFirst().orElse(null);
                if (f == null) return fallback;
                var json = com.google.gson.JsonParser.parseString(Files.readString(f)).getAsJsonObject();
                double lo = Double.MAX_VALUE, hi = -Double.MAX_VALUE;
                for (var el : json.getAsJsonArray("elements")) {
                    var o = el.getAsJsonObject();
                    if (!o.has("from") || !o.has("to")) continue;
                    double inf = o.has("inflate") ? o.get("inflate").getAsDouble() : 0;
                    double a = o.getAsJsonArray("from").get(1).getAsDouble(), b = o.getAsJsonArray("to").get(1).getAsDouble();
                    lo = Math.min(lo, Math.min(a, b) - inf);
                    hi = Math.max(hi, Math.max(a, b) + inf);
                }
                if (lo == Double.MAX_VALUE) return fallback;
                return new double[]{(hi - lo) / 16.0, lo / 16.0};
            } catch (Exception e) {
                return fallback;
            }
        });
    }

    /** clip windows are baked into GameUI's pack: register one per gub_pet_model box in GameUI's screen files now */
    private void registerClips() {
        try {
            var gui = GameUIApiProvider.find().orElse(null);
            if (gui == null || gui.getDisplayPinApi() == null || !cfg().getBoolean("clip", true)) return;
            File dir = new File(plugin.getDataFolder().getParentFile(), "GameUI/screen");
            File[] files = dir.listFiles((d, n) -> n.endsWith(".yml"));
            if (files == null) return;
            for (File f : files) {
                var y = org.bukkit.configuration.file.YamlConfiguration.loadConfiguration(f);
                for (Map<?, ?> el : y.getMapList("elements")) {
                    if (!MARKER.equals(String.valueOf(el.get("id")))) continue;
                    Map<?, ?> pos = (Map<?, ?>) el.get("position"), size = (Map<?, ?>) el.get("size");
                    if (pos == null || size == null) continue;
                    clipFor(((Number) pos.get("x")).doubleValue(), ((Number) pos.get("y")).doubleValue(),
                            ((Number) size.get("width")).doubleValue(), ((Number) size.get("height")).doubleValue());
                }
            }
        } catch (Throwable t) {
            plugin.getLogger().warning("Could not register the pet model clip windows: " + t);
        }
    }

    private int clipFor(double x, double y, double w, double h) {
        String key = Math.round(x) + "," + Math.round(y) + "," + Math.round(w) + "," + Math.round(h);
        Integer n = clipWindows.get(key);
        if (n != null) return n;
        var gui = GameUIApiProvider.find().orElse(null);
        if (gui == null || gui.getDisplayPinApi() == null) return 0;
        n = gui.getDisplayPinApi().registerClipWindow(x, y, w, h);
        clipWindows.put(key, n);
        return n;
    }

    /**
     * Each pet's model as a GameUI item model, contents/items/gub_pet_<pet id>.bbmodel, so screens can show the real
     * model standing still (ITEM itemId gub_pet_<pet id>) instead of a picture. Written before GameUI builds its pack
     * (first tick); the model is moved and scaled into the box item models may use and turned to face the viewer.
     */
    /** pets written in onLoad (before GameUI reads its contents folder) */
    private static final Set<String> EARLY_ICONS = new HashSet<>();

    /** GameUIBridge.onLoad: before any plugin enables, so GameUI's first pack has the models */
    public static void writeIconModelsEarly(GameUIBridge plugin) {
        PetModelModule m = new PetModelModule();
        m.plugin = plugin;
        if (!new File(plugin.getDataFolder().getParentFile(), "BetterModel").isDirectory()) return;
        m.readMobModels();
        m.writeIconModels();
        EARLY_ICONS.clear(); EARLY_ICONS.addAll(m.icons);
    }

    private void writeIconModels() {
        icons.clear();
        if (!cfg().getBoolean("icons", true)) return;
        File out = new File(plugin.getDataFolder().getParentFile(), "GameUI/contents/items");
        File models = new File(plugin.getDataFolder().getParentFile(), "BetterModel/models");
        try {
            for (var pe : petMobs().entrySet()) {          // MCPets loads its pets after us: read its files
                String id = pe.getKey();
                String set = cfg().getString("models." + id);
                String model = set != null && !set.isBlank() ? set : mobModels.getOrDefault(pe.getValue().toLowerCase(Locale.ROOT), pe.getValue());
                if (model == null) continue;
                File src = findModel(models, model);
                if (src == null) continue;
                var json = com.google.gson.JsonParser.parseString(Files.readString(src.toPath())).getAsJsonObject();
                fitBox(json);
                var display = new com.google.gson.JsonObject(); var gui = new com.google.gson.JsonObject(); var rot = new com.google.gson.JsonArray();
                rot.add(0); rot.add(180 + cfg().getDouble("icon-yaw", 0)); rot.add(0);
                gui.add("rotation", rot); display.add("gui", gui); json.add("display", display);
                String text = json.toString();
                out.mkdirs();
                File dst = new File(out, "gub_pet_" + id.toLowerCase(Locale.ROOT) + ".bbmodel");
                if (!dst.isFile() || !Files.readString(dst.toPath()).equals(text)) Files.writeString(dst.toPath(), text);
                icons.add(id.toLowerCase(Locale.ROOT));
            }
            if (!icons.isEmpty()) plugin.getLogger().info("Pet icon models in GameUI/contents/items: " + icons);
        } catch (Throwable t) {
            plugin.getLogger().warning("Could not write the pet icon models: " + t);
        }
    }

    /** pet id -> MythicMob, from MCPets' pet files */
    private Map<String, String> petMobs() {
        Map<String, String> out = new LinkedHashMap<>();
        File dir = new File(plugin.getDataFolder().getParentFile(), "MCPets/Pets");
        if (!dir.isDirectory()) return out;
        try (var files = Files.walk(dir.toPath())) {
            files.filter(f -> f.toString().endsWith(".yml")).sorted().forEach(f -> {
                var y = org.bukkit.configuration.file.YamlConfiguration.loadConfiguration(f.toFile());
                String id = y.getString("Id"), mob = y.getString("MythicMob");
                if (id != null && mob != null) out.put(id, mob);
            });
        } catch (Exception ignored) {}
        return out;
    }

    private static File findModel(File dir, String name) {
        if (!dir.isDirectory()) return null;
        try (var files = Files.walk(dir.toPath())) {
            return files.filter(f -> f.getFileName().toString().equalsIgnoreCase(name + ".bbmodel")).map(java.nio.file.Path::toFile).findFirst().orElse(null);
        } catch (Exception e) {
            return null;
        }
    }

    /** move/scale every cube into the [-16, 32] box item models may use (as tools/pets_models.py fit_box) */
    private static void fitBox(com.google.gson.JsonObject d) {
        var els = d.getAsJsonArray("elements");
        if (els == null) return;
        double[] mn = {1e9, 1e9, 1e9}, mx = {-1e9, -1e9, -1e9};
        for (var e : els) {
            var o = e.getAsJsonObject();
            if (!o.has("from") || !o.has("to")) continue;
            double inf = o.has("inflate") ? o.get("inflate").getAsDouble() : 0;
            for (int i = 0; i < 3; i++) {
                double a = o.getAsJsonArray("from").get(i).getAsDouble(), b = o.getAsJsonArray("to").get(i).getAsDouble();
                mn[i] = Math.min(mn[i], Math.min(a, b) - inf); mx[i] = Math.max(mx[i], Math.max(a, b) + inf);
            }
        }
        double ext = Math.max(mx[0] - mn[0], Math.max(mx[1] - mn[1], mx[2] - mn[2]));
        if (ext <= 0) return;
        double k = Math.min(1.0, (48.0 - 1.0) / ext) * 0.9;        // rotated cubes can poke out: a little smaller
        double[] c = {(mn[0] + mx[0]) / 2, (mn[1] + mx[1]) / 2, (mn[2] + mx[2]) / 2};
        java.util.function.Consumer<com.google.gson.JsonObject> move = o -> {
            for (String key : new String[]{"from", "to", "origin"}) {
                if (!o.has(key) || !o.get(key).isJsonArray() || o.getAsJsonArray(key).size() != 3) continue;
                var a = o.getAsJsonArray(key); var b = new com.google.gson.JsonArray();
                for (int i = 0; i < 3; i++) b.add((a.get(i).getAsDouble() - c[i]) * k + 8.0);
                o.add(key, b);
            }
            if (o.has("inflate")) o.addProperty("inflate", o.get("inflate").getAsDouble() * k);
        };
        for (var e : els) move.accept(e.getAsJsonObject());
        if (d.has("groups") && d.get("groups").isJsonArray()) {
            for (var g : d.getAsJsonArray("groups")) if (g.isJsonObject()) moveOrigin(g.getAsJsonObject(), c, k);
        } else if (d.has("outliner") && d.get("outliner").isJsonArray()) {
            for (var g : d.getAsJsonArray("outliner")) walk(g, c, k);
        }
    }

    private static void moveOrigin(com.google.gson.JsonObject o, double[] c, double k) {
        if (!o.has("origin") || !o.get("origin").isJsonArray() || o.getAsJsonArray("origin").size() != 3) return;
        var a = o.getAsJsonArray("origin"); var b = new com.google.gson.JsonArray();
        for (int i = 0; i < 3; i++) b.add((a.get(i).getAsDouble() - c[i]) * k + 8.0);
        o.add("origin", b);
    }

    private static void walk(com.google.gson.JsonElement n, double[] c, double k) {
        if (!n.isJsonObject()) return;
        moveOrigin(n.getAsJsonObject(), c, k);
        var ch = n.getAsJsonObject().get("children");
        if (ch != null && ch.isJsonArray()) for (var x : ch.getAsJsonArray()) walk(x, c, k);
    }

    private ConfigurationSection cfg() {
        ConfigurationSection c = plugin.getConfig().getConfigurationSection("modules.pet-model");
        return c != null ? c : plugin.getConfig().createSection("modules.pet-model");
    }
}
