package dev.tinysx.gameuibridge;

import dev.tinysx.gameuibridge.module.BridgeModule;
import dev.tinysx.gameuibridge.module.ModuleManager;
import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import org.bukkit.OfflinePlayer;

/** %gub_<module>_<params>% */
final class BridgeExpansion extends PlaceholderExpansion {

    private final GameUIBridge plugin;
    private final ModuleManager modules;

    BridgeExpansion(GameUIBridge plugin, ModuleManager modules) {
        this.plugin = plugin;
        this.modules = modules;
    }

    @Override public String getIdentifier() { return "gub"; }
    @Override public String getAuthor() { return "Erocavontic"; }
    @Override public String getVersion() { return plugin.getPluginMeta().getVersion(); }
    @Override public boolean persist() { return true; }

    @Override
    public String onRequest(OfflinePlayer player, String params) {
        int cut = params.indexOf('_');
        String id = cut < 0 ? params : params.substring(0, cut);
        BridgeModule m = modules.get(id);
        if (m == null) return "";
        String v = m.placeholder(player, cut < 0 ? "" : params.substring(cut + 1));
        return v == null ? "" : v;
    }
}
