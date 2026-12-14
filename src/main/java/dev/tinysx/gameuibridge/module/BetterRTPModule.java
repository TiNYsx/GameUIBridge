package dev.tinysx.gameuibridge.module;

import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;

/**
 * BetterRTP -> GameUI. Plan (ids from docs/GAP_REPORT.md):
 * RTP-1 %gub_rtp_cooldown%, %gub_rtp_world_<n>_allowed%
 * RTP-2 %gub_rtp_world_<n>%
 */
public final class BetterRTPModule implements BridgeModule {

    @Override public String id() { return "rtp"; }
    @Override public String configKey() { return "betterrtp"; }
    @Override public String requiredPlugin() { return "BetterRTP"; }

    @Override
    public String placeholder(OfflinePlayer player, String params) {
        return null;   // TODO see class comment
    }

    @Override
    public boolean action(Player player, String[] args) {
        return false;  // TODO see class comment
    }
}
