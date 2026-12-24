package dev.tinysx.gameuibridge.module;

import dev.hexacore.gameui.api.GameUIApiProvider;
import dev.hexacore.gameui.api.event.GuiCloseEvent;
import dev.hexacore.gameui.api.event.GuiOpenEvent;
import dev.hexacore.gameui.api.model.display.ItemContext;
import dev.hexacore.gameui.api.model.part.ScreenElementPart;
import dev.hexacore.gameui.api.model.playerdisplay.PlayerDisplayAttachment;
import dev.hexacore.gameui.api.model.playerdisplay.PlayerDisplayHandle;
import dev.hexacore.gameui.api.model.playerdisplay.PlayerPart;
import dev.hexacore.gameui.api.model.playerdisplay.PlayerPreviewRequest;
import dev.tinysx.gameuibridge.GameUIBridge;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.ItemStack;
import org.joml.Vector3f;

import java.util.*;

/**
 * Player preview: the player's own model, wearing their cosmetics, on any GameUI screen that has an
 * element with the id {@code gub_preview} (its box sets where the model stands).
 * <ul>
 *   <li>{@code /gub preview refresh} - put the worn cosmetics on again (after wearing / taking one off)</li>
 *   <li>{@code /gub preview turn} - turn the model around</li>
 * </ul>
 * Worn cosmetics come from CosmeticsCore, HMCCosmetics or MythicCosmetics, whichever is installed.
 * <p>An element with the id {@code gub_profile} shows a profile picture instead: the player of
 * {@code profile.player} (default {@code %player_name@target%}, i.e. the player a profile screen is about),
 * standing still and facing the camera, cut off at the screen's scroll window {@code profile.clip-window}.
 */
public final class PreviewModule implements BridgeModule, Listener {

    public static final String MARKER = "gub_preview";
    /** profile picture: the (target) player from the waist up, facing the camera, cut at a scroll window */
    public static final String MARKER_PROFILE = "gub_profile";

    private record Shown(String screen, PlayerDisplayHandle handle, float[] yaw) {}

    private GameUIBridge plugin;
    private final Map<UUID, Shown> shown = new HashMap<>();
    /** clip windows registered for gub_profile boxes, by "x,y,w,h" (GameUI bakes them into its resource pack) */
    private final Map<String, Integer> clipWindows = new HashMap<>();
    /** profile boxes on screen now, by viewer: x, y, w, h (canvas px, y up) - where a drag turns the model */
    private final Map<UUID, double[]> profileBox = new HashMap<>();
    /** a drag in progress, by viewer: start x, model yaw at the start */
    private final Map<UUID, double[]> dragging = new HashMap<>();
    private org.bukkit.scheduler.BukkitTask dragTask;

    @Override public String id() { return "preview"; }
    @Override public String configKey() { return "preview"; }
    @Override public String requiredPlugin() { return "GameUI"; }

    @Override
    public void enable(GameUIBridge plugin) {
        this.plugin = plugin;
        Bukkit.getPluginManager().registerEvents(this, plugin);
        registerProfileClips();
        registerDrag();
    }

    /**
     * Turn the model by dragging (GameUI DragHandler): hold the left mouse button on the gub_preview / gub_profile box
     * and move; the model turns by how far the cursor moved (drag-speed = degrees per canvas px, modules.preview.drag /
     * profile.drag). Cosmetics are attached to the model and turn with it. Every opening starts at the default view
     * again (the model is spawned new). GameUI only follows a held mouse button on screens that have a turnable
     * PLAYER element, so a screen with a draggable preview needs one (tiny, placed off the screen: a PLAYER is drawn
     * over the art at any layer).
     */
    private void registerDrag() {
        // GameUI's DragApi may not be ready while plugins enable: register a moment later (and say so)
        dragTask = Bukkit.getScheduler().runTaskLater(plugin, () -> {
            try {
                var api = GameUIApiProvider.find().map(GameUIApiProvider::getDragApi).orElse(null);
                if (api == null) { plugin.getLogger().warning("Preview drag: GameUI has no DragApi"); return; }
                api.addDragHandler(new dev.hexacore.gameui.api.drag.DragHandler() {
                    @Override public boolean canHandle(Player p, dev.hexacore.gameui.api.item.AbstractDisplayItem item, double x, double y) {
                        double[] b = profileBox.get(p.getUniqueId()); Shown s = shown.get(p.getUniqueId());
                        if (b == null || s == null || !s.handle().alive()) return false;
                        ConfigurationSection c = b[4] == 1 ? cfg().getConfigurationSection("profile") : cfg();
                        if (c != null && !c.getBoolean("drag", true)) return false;
                        boolean in = inBox(b, x, y) || inBox(b, x, 1080 - y);
                        if (cfg().getBoolean("debug", false)) plugin.getLogger().info("drag? x=" + x + " y=" + y + " box " + b[0] + "," + b[1] + " in=" + in);
                        return in;
                    }
                    @Override public void onStart(Player p, dev.hexacore.gameui.api.item.AbstractDisplayItem item, double x, double y) {
                        Shown s = shown.get(p.getUniqueId());
                        if (s != null) dragging.put(p.getUniqueId(), new double[]{x, s.yaw()[0]});
                    }
                    @Override public void onDrag(Player p, dev.hexacore.gameui.api.item.AbstractDisplayItem item, double x, double y) {
                        double[] d = dragging.get(p.getUniqueId()); Shown s = shown.get(p.getUniqueId()); double[] b = profileBox.get(p.getUniqueId());
                        if (d == null || s == null || b == null || !s.handle().alive()) return;
                        ConfigurationSection c = b[4] == 1 ? cfg().getConfigurationSection("profile") : cfg();
                        double speed = c == null ? 0.6 : c.getDouble("drag-speed", 0.6);
                        float yaw = (float) (d[1] + (x - d[0]) * speed);   // the model turns the way the mouse moves
                        s.yaw()[0] = yaw;
                        try { s.handle().setYaw(yaw, 1); } catch (Throwable ignored) {}
                    }
                    @Override public void onEnd(Player p, dev.hexacore.gameui.api.item.AbstractDisplayItem item) { dragging.remove(p.getUniqueId()); }
                    @Override public int getPriority() { return 100; }
                });
                plugin.getLogger().info("Preview drag handler registered");
            } catch (Throwable t) {
                plugin.getLogger().warning("Preview drag: " + t);
            }
        }, 20L);
    }

    private static boolean inBox(double[] b, double x, double y) {
        return Math.abs(x - b[0]) <= b[2] / 2 && Math.abs(y - b[1]) <= b[3] / 2;
    }

    @Override
    public void disable() {
        HandlerList.unregisterAll(this);
        if (dragTask != null) dragTask.cancel();
        for (Shown s : shown.values()) despawn(s);
        shown.clear();
    }

    @Override public String placeholder(OfflinePlayer player, String params) { return null; }

    @Override
    public boolean action(Player player, String[] args) {
        if (args.length < 1) return false;
        Shown s = shown.get(player.getUniqueId());
        switch (args[0].toLowerCase(Locale.ROOT)) {
            case "refresh" -> {
                // the click that wears a cosmetic runs first; the cosmetic plugin needs a moment to list it
                if (s != null) {   // again a bit later: some cosmetic plugins put the cosmetic on asynchronously
                    Bukkit.getScheduler().runTaskLater(plugin, () -> dress(player, s), 6L);
                    Bukkit.getScheduler().runTaskLater(plugin, () -> dress(player, s), 30L);
                }
            }
            case "turn" -> {
                if (s != null && s.handle().alive()) {
                    s.yaw()[0] = (s.yaw()[0] + 180f) % 360f;
                    s.handle().setYaw(s.yaw()[0], 10);
                }
            }
            case "set" -> {   // admin: /gub preview set <head|back|hand|balloon> <x> <y> <z> <scale> [yaw] - place a slot live, saved to config
                if (!player.hasPermission("gameuibridge.admin") || args.length < 6) return true;
                try {
                    String path = "modules.preview.slots." + args[1].toLowerCase(Locale.ROOT);
                    plugin.getConfig().set(path + ".offset", List.of(Double.parseDouble(args[2]), Double.parseDouble(args[3]), Double.parseDouble(args[4])));
                    plugin.getConfig().set(path + ".scale", Double.parseDouble(args[5]));
                    if (args.length > 6) plugin.getConfig().set(path + ".yaw", Double.parseDouble(args[6]));
                    plugin.saveConfig();
                    java.io.File pf = new java.io.File(plugin.getDataFolder(), dev.tinysx.gameuibridge.GameUIBridge.PACK_SETTINGS);
                    if (pf.isFile()) {   // a pack's preview-settings.yml wins over config.yml, so save the change there too
                        var pack = org.bukkit.configuration.file.YamlConfiguration.loadConfiguration(pf);
                        for (String k : List.of(".offset", ".scale", ".yaw")) {
                            if (plugin.getConfig().contains(path + k)) pack.set(path + k, plugin.getConfig().get(path + k));
                        }
                        try { pack.save(pf); } catch (java.io.IOException ignored) {}
                    }
                    if (s != null) dress(player, s);
                    player.sendMessage("preview " + args[1] + " -> offset " + args[2] + " " + args[3] + " " + args[4] + ", scale " + args[5]
                            + (args.length > 6 ? ", yaw " + args[6] : ""));
                } catch (NumberFormatException ex) {
                    player.sendMessage("/gub preview set <head|back|hand|balloon> <x> <y> <z> <scale> [yaw]");
                }
            }
            default -> { return false; }
        }
        return true;
    }

    @Override
    public List<String> tabComplete(Player player, String[] args) {
        return args.length == 1 ? List.of("refresh", "turn", "set") : args.length == 2 && args[0].equalsIgnoreCase("set") ? List.of("head", "back", "hand", "balloon") : List.of();
    }

    @EventHandler
    public void onOpen(GuiOpenEvent e) {
        Player p = e.getPlayer();
        clear(p);
        if (e.getCustomGui() == null) return;
        ScreenElementPart box = null;
        boolean profile = false;
        for (ScreenElementPart part : e.getCustomGui().getElements()) {
            if (MARKER.equals(part.getId())) { box = part; break; }
            if (MARKER_PROFILE.equals(part.getId())) { box = part; profile = true; break; }
        }
        if (box == null) return;
        ScreenElementPart b = box;
        boolean prof = profile;
        // the screen is still being built: spawn on the next tick
        Bukkit.getScheduler().runTask(plugin, () -> { if (prof) spawnProfile(p, e.getScreenId(), b); else spawn(p, e.getScreenId(), b); });
    }

    @EventHandler
    public void onClose(GuiCloseEvent e) {
        Shown s = shown.get(e.getPlayer().getUniqueId());
        if (s != null && Objects.equals(s.screen(), e.getScreenId())) clear(e.getPlayer());
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent e) { clear(e.getPlayer()); }

    private void spawn(Player p, String screen, ScreenElementPart box) {
        if (!p.isOnline()) return;
        var api = GameUIApiProvider.find().map(GameUIApiProvider::getPlayerDisplayApi).orElse(null);
        if (api == null) return;
        ConfigurationSection c = cfg();
        float yaw = (float) c.getDouble("yaw", 0);
        // a box away from the screen centre is seen from the side: turn the model towards the camera
        // (the camera sits about 912 canvas px from GameUI's screen: measured in game)
        double face = c.getDouble("face-camera", 1.0);
        if (face != 0) yaw -= (float) (face * Math.toDegrees(Math.atan((box.getX() - 960.0) / -c.getDouble("camera-distance", 912))));
        double h = box.getHeight() * c.getDouble("height", 0.78);
        // GameUI stands the model with its feet on screenY: put the feet near the bottom of the box
        double feet = box.getY() - box.getHeight() / 2.0 + box.getHeight() * c.getDouble("feet", 0.1);
        PlayerPreviewRequest req = PlayerPreviewRequest.builder()
                .profile(p.getPlayerProfile())
                .screenX(box.getX() + c.getDouble("offset-x", 0))
                .screenY(feet + c.getDouble("offset-y", 0))
                .heightPx(h)
                .yawDegrees(yaw)
                .build();
        if (c.getBoolean("debug", false)) {
            plugin.getLogger().info("preview " + screen + ": box x=" + box.getX() + " y=" + box.getY()
                    + " w=" + box.getWidth() + " h=" + box.getHeight() + " -> height " + h);
        }
        PlayerDisplayHandle handle;
        try {
            handle = api.spawnPreview(p, req);
        } catch (Throwable t) {
            plugin.getLogger().warning("Player preview failed: " + t);
            return;
        }
        if (handle == null) return;
        Shown s = new Shown(screen, handle, new float[]{yaw});
        shown.put(p.getUniqueId(), s);
        profileBox.put(p.getUniqueId(), new double[]{box.getX(), box.getY(), box.getWidth(), box.getHeight(), 0});
        dress(p, s);
    }

    /**
     * Profile picture: a still model (no turning, head straight) whose upper half fills the box. The legs
     * go below the box and are cut off by the scroll window the box sits in (profile.clip-window,
     * GameUI numbers a screen's scroll windows from 1 in the order they are listed).
     */
    private void spawnProfile(Player p, String screen, ScreenElementPart box) {
        if (!p.isOnline()) return;
        var gui = GameUIApiProvider.find().orElse(null);
        var api = gui == null ? null : gui.getPlayerDisplayApi();
        if (api == null) return;
        ConfigurationSection c = cfg().getConfigurationSection("profile");
        if (c == null) c = cfg().createSection("profile");
        com.destroystokyo.paper.profile.PlayerProfile prof = p.getPlayerProfile();
        Player shownPlayer = p;
        try {
            String name = gui.getPlaceholderApi().expand(p, c.getString("player", "%player_name@target%"));
            if (name != null && !name.isBlank() && !name.contains("%")) {
                Player t = Bukkit.getPlayerExact(name.trim());
                if (t != null) { prof = t.getPlayerProfile(); shownPlayer = t; }
                else if (!name.trim().equalsIgnoreCase(p.getName())) prof = Bukkit.createProfile(name.trim());
            }
        } catch (Throwable ignored) {   // no target: the viewer
        }
        double camera = c.getDouble("camera-distance", cfg().getDouble("camera-distance", 912));
        // turned towards the camera so the face looks straight out of the screen
        // (the preview model turns the other way round from the cosmetics preview's box maths: measured in game)
        float yaw = (float) (c.getDouble("yaw", 45) + Math.toDegrees(Math.atan((box.getX() - 960.0) / -camera)));
        double h = box.getHeight() * c.getDouble("height", 1.5);            // model height / box height
        double feet = box.getY() - box.getHeight() / 2.0 - box.getHeight() * c.getDouble("feet-below", 0.65);
        PlayerPreviewRequest.PlayerPreviewRequestBuilder b = PlayerPreviewRequest.builder()
                .profile(prof)
                .screenX(box.getX() + c.getDouble("offset-x", 0))
                .screenY(feet + c.getDouble("offset-y", 0))
                .heightPx(h)
                .yawDegrees(c.getDouble("tilt", 0) != 0 ? 0f : yaw);   // tilting: the whole turn goes into the pose
        // clip window: "auto" registers the gub_profile box itself as one (canvas px, top-left corner, y from the top)
        int clip = 0;
        String cw = c.getString("clip-window", "auto");
        if ("auto".equalsIgnoreCase(cw.trim())) {
            try {
                clip = clipFor(box.getX(), box.getY(), box.getWidth(), box.getHeight());
            } catch (Throwable t) {
                plugin.getLogger().warning("Profile clip window failed: " + t);
            }
        } else {
            try { clip = Integer.parseInt(cw.trim()); } catch (NumberFormatException ignored) {}
        }
        if (clip > 0) b.clipWindow(clip);
        if (cfg().getBoolean("debug", false))
            plugin.getLogger().info("profile " + screen + ": box x=" + box.getX() + " y=" + box.getY() + " h=" + box.getHeight()
                    + " -> height " + h + " feet " + feet + " yaw " + yaw + " clip " + clip + " player " + prof.getName());
        PlayerDisplayHandle handle;
        try {
            handle = api.spawnPreview(p, b.build());
        } catch (Throwable t) {
            plugin.getLogger().warning("Profile preview failed: " + t);
            return;
        }
        if (handle == null) return;
        Shown s = new Shown(screen, handle, new float[]{yaw});
        shown.put(p.getUniqueId(), s);
        profileBox.put(p.getUniqueId(), new double[]{box.getX(), box.getY(), box.getWidth(), box.getHeight(), 1});
        tilt(handle, c, yaw);
        if (c.getBoolean("cosmetics", true) && shownPlayer.isOnline()) dress(shownPlayer, s, p);
    }

    /**
     * Isometric look: tilt the whole model towards the camera (seen from above) by turning every body part the same
     * way round one point (the feet), so the parts stay joined. GameUI only poses parts one by one: part rotation +
     * offset, the offset moves the part's pivot to where the tilt takes it.
     * profile.tilt = degrees (0 = off, negative = the other way), profile.tilt-axis = extra turn of the tilt axis.
     */
    private void tilt(PlayerDisplayHandle handle, ConfigurationSection c, float yaw) {
        double deg = c.getDouble("tilt", 0);
        if (deg == 0) return;
        try {
            // the model is spawned facing straight out of the screen (yaw 0), so its own axes are the screen's:
            // first the turn round the up axis (Minecraft yaw turns clockwise seen from above = minus round +Y),
            // then the tilt round the screen's left-right axis (top towards the viewer) - a camera raised above the model.
            // tilt-axis: optional extra roll of that axis (degrees), 0 = exactly the screen's.
            double ax = Math.toRadians(c.getDouble("tilt-axis", 0));
            org.joml.Vector3f axis = new org.joml.Vector3f((float) Math.cos(ax), (float) Math.sin(ax), 0f);
            // pose-yaw-sign / pose-order: GameUI's part frame is not documented - these let the turn and the tilt be
            // matched to it from the config (/gub reload), without a new build
            float turn = (float) Math.toRadians(c.getDouble("pose-yaw-sign", -1) * yaw + c.getDouble("pose-yaw-offset", 0));
            float tiltRad = (float) Math.toRadians(deg);
            org.joml.Quaternionf q = "turn-first".equalsIgnoreCase(c.getString("pose-order", "tilt-first"))
                    ? new org.joml.Quaternionf().rotateY(turn).rotateAxis(tiltRad, axis)
                    : new org.joml.Quaternionf().rotateAxis(tiltRad, axis).rotateY(turn);
            // turn round the middle of what the box shows (like a camera orbiting the chest), not round the feet:
            // the model is 2 units tall (32 skin px), its feet feet-below box heights under the box
            double pivotY = c.isSet("tilt-pivot-y") ? c.getDouble("tilt-pivot-y")
                    : 2.0 * (c.getDouble("feet-below", 0.65) + 0.5) / c.getDouble("height", 1.5);
            Vector3f centre = new Vector3f(0f, (float) pivotY, 0f);
            Map<PlayerPart, dev.hexacore.gameui.api.model.playerdisplay.PartPose> pose = new EnumMap<>(PlayerPart.class);
            for (PlayerPart part : PlayerPart.values()) {
                Vector3f pivot = new Vector3f(part.pivot());
                // where the tilt round `centre` takes this part's pivot, minus where it was
                Vector3f off = c.getBoolean("tilt-offsets", true)
                        ? q.transform(new Vector3f(pivot).sub(centre)).add(centre).sub(pivot) : new Vector3f();
                off.mul((float) c.getDouble("tilt-offset-scale", 1.0));
                pose.put(part, new dev.hexacore.gameui.api.model.playerdisplay.PartPose(new org.joml.Quaternionf(q), off));
            }
            handle.pose(pose, 0);
            if (cfg().getBoolean("debug", false)) plugin.getLogger().info("profile tilt " + deg + " axis " + axis + " pose " + pose);
        } catch (Throwable t) {
            plugin.getLogger().warning("Profile tilt failed: " + t);
        }
    }

    private void dress(Player p, Shown s) { dress(p, s, p); }

    /**
     * GameUI puts clip windows into its resource pack, so they must exist before the pack is built: register one for
     * every gub_profile element in GameUI's screen files now (plugins/GameUI/screen/*.yml).
     */
    private void registerProfileClips() {
        try {
            var gui = GameUIApiProvider.find().orElse(null);
            if (gui == null || gui.getDisplayPinApi() == null) return;
            java.io.File dir = new java.io.File(plugin.getDataFolder().getParentFile(), "GameUI/screen");
            java.io.File[] files = dir.listFiles((d, n) -> n.endsWith(".yml"));
            if (files == null) return;
            for (java.io.File f : files) {
                var y = org.bukkit.configuration.file.YamlConfiguration.loadConfiguration(f);
                for (Map<?, ?> el : y.getMapList("elements")) {
                    if (!MARKER_PROFILE.equals(String.valueOf(el.get("id")))) continue;
                    Map<?, ?> pos = (Map<?, ?>) el.get("position"), size = (Map<?, ?>) el.get("size");
                    if (pos == null || size == null) continue;
                    clipFor(((Number) pos.get("x")).doubleValue(), ((Number) pos.get("y")).doubleValue(),
                            ((Number) size.get("width")).doubleValue(), ((Number) size.get("height")).doubleValue());
                }
            }
            if (!clipWindows.isEmpty()) plugin.getLogger().info("Profile clip windows: " + clipWindows.size());
        } catch (Throwable t) {
            plugin.getLogger().warning("Could not register the profile clip windows: " + t);
        }
    }

    /** the clip window of a box (centre x, centre y counted up, size), registered once */
    private int clipFor(double x, double y, double w, double h) {
        String key = Math.round(x) + "," + Math.round(y) + "," + Math.round(w) + "," + Math.round(h);
        Integer id = clipWindows.get(key);
        if (id != null) return id;
        var gui = GameUIApiProvider.find().orElse(null);
        if (gui == null || gui.getDisplayPinApi() == null) return 0;
        // GameUI's clip window: CENTRE x, centre y counted up (same as element positions), width, height (measured in game)
        int n = gui.getDisplayPinApi().registerClipWindow(x, y, w, h);
        clipWindows.put(key, n);
        return n;
    }

    /** Attach every worn cosmetic again. */
    /** wearer = whose cosmetics, viewer = who sees the preview */
    private void dress(Player p, Shown s, Player viewer) {
        if (!p.isOnline() || shown.get(viewer.getUniqueId()) != s || !s.handle().alive()) return;
        s.handle().clearAttachments();
        int n = 0;
        for (Worn w : worn(p)) {
            if (w.item() == null || w.item().getType().isAir()) continue;
            ConfigurationSection c = cfg().getConfigurationSection("slots." + w.kind());
            if (c == null || !c.getBoolean("show", true)) continue;
            List<Double> off = c.getDoubleList("offset");
            float sc = (float) c.getDouble("scale", 1.0);
            boolean hand = "hand".equals(w.kind());
            // the off-hand is the left arm, or the right arm for players set to left-handed (Minecraft's Main Hand option)
            boolean rightArm = hand && p.getMainHand() == org.bukkit.inventory.MainHand.LEFT;
            if (rightArm && off.size() == 3) off = List.of(-off.get(0), off.get(1), off.get(2));
            PlayerDisplayAttachment a = PlayerDisplayAttachment.builder()
                    .ridesPart("head".equals(w.kind()) ? PlayerPart.HEAD : hand ? (rightArm ? PlayerPart.RIGHT_ARM : PlayerPart.LEFT_ARM) : PlayerPart.TORSO)
                    .itemContext(context(c.getString("context", ""), hand ? ItemContext.THIRD_PERSON_RIGHT_HAND : ItemContext.HEAD))
                    .offset(off.size() == 3 ? new Vector3f(off.get(0).floatValue(), off.get(1).floatValue(), off.get(2).floatValue()) : new Vector3f())
                    .scale(new Vector3f(sc, sc, sc))
                    .yawDegrees((float) c.getDouble("yaw", 0))
                    .build();
            if (cfg().getBoolean("debug", false))
                plugin.getLogger().info("preview attach " + w.kind() + " " + w.item().getType() + " offset=" + off + " scale=" + sc);
            // the slot's preview model ({arm} = right / left), when set; GameUI's own held-item pose differs from Minecraft's
            ItemStack shown = previewItem(w.item(), c.getString("model", "").replace("{arm}", rightArm ? "right" : "left"));
            try {
                s.handle().attach("c" + (n++), shown, a);
            } catch (Throwable t) {
                plugin.getLogger().warning("Could not attach a cosmetic to the preview: " + t);
            }
        }
    }

    /**
     * Optional preview-only model: slots.<kind>.model = "ns:prefix/{namespace}/{path}" swaps the item's model
     * (e.g. a held pose made for the preview) while the real item is left alone. Missing model = unchanged.
     */
    private static ItemStack previewItem(ItemStack item, String template) {
        if (template == null || template.isBlank()) return item;
        try {
            ItemStack copy = item.clone();
            var meta = copy.getItemMeta();
            if (meta == null || !meta.hasItemModel()) return item;
            var key = meta.getItemModel();
            var nk = org.bukkit.NamespacedKey.fromString(template.replace("{namespace}", key.getNamespace()).replace("{path}", key.getKey()));
            if (nk == null) return item;
            meta.setItemModel(nk);
            copy.setItemMeta(meta);
            return copy;
        } catch (Throwable t) {
            return item;
        }
    }

    /** slots.<kind>.context: which display of the item model GameUI applies (HEAD, THIRD_PERSON_RIGHT_HAND, FIXED, ...) */
    private static ItemContext context(String name, ItemContext fallback) {
        if (name == null || name.isBlank()) return fallback;
        try { return ItemContext.valueOf(name.trim().toUpperCase(Locale.ROOT)); } catch (IllegalArgumentException e) { return fallback; }
    }

    private void clear(Player p) {
        profileBox.remove(p.getUniqueId()); dragging.remove(p.getUniqueId());
        Shown s = shown.remove(p.getUniqueId());
        if (s != null) despawn(s);
    }

    private static void despawn(Shown s) {
        try { if (s.handle().alive()) s.handle().despawn(); } catch (Throwable ignored) {}
    }

    private ConfigurationSection cfg() {
        ConfigurationSection c = plugin.getConfig().getConfigurationSection("modules.preview");
        return c != null ? c : plugin.getConfig().createSection("modules.preview");
    }

    /** kind = head / back / hand / balloon */
    record Worn(String kind, ItemStack item) {}

    private static List<Worn> worn(Player p) {
        List<Worn> out = new ArrayList<>();
        try {
            if (Bukkit.getPluginManager().isPluginEnabled("CosmeticsCore")) PreviewCosmetics.cmc(p, out);
            if (Bukkit.getPluginManager().isPluginEnabled("HMCCosmetics")) PreviewCosmetics.hmcc(p, out);
            if (Bukkit.getPluginManager().isPluginEnabled("MythicCosmetics")) PreviewCosmetics.mcc(p, out);
        } catch (Throwable ignored) {   // a cosmetic plugin version with another API: no cosmetics on the preview
        }
        return out;
    }
}
