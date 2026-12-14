package dev.tinysx.gameuibridge.util;

import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.plugin.RegisteredServiceProvider;

import java.text.DecimalFormat;
import java.util.Locale;

/**
 * Prices paid from Vault or PlayerPoints. Both are called by reflection, so the bridge builds
 * and runs without either plugin; a currency whose plugin is missing never pays.
 */
public final class Currency {

    private Currency() {}

    public static boolean has(OfflinePlayer player, String currency, double amount) {
        if (amount <= 0) return true;
        try {
            return switch (currency.toLowerCase(Locale.ROOT)) {
                case "vault" -> {
                    Object eco = vault();
                    yield eco != null && (boolean) ECO.getMethod("has", OfflinePlayer.class, double.class).invoke(eco, player, amount);
                }
                case "playerpoints" -> {
                    Object api = playerPoints();
                    yield api != null && (int) api.getClass().getMethod("look", java.util.UUID.class).invoke(api, player.getUniqueId()) >= points(amount);
                }
                default -> false;
            };
        } catch (ReflectiveOperationException | ClassCastException e) {
            return false;
        }
    }

    /** Takes the amount. Returns false when it could not be taken. */
    public static boolean take(OfflinePlayer player, String currency, double amount) {
        if (amount <= 0) return true;
        if (!has(player, currency, amount)) return false;
        try {
            return switch (currency.toLowerCase(Locale.ROOT)) {
                case "vault" -> {
                    Object eco = vault();
                    Object response = ECO.getMethod("withdrawPlayer", OfflinePlayer.class, double.class).invoke(eco, player, amount);
                    yield (boolean) response.getClass().getMethod("transactionSuccess").invoke(response);
                }
                case "playerpoints" -> {
                    Object api = playerPoints();
                    yield (boolean) api.getClass().getMethod("take", java.util.UUID.class, int.class).invoke(api, player.getUniqueId(), points(amount));
                }
                default -> false;
            };
        } catch (ReflectiveOperationException | ClassCastException | NullPointerException e) {
            return false;
        }
    }

    /** Gives the amount back (refunds). Returns false when it could not be given. */
    public static boolean give(OfflinePlayer player, String currency, double amount) {
        if (amount <= 0) return true;
        try {
            return switch (currency.toLowerCase(Locale.ROOT)) {
                case "vault" -> {
                    Object eco = vault();
                    Object response = ECO.getMethod("depositPlayer", OfflinePlayer.class, double.class).invoke(eco, player, amount);
                    yield (boolean) response.getClass().getMethod("transactionSuccess").invoke(response);
                }
                case "playerpoints" -> {
                    Object api = playerPoints();
                    yield (boolean) api.getClass().getMethod("give", java.util.UUID.class, int.class).invoke(api, player.getUniqueId(), points(amount));
                }
                default -> false;
            };
        } catch (ReflectiveOperationException | ClassCastException | NullPointerException e) {
            return false;
        }
    }

    public static String format(double amount) {
        return new DecimalFormat(amount == Math.rint(amount) ? "#,##0" : "#,##0.00").format(amount);
    }

    private static int points(double amount) {
        return (int) Math.ceil(amount);
    }

    private static Class<?> ECO;

    private static Object vault() {
        try {
            if (ECO == null) ECO = Class.forName("net.milkbowl.vault.economy.Economy");
            RegisteredServiceProvider<?> rsp = Bukkit.getServicesManager().getRegistration(ECO);
            return rsp == null ? null : rsp.getProvider();
        } catch (ClassNotFoundException e) {
            return null;
        }
    }

    private static Object playerPoints() {
        try {
            Class<?> main = Class.forName("org.black_ixx.playerpoints.PlayerPoints");
            Object instance = main.getMethod("getInstance").invoke(null);
            return instance == null ? null : main.getMethod("getAPI").invoke(instance);
        } catch (ReflectiveOperationException e) {
            return null;
        }
    }
}
