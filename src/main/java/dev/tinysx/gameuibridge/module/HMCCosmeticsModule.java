package dev.tinysx.gameuibridge.module;

import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;

/**
 * HMCCosmetics -> GameUI. Plan (ids from docs/GAP_REPORT.md):
 * COS-2 %gub_hmcc_owned_<id>%
 * COS-3 /gub hmcc dye <id> <#hex>   one step (no unapply + apply)
 * COS-5 hide the off-hand cosmetic while a GameUI screen is open (optional)
 */
public final class HMCCosmeticsModule implements BridgeModule {

    @Override public String id() { return "hmcc"; }
    @Override public String configKey() { return "hmccosmetics"; }
    @Override public String requiredPlugin() { return "HMCCosmetics"; }

    @Override
    public String placeholder(OfflinePlayer player, String params) {
        return null;   // TODO see class comment
    }

    @Override
    public boolean action(Player player, String[] args) {
        return false;  // TODO see class comment
    }
}
