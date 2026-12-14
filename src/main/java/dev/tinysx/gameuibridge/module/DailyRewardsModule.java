package dev.tinysx.gameuibridge.module;

import eu.athelion.dailyrewards.manager.reward.RewardType;
import eu.athelion.dailyrewards.user.User;
import eu.athelion.dailyrewards.user.UserHandler;
import eu.athelion.dailyrewards.util.PermissionUtil;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;

import java.util.Locale;

import static dev.tinysx.gameuibridge.util.Text.yes;

/**
 * DailyRewards -> GameUI. Language-proof states, so a screen does not have to compare translated text.
 * <ul>
 *   <li>{@code %gub_dr_<daily|weekly|monthly>_ready%} - yes / no</li>
 *   <li>{@code %gub_dr_<daily|weekly|monthly>_premium%} - yes / no (the player also gets the premium rewards)</li>
 *   <li>{@code %gub_dr_ready%} - how many rewards are ready</li>
 * </ul>
 * Claiming stays DailyRewards' own {@code /reward claim <type>}: it already works from a screen and gives the premium part.
 */
public final class DailyRewardsModule implements BridgeModule {

    @Override public String id() { return "dr"; }
    @Override public String configKey() { return "dailyrewards"; }
    @Override public String requiredPlugin() { return "DailyRewards"; }

    @Override
    public String placeholder(OfflinePlayer player, String params) {
        Player online = player == null ? null : player.getPlayer();
        if (online == null) return "no";
        User user = UserHandler.getUser(online);
        String[] a = params.toLowerCase(Locale.ROOT).split("_");
        if (a[0].equals("ready") && a.length == 1) return user == null ? "0" : String.valueOf(user.getAvailableRewards().size());
        if (a.length < 2) return null;
        RewardType type;
        try {
            type = RewardType.valueOf(a[0].toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            return null;
        }
        return switch (a[1]) {
            case "ready" -> yes(user != null && user.getAvailableRewards().contains(type));
            case "premium" -> yes(PermissionUtil.hasPremium(online, type));
            default -> null;
        };
    }

    @Override
    public boolean action(Player player, String[] args) {
        return false;
    }
}
