package dev.tinysx.gameuibridge.module;

import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;

/**
 * DailyRewards -> GameUI. Plan (ids from docs/GAP_REPORT.md):
 * DR-1 %gub_dr_<daily|weekly|monthly>_ready%   yes | no  (does not depend on the language file)
 * DR-2 %gub_dr_premium%, /gub dr claim <type>
 */
public final class DailyRewardsModule implements BridgeModule {

    @Override public String id() { return "dr"; }
    @Override public String configKey() { return "dailyrewards"; }
    @Override public String requiredPlugin() { return "DailyRewards"; }

    @Override
    public String placeholder(OfflinePlayer player, String params) {
        return null;   // TODO see class comment
    }

    @Override
    public boolean action(Player player, String[] args) {
        return false;  // TODO see class comment
    }
}
