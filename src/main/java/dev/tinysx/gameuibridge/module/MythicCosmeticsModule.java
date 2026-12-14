package dev.tinysx.gameuibridge.module;

import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;

/**
 * MythicCosmetics -> GameUI. Plan (ids from docs/GAP_REPORT.md):
 * COS-2 %gub_mcc_owned_<id>%
 */
public final class MythicCosmeticsModule implements BridgeModule {

    @Override public String id() { return "mcc"; }
    @Override public String configKey() { return "mythiccosmetics"; }
    @Override public String requiredPlugin() { return "MythicCosmetics"; }

    @Override
    public String placeholder(OfflinePlayer player, String params) {
        return null;   // TODO see class comment
    }

    @Override
    public boolean action(Player player, String[] args) {
        return false;  // TODO see class comment
    }
}
