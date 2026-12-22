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
            at.setYaw(at.getYaw() + (float) c.getDouble("yaw", 0));   // pinned: the rig faces the viewer at the player's own yaw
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

    private ConfigurationSection cfg() {
        ConfigurationSection c = plugin.getConfig().getConfigurationSection("modules.pet-model");
        return c != null ? c : plugin.getConfig().createSection("modules.pet-model");
    }
}
