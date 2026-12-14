package dev.tinysx.gameuibridge.module;

import dev.tinysx.gameuibridge.GameUIBridge;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.OfflinePlayer;
import org.bukkit.Statistic;
import org.bukkit.entity.Player;

import java.util.List;

/**
 * UI-3 profile card: %gub_profile_playtime|kills|deaths|joined%, /gub profile link <x|youtube|facebook|tiktok>
 * (sends the server's link as a clickable chat message - GameUI can't open a browser).
 */
public final class ProfileModule implements BridgeModule {

    private GameUIBridge plugin;

    @Override public String id() { return "profile"; }
    @Override public String configKey() { return "profile"; }
    @Override public String requiredPlugin() { return null; }
    @Override public void enable(GameUIBridge plugin) { this.plugin = plugin; }

    @Override
    public String placeholder(OfflinePlayer player, String params) {
        Player p = player == null ? null : player.getPlayer();
        if (p == null) return "";
        return switch (params) {
            case "playtime" -> (p.getStatistic(Statistic.PLAY_ONE_MINUTE) / 20 / 3600) + "H";
            case "kills" -> String.valueOf(p.getStatistic(Statistic.MOB_KILLS));
            case "deaths" -> String.valueOf(p.getStatistic(Statistic.DEATHS));
            case "joined" -> new java.text.SimpleDateFormat("dd/MM/yyyy").format(new java.util.Date(p.getFirstPlayed()));
            default -> null;
        };
    }

    @Override
    public boolean action(Player player, String[] args) {
        if (args.length == 2 && args[0].equalsIgnoreCase("link")) {
            String url = plugin.getConfig().getString("modules.profile.links." + args[1].toLowerCase());
            if (url == null || url.isBlank()) return true;
            player.sendMessage(Component.text("Click to open: ", NamedTextColor.GRAY)
                    .append(Component.text(url, NamedTextColor.AQUA).clickEvent(ClickEvent.openUrl(url))));
            return true;
        }
        return false;
    }

    @Override
    public List<String> tabComplete(Player player, String[] args) {
        return args.length == 1 ? List.of("link") : args.length == 2 ? List.of("x", "youtube", "facebook", "tiktok") : List.of();
    }
}
