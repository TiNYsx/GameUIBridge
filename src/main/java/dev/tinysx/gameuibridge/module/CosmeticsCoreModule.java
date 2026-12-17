package dev.tinysx.gameuibridge.module;

import dev.lone.cosmeticscore.api.temporary.CosmeticAccessor;
import dev.lone.cosmeticscore.api.temporary.CosmeticsCoreApi;
import dev.tinysx.gameuibridge.util.Colors;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;

import java.util.List;
import java.util.Locale;

import static dev.tinysx.gameuibridge.util.Text.yes;

/**
 * CosmeticsCore -> GameUI.
 * <ul>
 *   <li>{@code /gub cmc dye <id> <#RRGGBB>} - dye a worn, dyeable cosmetic (no dye menu); one just put on is dyed a moment later</li>
 *   <li>{@code %gub_cmc_owned_<id>%} - yes / no (CosmeticsCore's wear permission)</li>
 *   <li>{@code %gub_cmc_worn_<id>%} - yes / no; {@code %gub_cmc_color_<id>%} - #RRGGBB of a worn cosmetic</li>
 * </ul>
 */
public final class CosmeticsCoreModule implements BridgeModule {

    private static final String WEAR = "cosmeticscore.user.cosmetics.wear.";

    private dev.tinysx.gameuibridge.GameUIBridge plugin;

    @Override public void enable(dev.tinysx.gameuibridge.GameUIBridge plugin) {
        this.plugin = plugin;
        if (plugin.getConfig().getBoolean("modules.cosmeticscore.sync-pack", true)) syncPack();
    }

    /**
     * Copies the server's own CosmeticsCore resource pack (plugins/CosmeticsCore/default_assets.zip, made by
     * CosmeticsCore itself) into GameUI's pack_overlay, so the cosmetic models reach players inside GameUI's pack
     * (and through it into Nexo / ItemsAdder / Oraxen / CraftEngine). Nothing is shipped, only the server's own copy.
     */
    private void syncPack() {
        java.io.File plugins = plugin.getDataFolder().getParentFile();
        java.io.File zip = new java.io.File(plugins, "CosmeticsCore/default_assets.zip");
        java.io.File gameUi = new java.io.File(plugins, "GameUI");
        if (!zip.isFile() || !gameUi.isDirectory()) return;
        java.nio.file.Path out = new java.io.File(gameUi, "contents/pack_overlay").toPath().normalize();
        String prefix = "resourcepack/assets/";
        int written = 0;
        try (java.util.zip.ZipFile z = new java.util.zip.ZipFile(zip)) {
            var en = z.entries();
            while (en.hasMoreElements()) {
                var e = en.nextElement();
                if (e.isDirectory() || !e.getName().startsWith(prefix)) continue;
                java.nio.file.Path dst = out.resolve(e.getName().substring("resourcepack/".length())).normalize();
                if (!dst.startsWith(out)) continue;
                byte[] data;
                try (var in = z.getInputStream(e)) { data = in.readAllBytes(); }
                if (java.nio.file.Files.isRegularFile(dst) && java.util.Arrays.equals(java.nio.file.Files.readAllBytes(dst), data)) continue;
                java.nio.file.Files.createDirectories(dst.getParent());
                java.nio.file.Files.write(dst, data);
                written++;
            }
        } catch (java.io.IOException ex) {
            plugin.getLogger().warning("CosmeticsCore pack sync failed: " + ex.getMessage());
            return;
        }
        if (written > 0) plugin.getLogger().info("Copied " + written + " CosmeticsCore pack file(s) into GameUI/contents/pack_overlay"
                + " (restart or /nexo reload pack so players get them).");
    }

    @Override public String id() { return "cmc"; }
    @Override public String configKey() { return "cosmeticscore"; }
    @Override public String requiredPlugin() { return "CosmeticsCore"; }

    @Override
    public String placeholder(OfflinePlayer player, String params) {
        Player p = player == null ? null : player.getPlayer();
        if (p == null) return "no";
        int cut = params.indexOf('_');
        if (cut < 0) return null;
        String id = params.substring(cut + 1);
        return switch (params.substring(0, cut).toLowerCase(Locale.ROOT)) {
            case "owned" -> yes(p.hasPermission(WEAR + id) || p.hasPermission(WEAR + "*"));
            case "worn" -> yes(worn(p, id) != null);
            case "color" -> {
                CosmeticAccessor a = worn(p, id);
                yield a == null ? "" : String.format("#%06X", a.getColor() & 0xFFFFFF);
            }
            default -> null;
        };
    }

    @Override
    public boolean action(Player player, String[] args) {
        if (args.length < 3 || !args[0].equalsIgnoreCase("dye")) return false;
        int rgb = Colors.parse(args[2]);
        if (rgb < 0 || !player.hasPermission("cosmeticscore.user.command.dye")) return true;   // same permission as CosmeticsCore's dye menu
        if (!dye(player, args[1], rgb) && plugin != null) {
            // just put on by the same click: CosmeticsCore needs a moment before it is listed as worn
            org.bukkit.Bukkit.getScheduler().runTaskLater(plugin, () -> dye(player, args[1], rgb), 5L);
        }
        return true;
    }

    @Override
    public List<String> tabComplete(Player player, String[] args) {
        return args.length == 1 ? List.of("dye") : List.of();
    }

    private static boolean dye(Player p, String id, int rgb) {
        CosmeticAccessor a = p.isOnline() ? worn(p, id) : null;
        if (a == null) return false;
        if (a.isDyeable()) a.setColor(rgb);
        return true;
    }

    private static CosmeticAccessor worn(Player p, String id) {
        for (Object o : CosmeticsCoreApi.getEquippedCosmeticsAccessors(p)) {
            if (o instanceof CosmeticAccessor a && a.getKey().equalsIgnoreCase(id)) return a;
        }
        return null;
    }
}
