package dev.tinysx.gameuibridge;

import dev.tinysx.gameuibridge.module.BridgeModule;
import dev.tinysx.gameuibridge.module.ModuleManager;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.command.*;
import org.bukkit.entity.Player;

import java.util.*;

/** /gub <module> <args...>  ·  /gub status  ·  /gub reload */
final class BridgeCommand implements TabExecutor {

    private final GameUIBridge plugin;
    private final ModuleManager modules;

    BridgeCommand(GameUIBridge plugin, ModuleManager modules) {
        this.plugin = plugin;
        this.modules = modules;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0 || args[0].equalsIgnoreCase("status")) {
            sender.sendMessage("GameUI Bridge " + plugin.getPluginMeta().getVersion() + " - active: " + modules.activeIds());
            return true;
        }
        if (args[0].equalsIgnoreCase("reload") && sender.hasPermission("gameuibridge.admin")) {
            plugin.reload();
            sender.sendMessage("GameUI Bridge reloaded - active: " + modules.activeIds());
            return true;
        }
        if (!(sender instanceof Player player)) return true;
        BridgeModule m = modules.get(args[0].toLowerCase(Locale.ROOT));
        if (m == null) {
            player.sendMessage(MiniMessage.miniMessage().deserialize(plugin.getConfig().getString("messages.prefix", "")
                    + plugin.getConfig().getString("messages.module-missing", "")));
            return true;
        }
        return m.action(player, Arrays.copyOfRange(args, 1, args.length));
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1) {
            List<String> out = new ArrayList<>(modules.activeIds());
            out.add("status");
            if (sender.hasPermission("gameuibridge.admin")) out.add("reload");
            return out;
        }
        BridgeModule m = modules.get(args[0].toLowerCase(Locale.ROOT));
        return m != null && sender instanceof Player p ? m.tabComplete(p, Arrays.copyOfRange(args, 1, args.length)) : List.of();
    }
}
