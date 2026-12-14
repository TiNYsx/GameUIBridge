package dev.tinysx.gameuibridge.module;

import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;

/**
 * Jobs -> GameUI. Plan (ids from docs/GAP_REPORT.md):
 * JOB-1 %gub_jobs_quest_<job>_<n>_name|progress|goal|reward|done%   JobsPlayer.getQuestProgressions(job)
 * JOB-3 %gub_jobs_can_join_<job>%
 * JOB-4 %gub_jobs_income_<job>_<n>_name|money|exp%
 */
public final class JobsModule implements BridgeModule {

    @Override public String id() { return "jobs"; }
    @Override public String configKey() { return "jobs"; }
    @Override public String requiredPlugin() { return "Jobs"; }

    @Override
    public String placeholder(OfflinePlayer player, String params) {
        return null;   // TODO see class comment
    }

    @Override
    public boolean action(Player player, String[] args) {
        return false;  // TODO see class comment
    }
}
