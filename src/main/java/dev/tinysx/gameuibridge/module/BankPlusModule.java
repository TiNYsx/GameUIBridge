package dev.tinysx.gameuibridge.module;

import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;

/**
 * BankPlus -> GameUI. Plan (ids from docs/GAP_REPORT.md):
 * BANK-1 %gub_bank_upgrade_item_<n>_material|amount|has%, %gub_bank_can_upgrade%
 */
public final class BankPlusModule implements BridgeModule {

    @Override public String id() { return "bank"; }
    @Override public String configKey() { return "bankplus"; }
    @Override public String requiredPlugin() { return "BankPlus"; }

    @Override
    public String placeholder(OfflinePlayer player, String params) {
        return null;   // TODO see class comment
    }

    @Override
    public boolean action(Player player, String[] args) {
        return false;  // TODO see class comment
    }
}
