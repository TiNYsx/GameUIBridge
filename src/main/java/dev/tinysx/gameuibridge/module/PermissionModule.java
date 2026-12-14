package dev.tinysx.gameuibridge.module;

import dev.tinysx.gameuibridge.GameUIBridge;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;

/** UI-2: %gub_perm_<alias>% -> yes / no, aliases in config.yml (permission-aliases). */
public final class PermissionModule implements BridgeModule {

    private GameUIBridge plugin;

    @Override public String id() { return "perm"; }
    @Override public String configKey() { return "permissions"; }
    @Override public String requiredPlugin() { return null; }
    @Override public void enable(GameUIBridge plugin) { this.plugin = plugin; }

    @Override
    public String placeholder(OfflinePlayer player, String alias) {
        Player p = player == null ? null : player.getPlayer();
        if (p == null) return "no";
        String node = plugin.getConfig().getString("permission-aliases." + alias, alias.replace('-', '.'));
        return p.hasPermission(node) ? "yes" : "no";
    }

    @Override public boolean action(Player player, String[] args) { return false; }
}
