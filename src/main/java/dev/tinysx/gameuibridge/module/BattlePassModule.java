package dev.tinysx.gameuibridge.module;

import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;

/**
 * BattlePass -> GameUI. Plan (ids from docs/GAP_REPORT.md):
 * BP-1 /gub bp claim <free|premium> <tier>   user = BattlePlugin.getUserCache().get(uuid);
 *       if (user.hasPendingTier(pass, tier)) { api.reward(user, pass, tier, false); user.addClaimedTier(pass, tier); }
 * BP-2 /gub bp claimall                       same for every user.getPendingTiers(pass)
 * BP-3 %gub_bp_tier_<n>_<free|premium>%       none | locked | claimable | claimed
 * BP-4 /gub bp unlock premium                 take price (config), api.setPassId(user, "premium")
 * BP-5 /gub bp buytier                        take price, api.givePoints(user, pointsToNextTier)
 * BP-6 %gub_bp_quest_<week>_<n>_name|progress|required|done%   QuestController.getQuestProgress(user, quest)
 * BP-7 %gub_bp_daily_<n>_...%                 daily quests, same as BP-6
 * BP-8 %gub_bp_top_<n>_name|tier%, %gub_bp_rank%
 * BP-9 %gub_bp_reward_<tier>_<pass>_<line>%
 */
public final class BattlePassModule implements BridgeModule {

    @Override public String id() { return "bp"; }
    @Override public String configKey() { return "battlepass"; }
    @Override public String requiredPlugin() { return "BattlePass"; }

    @Override
    public String placeholder(OfflinePlayer player, String params) {
        return null;   // TODO see class comment
    }

    @Override
    public boolean action(Player player, String[] args) {
        return false;  // TODO see class comment
    }
}
