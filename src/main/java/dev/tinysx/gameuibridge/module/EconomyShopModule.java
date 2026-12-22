package dev.tinysx.gameuibridge.module;

import dev.tinysx.gameuibridge.GameUIBridge;
import me.gypopo.economyshopgui.api.EconomyShopGUIHook;
import me.gypopo.economyshopgui.api.objects.TransactionResult;
import me.gypopo.economyshopgui.objects.ShopItem;
import me.gypopo.economyshopgui.objects.shops.ShopSection;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.OfflinePlayer;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Listener;
import me.gypopo.economyshopgui.api.events.PreTransactionEvent;

import java.util.List;
import java.util.Locale;

import static dev.tinysx.gameuibridge.util.Text.*;

/**
 * EconomyShopGUI -> GameUI. Buys and sells through ESGUI's own API: its prices, discounts, stock, limits,
 * permissions and requirements, as the player - and the real shop item (potions, enchants, spawners...).
 * <ul>
 *   <li>{@code /gub shop buy <item> <amount>} and {@code /gub shop sell <item> <amount>}</li>
 *   <li>{@code %gub_shop_<buy|sell|stock|name>_<item>%} - price for one, stock left (-1 = unlimited), display name</li>
 * </ul>
 * {@code <item>} is {@code <section>.<item id>} (e.g. {@code Blocks.stone}) or ESGUI's full path
 * ({@code Blocks.page1.items.stone}).
 */
public final class EconomyShopModule implements BridgeModule, Listener {

    private GameUIBridge plugin;

    @Override public String id() { return "shop"; }
    @Override public String configKey() { return "economyshopgui"; }
    @Override public String requiredPlugin() { return "EconomyShopGUI"; }

    @Override
    public void enable(GameUIBridge plugin) {
        this.plugin = plugin;
        Bukkit.getPluginManager().registerEvents(this, plugin);
    }

    @Override
    public void disable() { HandlerList.unregisterAll(this); }

    /** The buy being made by /gub shop buy (server thread only). */
    private ShopItem buying;

    /** ESGUI 7.3.4's purchaseItem(...) API never works out the price: it charges 0 and skips the balance check.
     *  For our own buys, the price is set here before ESGUI checks the balance and withdraws it. */
    @EventHandler(priority = EventPriority.LOWEST)
    public void onPreTransaction(PreTransactionEvent e) {
        if (buying == null || e.getShopItem() != buying || e.getPrice() > 0) return;
        if (!e.getTransactionType().name().contains("BUY")) return;
        e.setPrice(buying.getBuyPrice(e.getPlayer()) * e.getAmount());
    }

    @Override
    public String placeholder(OfflinePlayer player, String params) {
        int cut = params.indexOf('_');
        if (cut < 0) return null;
        ShopItem item = find(params.substring(cut + 1));
        if (item == null) return "";
        Player online = player == null ? null : player.getPlayer();
        return switch (params.substring(0, cut).toLowerCase(Locale.ROOT)) {
            case "buy" -> number(online != null ? item.getBuyPrice(online) : item.getBuyPrice());
            case "sell" -> number(online != null ? item.getSellPrice(online) : item.getSellPrice());
            case "stock" -> player == null ? "-1" : String.valueOf(EconomyShopGUIHook.getItemStock(item, player.getUniqueId()));
            case "name" -> strip(item.getDisplayname() != null ? item.getDisplayname() : item.getName());
            default -> null;
        };
    }

    @Override
    public boolean action(Player player, String[] args) {
        if (args.length < 3) return false;
        boolean buy = args[0].equalsIgnoreCase("buy");
        if (!buy && !args[0].equalsIgnoreCase("sell")) return false;
        ShopItem item = find(args[1]);
        int amount = parseInt(args[2]);
        if (item == null || amount < 1 || amount > 2304) {   // 2304 = a full inventory of 64-stacks
            msg(player, "shop-unknown-item", "");
            return true;
        }
        if (worldDisabled(player, "shop") || (!buy && worldDisabled(player, "sellall"))) {
            msg(player, "shop-disabled-world", "");
            return true;
        }
        // checkPermissions, checkRequirements, fit the inventory + max buy/sell, ESGUI's own messages - like its shop menu.
        // (The 3-argument API call skips the permission and requirement checks: never use it here.)
        TransactionResult r;
        if (buy) {
            buying = item;
            try { r = EconomyShopGUIHook.purchaseItem(player, item, amount, true, true, true, true); }
            finally { buying = null; }
        } else {
            r = EconomyShopGUIHook.sellItem(player, item, amount, true, true, true, true);
        }
        String result = r.getResult().name();
        if (result.startsWith("SUCCESS")) {
            msg(player, buy ? "shop-bought" : "shop-sold", String.valueOf(r.getAmount()));
        } else {
            msg(player, "shop-" + result.toLowerCase(Locale.ROOT).replace('_', '-'), "");
        }
        return true;
    }

    @Override
    public List<String> tabComplete(Player player, String[] args) {
        return args.length == 1 ? List.of("buy", "sell") : List.of();
    }

    /** ESGUI's "disabled commands in worlds" for /shop also applies to the screens. */
    private static boolean worldDisabled(Player player, String command) {
        org.bukkit.plugin.Plugin esgui = org.bukkit.Bukkit.getPluginManager().getPlugin("EconomyShopGUI");
        if (esgui == null || !esgui.getConfig().getBoolean("enable-disabled-worlds", false)) return false;
        for (String w : esgui.getConfig().getStringList("disabled-worlds-per-command." + command)) {
            if (w.equalsIgnoreCase(player.getWorld().getName())) return true;
        }
        return false;
    }

    /** "Section.id" or a full ESGUI path. */
    private static ShopItem find(String key) {
        ShopItem direct = EconomyShopGUIHook.getShopItem(key);
        if (direct != null) return direct;
        int dot = key.indexOf('.');
        if (dot < 0) return null;
        ShopSection section = EconomyShopGUIHook.getShopSection(key.substring(0, dot));
        if (section == null) return null;
        String id = key.substring(dot + 1);
        for (ShopItem it : section.getShopItems()) {
            String path = it.getItemPath();
            if (path != null && (path.equalsIgnoreCase(key) || path.toLowerCase(Locale.ROOT).endsWith("." + id.toLowerCase(Locale.ROOT)))) return it;
        }
        return null;
    }

    private void msg(Player player, String key, String amount) {
        String text = plugin.getConfig().getString("messages." + key, "");
        if (text.isEmpty()) return;
        player.sendMessage(MiniMessage.miniMessage().deserialize(plugin.getConfig().getString("messages.prefix", "") + text,
                Placeholder.unparsed("amount", amount)));
    }
}
