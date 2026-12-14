package dev.tinysx.gameuibridge.module;

import dev.lone.cosmeticscore.api.temporary.CosmeticAccessor;
import dev.lone.cosmeticscore.api.temporary.CosmeticsCoreApi;
import dev.tinysx.gameuibridge.util.Colors;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;

import java.util.List;
import java.util.Locale;

import static dev.tinysx.gameuibridge.util.Text.yes;

/**
 * CosmeticsCore -> GameUI.
 * <ul>
 *   <li>{@code /gub cmc dye <id> <#RRGGBB>} - dye a worn, dyeable cosmetic (no dye menu)</li>
 *   <li>{@code %gub_cmc_owned_<id>%} - yes / no (CosmeticsCore's wear permission)</li>
 *   <li>{@code %gub_cmc_worn_<id>%} - yes / no; {@code %gub_cmc_color_<id>%} - #RRGGBB of a worn cosmetic</li>
 * </ul>
 */
public final class CosmeticsCoreModule implements BridgeModule {

    private static final String WEAR = "cosmeticscore.user.cosmetics.wear.";

    @Override public String id() { return "cmc"; }
    @Override public String configKey() { return "cosmeticscore"; }
    @Override public String requiredPlugin() { return "CosmeticsCore"; }

    @Override
    public String placeholder(OfflinePlayer player, String params) {
        Player p = player == null ? null : player.getPlayer();
        if (p == null) return "no";
        int cut = params.indexOf('_');
        if (cut < 0) return null;
        String id = params.substring(cut + 1);
        return switch (params.substring(0, cut).toLowerCase(Locale.ROOT)) {
            case "owned" -> yes(p.hasPermission(WEAR + id) || p.hasPermission(WEAR + "*"));
            case "worn" -> yes(worn(p, id) != null);
            case "color" -> {
                CosmeticAccessor a = worn(p, id);
                yield a == null ? "" : String.format("#%06X", a.getColor() & 0xFFFFFF);
            }
            default -> null;
        };
    }

    @Override
    public boolean action(Player player, String[] args) {
        if (args.length < 3 || !args[0].equalsIgnoreCase("dye")) return false;
        CosmeticAccessor a = worn(player, args[1]);
        int rgb = Colors.parse(args[2]);
        if (a != null && a.isDyeable() && rgb >= 0) a.setColor(rgb);
        return true;
    }

    @Override
    public List<String> tabComplete(Player player, String[] args) {
        return args.length == 1 ? List.of("dye") : List.of();
    }

    private static CosmeticAccessor worn(Player p, String id) {
        for (Object o : CosmeticsCoreApi.getEquippedCosmeticsAccessors(p)) {
            if (o instanceof CosmeticAccessor a && a.getKey().equalsIgnoreCase(id)) return a;
        }
        return null;
    }
}
