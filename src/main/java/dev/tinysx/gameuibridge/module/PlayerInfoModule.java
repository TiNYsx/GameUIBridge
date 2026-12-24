package dev.tinysx.gameuibridge.module;

import dev.tinysx.gameuibridge.GameUIBridge;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.OfflinePlayer;
import org.bukkit.Statistic;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.RegisteredServiceProvider;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * Player values screens need, so a screen pack works without downloading PlaceholderAPI expansions
 * (vault, player, statistic, checkitem):
 *   %gub_p_name%           the player's name                 (= %player_name%)
 *   %gub_p_money%          Vault balance, plain number      (= %vault_eco_balance%)
 *   %gub_p_money_short%    35.7K / 1.2M                      (= %vault_eco_balance_formatted%)
 *   %gub_p_joined%         first join date                   (= %player_first_played_formatted%)
 *   %gub_p_playtime%       1d 8h 12m                         (= %statistic_time_played%)
 *   %gub_p_count_<item>%   how many of an item the player carries (= %checkitem_amount_mat:<item>%)
 * All work with GameUI's @target too.
 */
public final class PlayerInfoModule implements BridgeModule {

    private GameUIBridge plugin;

    @Override public String id() { return "p"; }
    @Override public String configKey() { return "player-info"; }
    @Override public String requiredPlugin() { return null; }
    @Override public void enable(GameUIBridge plugin) { this.plugin = plugin; }

    @Override
    public String placeholder(OfflinePlayer player, String params) {
        if (player == null) return "";
        String p = params.toLowerCase(Locale.ROOT);
        switch (p) {
            case "name": { String n = player.getName(); return n == null ? "" : n; }
            case "money": { double b = balance(player); return b == Math.rint(b) ? String.valueOf((long) b) : String.valueOf(b); }
            case "money_short": return shortNumber(balance(player));
            case "joined": {
                long t = player.getFirstPlayed();
                if (t <= 0) return "-";
                return new SimpleDateFormat(plugin.getConfig().getString("modules.player-info.date-format", "dd/MM/yyyy"), Locale.ROOT).format(new Date(t));
            }
            case "playtime": {
                Player on = player.getPlayer();
                long ticks;
                try { ticks = on != null ? on.getStatistic(Statistic.PLAY_ONE_MINUTE) : player.getStatistic(Statistic.PLAY_ONE_MINUTE); }
                catch (Throwable t) { return "-"; }
                return duration(ticks / 20);
            }
        }
        if (p.startsWith("count_")) {
            Player on = player.getPlayer();
            Material m = Material.matchMaterial(params.substring(6));
            if (on == null || m == null) return "0";
            int n = 0;
            for (ItemStack it : on.getInventory().getStorageContents()) if (it != null && it.getType() == m && !it.hasItemMeta()) n += it.getAmount();
            return String.valueOf(n);
        }
        return null;
    }

    @Override public boolean action(Player player, String[] args) { return false; }

    static String shortNumber(double v) {
        String[] u = {"", "K", "M", "B", "T"};
        int i = 0;
        double a = Math.abs(v);
        while (a >= 1000 && i < u.length - 1) { a /= 1000; i++; }
        if (i == 0) return String.valueOf((long) Math.floor(v));
        String s = String.format(Locale.ROOT, "%.1f", Math.floor(a * 10) / 10);
        if (s.endsWith(".0")) s = s.substring(0, s.length() - 2);
        return (v < 0 ? "-" : "") + s + u[i];
    }

    static String duration(long sec) {
        long d = sec / 86400, h = sec % 86400 / 3600, m = sec % 3600 / 60;
        if (d > 0) return d + "d " + h + "h " + m + "m";
        if (h > 0) return h + "h " + m + "m";
        return m + "m " + (sec % 60) + "s";
    }

    private static double balance(OfflinePlayer player) {
        try {
            Class<?> eco = Class.forName("net.milkbowl.vault.economy.Economy");
            RegisteredServiceProvider<?> rsp = Bukkit.getServicesManager().getRegistration(eco);
            if (rsp == null) return 0;
            Object o = rsp.getProvider();
            return (double) eco.getMethod("getBalance", OfflinePlayer.class).invoke(o, player);
        } catch (Throwable t) {
            return 0;
        }
    }
}
