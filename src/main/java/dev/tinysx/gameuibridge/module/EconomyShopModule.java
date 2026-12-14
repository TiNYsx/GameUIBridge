package dev.tinysx.gameuibridge.module;

import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;

/**
 * EconomyShopGUI -> GameUI. Plan (ids from docs/GAP_REPORT.md):
 * SHOP-1/2 /gub shop buy <section> <index> <amount>   ESGUI API: its own price, discounts, stock, limits, item data
 * SHOP-3   %gub_shop_<section>_<index>_buy|sell|stock|limit%
 * SHOP-4   /gub shop sell <section> <index> <amount>, %gub_shop_sell_value_hand%
 */
public final class EconomyShopModule implements BridgeModule {

    @Override public String id() { return "shop"; }
    @Override public String configKey() { return "economyshopgui"; }
    @Override public String requiredPlugin() { return "EconomyShopGUI"; }

    @Override
    public String placeholder(OfflinePlayer player, String params) {
        return null;   // TODO see class comment
    }

    @Override
    public boolean action(Player player, String[] args) {
        return false;  // TODO see class comment
    }
}
