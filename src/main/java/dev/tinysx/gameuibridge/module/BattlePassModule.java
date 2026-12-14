package dev.tinysx.gameuibridge.module;

import dev.tinysx.gameuibridge.GameUIBridge;
import dev.tinysx.gameuibridge.util.Currency;
import io.github.battlepass.BattlePlugin;
import io.github.battlepass.api.BattlePassApi;
import io.github.battlepass.entity.base.UserEntity;
import io.github.battlepass.entity.foreign.UserPendingTierEntity;
import io.github.battlepass.objects.pass.PassType;
import io.github.battlepass.objects.pass.Tier;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;

import java.lang.reflect.Method;
import java.util.*;

/**
 * BattlePass (AdvancedPlugins, 5.x) -> GameUI.
 *
 * <p>Actions (run by the player from a GameUI button):
 * <ul>
 *   <li>{@code /gub bp claim <free|premium> <tier>} - claim one reached tier</li>
 *   <li>{@code /gub bp claimall [free|premium]} - claim every reached tier</li>
 *   <li>{@code /gub bp unlock} - buy the premium pass (modules.battlepass.unlock-premium)</li>
 * </ul>
 *
 * <p>Placeholders ({@code %gub_bp_...%}):
 * <ul>
 *   <li>{@code state_<pass>_<tier>} - claimable | claimed | locked | nopass | none</li>
 *   <li>{@code claimable}, {@code claimable_<pass>} - number of tiers ready to claim</li>
 *   <li>{@code premium} - yes / no</li>
 *   <li>{@code maxtier}, {@code maxtier_<pass>}</li>
 *   <li>{@code rewards_<pass>_<tier>} - reward names, joined with ", "</li>
 *   <li>{@code unlock_enabled}, {@code unlock_price}, {@code unlock_currency}, {@code unlock_afford} - yes / no</li>
 *   <li>{@code quests_<week-N|daily>} - number of quests; {@code quest_<week-N|daily>_<n>_<name|progress|required|percent|done>}
 *       - the n-th quest (1 = first, ordered by quest id)</li>
 * </ul>
 * Claiming does exactly what the BattlePass rewards menu does: reward(user, pass, tier, true), then drop the pending tier.
 */
public final class BattlePassModule implements BridgeModule {

    private static final String FREE = "free", PREMIUM = "premium";
    private static final List<String> PASSES = List.of(FREE, PREMIUM);

    private GameUIBridge plugin;
    private BattlePlugin bp;
    private BattlePassApi api;

    @Override public String id() { return "bp"; }
    @Override public String configKey() { return "battlepass"; }
    @Override public String requiredPlugin() { return "BattlePass"; }

    @Override
    public void enable(GameUIBridge plugin) {
        this.plugin = plugin;
        this.bp = BattlePlugin.getPlugin();
        this.api = BattlePlugin.getApi();
        if (bp == null || api == null) throw new IllegalStateException("BattlePass API is not ready");
    }

    // ---------------------------------------------------------------- placeholders

    @Override
    public String placeholder(OfflinePlayer player, String params) {
        String[] a = params.toLowerCase(Locale.ROOT).split("_");
        switch (a[0]) {
            case "maxtier":
                return String.valueOf(a.length > 1 ? maxTier(a[1]) : bp.getPassCache().getMaxTier());
            case "unlock":
                if (a.length < 2) return null;
                ConfigurationSection u = unlockConfig();
                return switch (a[1]) {
                    case "enabled" -> yes(u.getBoolean("enabled", false));
                    case "price" -> Currency.format(u.getDouble("price", 0));
                    case "currency" -> u.getString("currency", "vault");
                    case "afford" -> player == null ? "no"
                            : yes(has(player, u.getString("currency", "vault"), u.getDouble("price", 0)));
                    default -> null;
                };
            default:
                break;
        }
        if (player == null) return "";
        UserEntity user = user(player);
        if (user == null) return "";
        switch (a[0]) {
            case "premium":
                return yes(user.hasPassId(PREMIUM));
            case "claimable":
                if (a.length > 1) return String.valueOf(claimableTiers(user, a[1]).size());
                return String.valueOf(claimableTiers(user, FREE).size() + claimableTiers(user, PREMIUM).size());
            case "state":
                if (a.length < 3) return null;
                return state(user, a[1], parse(a[2]));
            case "rewards":
                if (a.length < 3) return null;
                return rewardNames(player.getPlayer(), a[1], parse(a[2]));
            case "quests":
                return a.length < 2 ? null : String.valueOf(quests(a[1]).size());
            case "quest":
                if (a.length < 4) return null;
                return quest(user, a[1], parse(a[2]), a[3]);
            default:
                return null;
        }
    }

    private String state(UserEntity user, String pass, int tier) {
        if (!PASSES.contains(pass) || tier < 1 || tierOf(pass, tier) == null) return "none";
        if (user.hasClaimedTier(pass, tier)) return "claimed";
        if (user.hasPendingTier(pass, tier)) return "claimable";   // claimed is checked first: a stale pending row never pays twice
        if (!user.hasPassId(pass)) return "nopass";
        return "locked";
    }

    private String rewardNames(Player player, String pass, int tier) {
        Tier t = tierOf(pass, tier);
        if (t == null) return "";
        List<String> names = new ArrayList<>();
        for (String id : t.getRewardIds()) {
            api.getReward(id).ifPresent(r -> names.add(r.getName(tier, player)));
        }
        return String.join(", ", names);
    }

    /** Quests of a category ("week-1", "daily" = today's daily quests), ordered by id. */
    private List<io.github.battlepass.objects.quests.Quest> quests(String category) {
        List<io.github.battlepass.objects.quests.Quest> out = new ArrayList<>();
        if (category.equals("daily")) {
            if (bp.getDailyQuestReset() != null) out.addAll(bp.getDailyQuestReset().getCurrentQuests());
            return out;
        }
        Map<String, io.github.battlepass.objects.quests.Quest> map = bp.getQuestCache().getQuests(category);
        if (map == null) return out;
        out.addAll(map.values());
        out.sort(Comparator.comparingInt((io.github.battlepass.objects.quests.Quest q) -> parse(q.getId()) < 0 ? Integer.MAX_VALUE : parse(q.getId()))
                .thenComparing(io.github.battlepass.objects.quests.Quest::getId));
        return out;
    }

    private String quest(UserEntity user, String category, int n, String field) {
        List<io.github.battlepass.objects.quests.Quest> list = quests(category);
        if (n < 1 || n > list.size()) return "";
        io.github.battlepass.objects.quests.Quest q = list.get(n - 1);
        java.math.BigDecimal required = q.getRequiredProgress();
        java.math.BigDecimal progress = bp.getQuestController().getQuestProgress(user, q);
        if (progress == null) progress = java.math.BigDecimal.ZERO;
        boolean done = bp.getQuestController().isQuestDone(user, q);
        if (done) progress = required;
        return switch (field) {
            case "name" -> strip(q.getName());
            case "progress" -> progress.min(required).setScale(0, java.math.RoundingMode.DOWN).toPlainString();   // whole numbers: 257.5 -> 257
            case "required" -> required.setScale(0, java.math.RoundingMode.UP).toPlainString();
            case "percent" -> required.signum() == 0 ? "100"
                    : String.valueOf(progress.min(required).multiply(java.math.BigDecimal.valueOf(100)).divide(required, java.math.RoundingMode.DOWN).intValue());
            case "done" -> yes(done);
            default -> null;
        };
    }

    private static String strip(String s) {
        return s == null ? "" : s.replaceAll("(?i)[&\u00a7]([0-9a-fk-or]|#[0-9a-f]{6})", "").replaceAll("<[^>]+>", "");
    }

    // ---------------------------------------------------------------- actions

    @Override
    public boolean action(Player player, String[] args) {
        if (args.length == 0) return false;
        if (!allowed(player)) {
            msg(player, "bp-no-permission");
            return true;
        }
        UserEntity user = user(player);
        if (user == null) {
            msg(player, "bp-not-loaded");
            return true;
        }
        switch (args[0].toLowerCase(Locale.ROOT)) {
            case "claim" -> {
                if (args.length < 3) return false;
                String pass = args[1].toLowerCase(Locale.ROOT);
                int tier = parse(args[2]);
                if (!PASSES.contains(pass) || tier < 1) return false;
                if (!user.hasPendingTier(pass, tier) || user.hasClaimedTier(pass, tier)) {
                    msg(player, "bp-nothing-to-claim");
                    return true;
                }
                if (inventoryFull(player)) return true;
                claim(user, pass, tier);
                msg(player, "bp-claimed", Placeholder.unparsed("count", "1"));
            }
            case "claimall" -> {
                List<String> passes = args.length > 1 ? List.of(args[1].toLowerCase(Locale.ROOT)) : PASSES;
                int count = 0;
                // BattlePass gives the items a tick later: count the free slots now so nothing overflows to the ground
                int free = freeSlots(player);
                for (String pass : passes) {
                    if (!PASSES.contains(pass)) return false;
                    for (int tier : claimableTiers(user, pass)) {
                        Tier t = tierOf(pass, tier);
                        int needed = t == null ? 0 : t.getRewardIds().size();
                        if (needed > free) {
                            if (count > 0) msg(player, "bp-claimed", Placeholder.unparsed("count", String.valueOf(count)));
                            msg(player, "bp-inventory-full");
                            return true;
                        }
                        claim(user, pass, tier);
                        free -= needed;
                        count++;
                    }
                }
                msg(player, count == 0 ? "bp-nothing-to-claim" : "bp-claimed", Placeholder.unparsed("count", String.valueOf(count)));
            }
            case "unlock" -> unlockPremium(player, user);
            default -> {
                return false;
            }
        }
        return true;
    }

    @Override
    public List<String> tabComplete(Player player, String[] args) {
        if (args.length == 1) return List.of("claim", "claimall", "unlock");
        if (args.length == 2 && (args[0].equalsIgnoreCase("claim") || args[0].equalsIgnoreCase("claimall"))) return PASSES;
        return List.of();
    }

    private void claim(UserEntity user, String pass, int tier) {
        api.reward(user, pass, tier, true);
        removePending(user, pass, tier);
    }

    private void unlockPremium(Player player, UserEntity user) {
        ConfigurationSection u = unlockConfig();
        if (!u.getBoolean("enabled", false)) {
            msg(player, "bp-unlock-disabled");
            return;
        }
        if (user.hasPassId(PREMIUM)) {
            msg(player, "bp-already-premium");
            return;
        }
        if (api.hasSeasonEnded()) {
            msg(player, "bp-season-ended");
            return;
        }
        // BattlePass applies a pass change on the next tick: until it is confirmed, a second click must not pay again
        if (!unlocking.add(player.getUniqueId())) return;
        String currency = u.getString("currency", "vault");
        double price = Math.max(0, u.getDouble("price", 0));
        TagResolver priceTag = Placeholder.unparsed("price", Currency.format(price));
        if (!has(player, currency, price) || !take(player, currency, price, user)) {
            unlocking.remove(player.getUniqueId());
            msg(player, "bp-cannot-afford", priceTag);
            return;
        }
        try {
            api.setPassId(user, PREMIUM);
        } catch (Exception e) {
            refund(player, currency, price, user);
            unlocking.remove(player.getUniqueId());
            plugin.getLogger().warning("BattlePass: premium unlock failed for " + player.getName() + ", refunded: " + e);
            msg(player, "bp-unlock-failed", priceTag);
            return;
        }
        java.util.UUID id = player.getUniqueId();
        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            unlocking.remove(id);
            UserEntity now = bp.getUserCache().getOrNull(id);
            if (now == null || !now.hasPassId(PREMIUM)) {   // another plugin cancelled the pass change: give the price back
                refund(player, currency, price, now != null ? now : user);
                plugin.getLogger().warning("BattlePass: premium unlock for " + player.getName() + " did not apply, refunded.");
                if (player.isOnline()) msg(player, "bp-unlock-failed", priceTag);
                return;
            }
            for (String cmd : u.getStringList("commands")) {
                Bukkit.dispatchCommand(Bukkit.getConsoleSender(), cmd.replace("%player%", player.getName()));
            }
            if (player.isOnline()) msg(player, "bp-unlocked", priceTag);
        }, 20L);
    }

    private final java.util.Set<java.util.UUID> unlocking = java.util.concurrent.ConcurrentHashMap.newKeySet();

    private void refund(Player player, String currency, double price, UserEntity user) {
        boolean ok = currency.equalsIgnoreCase("battlepass")
                ? user.updateCurrency(c -> c.add(java.math.BigInteger.valueOf((long) Math.ceil(price)))) != null
                : Currency.give(player, currency, price);
        if (!ok) plugin.getLogger().severe("BattlePass: could not refund " + price + " " + currency + " to " + player.getName() + " - give it back by hand.");
    }

    /** Same gates as BattlePass's own menu: battlepass.use, and battlepass.block when the ban permission is on. */
    private boolean allowed(Player player) {
        if (!player.hasPermission("battlepass.use")) return false;
        try {
            if (bp.getConfig("settings").bool("enable-ban-permission") && player.hasPermission("battlepass.block")) return false;
        } catch (Exception ignored) {
            // older BattlePass without the setting
        }
        return true;
    }

    // ---------------------------------------------------------------- helpers

    private UserEntity user(OfflinePlayer player) {
        return bp.getUserCache().getOrNull(player.getUniqueId());
    }

    /** Pending tiers of a pass, lowest first. */
    private List<Integer> claimableTiers(UserEntity user, String pass) {
        List<Integer> out = new ArrayList<>(user.getPendingTiers(pass));
        out.removeIf(t -> user.hasClaimedTier(pass, t));
        Collections.sort(out);
        return out;
    }

    private Tier tierOf(String pass, int tier) {
        PassType type = bp.getPassCache().passTypeOfId(pass);
        return type == null ? null : type.getTiers().get(tier);
    }

    private int maxTier(String pass) {
        PassType type = bp.getPassCache().passTypeOfId(pass);
        return type == null || type.getTiers().isEmpty() ? 0 : type.getTiers().lastKey();
    }

    /** Same as the BattlePass rewards menu: remove the pending entry from the user and from the database. */
    private void removePending(UserEntity user, String pass, int tier) {
        Object foreign = foreignPending(user);   // ormlite type, read by reflection so the bridge builds without ormlite
        user.getPendingTiers().removeIf(e -> {
            boolean match = e.getPass().equalsIgnoreCase(pass) && e.getTier() == tier;
            if (match) removeForeign(e, foreign);
            return match;
        });
    }

    private static Method removeForeign;

    private Object foreignPending(UserEntity user) {
        try {
            return UserEntity.class.getMethod("getForeignPending").invoke(user);
        } catch (ReflectiveOperationException e) {
            return null;
        }
    }

    private void removeForeign(UserPendingTierEntity entity, Object foreign) {
        try {
            if (removeForeign == null) {
                Class<?> util = Class.forName("net.advancedplugins.utils.data.cache.util.LiveCacheUtil");
                for (Method m : util.getMethods()) {
                    if (m.getName().equals("removeForeign") && m.getParameterCount() == 3) removeForeign = m;
                }
            }
            removeForeign.invoke(null, bp.getUserCache(), entity, foreign);
        } catch (ReflectiveOperationException | NullPointerException ex) {
            plugin.getLogger().warning("BattlePass: could not remove a claimed tier from storage: " + ex);
        }
    }

    /** vault | playerpoints | battlepass (the pass's own currency). */
    private boolean has(OfflinePlayer player, String currency, double price) {
        if (!currency.equalsIgnoreCase("battlepass")) return Currency.has(player, currency, price);
        UserEntity user = user(player);
        return user != null && user.getCurrency().doubleValue() >= price;
    }

    private boolean take(Player player, String currency, double price, UserEntity user) {
        if (!currency.equalsIgnoreCase("battlepass")) return Currency.take(player, currency, price);
        java.math.BigInteger cost = java.math.BigInteger.valueOf((long) Math.ceil(price));
        if (user.getCurrency().compareTo(cost) < 0) return false;
        user.updateCurrency(c -> c.subtract(cost));
        return true;
    }

    private static int freeSlots(Player player) {
        int n = 0;
        for (org.bukkit.inventory.ItemStack it : player.getInventory().getStorageContents()) if (it == null || it.getType().isAir()) n++;
        return n;
    }

    private boolean inventoryFull(Player player) {
        if (player.getInventory().firstEmpty() != -1) return false;
        msg(player, "bp-inventory-full");
        return true;
    }

    private ConfigurationSection unlockConfig() {
        ConfigurationSection s = plugin.getConfig().getConfigurationSection("modules.battlepass.unlock-premium");
        return s != null ? s : plugin.getConfig().createSection("modules.battlepass.unlock-premium");
    }

    private void msg(Player player, String key, TagResolver... tags) {
        String text = plugin.getConfig().getString("messages." + key, "");
        if (text.isEmpty()) return;
        player.sendMessage(MiniMessage.miniMessage().deserialize(plugin.getConfig().getString("messages.prefix", "") + text, tags));
    }

    private static int parse(String s) {
        try {
            return Integer.parseInt(s);
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    private static String yes(boolean b) { return b ? "yes" : "no"; }
}
