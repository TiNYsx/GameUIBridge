package dev.tinysx.gameuibridge.module;

import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;

/**
 * CosmeticsCore -> GameUI. Plan (ids from docs/GAP_REPORT.md):
 * COS-1 /gub cmc dye <id> <#hex>
 * COS-2 %gub_cmc_owned_<id>%
 */
public final class CosmeticsCoreModule implements BridgeModule {

    @Override public String id() { return "cmc"; }
    @Override public String configKey() { return "cosmeticscore"; }
    @Override public String requiredPlugin() { return "CosmeticsCore"; }

    @Override
    public String placeholder(OfflinePlayer player, String params) {
        return null;   // TODO see class comment
    }

    @Override
    public boolean action(Player player, String[] args) {
        return false;  // TODO see class comment
    }
}
