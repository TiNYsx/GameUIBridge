package dev.tinysx.gameuibridge.module;

import com.hibiscusmc.hmccosmetics.api.HMCCosmeticsAPI;
import com.hibiscusmc.hmccosmetics.cosmetic.Cosmetic;
import com.hibiscusmc.hmccosmetics.user.CosmeticUser;
import dev.tinysx.gameuibridge.util.Colors;
import org.bukkit.Color;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;

import java.util.List;
import java.util.Locale;

import static dev.tinysx.gameuibridge.util.Text.yes;

/**
 * HMCCosmetics -> GameUI.
 * <ul>
 *   <li>{@code /gub hmcc dye <id> <#RRGGBB>} - equip / re-dye in one step (HMCC skips "apply" for a worn cosmetic)</li>
 *   <li>{@code %gub_hmcc_owned_<id>%} - yes / no (HMCC's own canEquip check)</li>
 *   <li>{@code %gub_hmcc_worn_<id>%} - yes / no</li>
 * </ul>
 */
public final class HMCCosmeticsModule implements BridgeModule {

    @Override public String id() { return "hmcc"; }
    @Override public String configKey() { return "hmccosmetics"; }
    @Override public String requiredPlugin() { return "HMCCosmetics"; }

    @Override
    public String placeholder(OfflinePlayer player, String params) {
        if (player == null || !player.isOnline()) return "no";
        int cut = params.indexOf('_');
        if (cut < 0) return null;
        Cosmetic c = HMCCosmeticsAPI.getCosmetic(params.substring(cut + 1));
        CosmeticUser user = HMCCosmeticsAPI.getUser(player.getUniqueId());
        if (c == null || user == null) return "no";
        return switch (params.substring(0, cut).toLowerCase(Locale.ROOT)) {
            case "owned" -> yes(user.canEquipCosmetic(c, false));
            case "worn" -> yes(worn(user, c));
            default -> null;
        };
    }

    @Override
    public boolean action(Player player, String[] args) {
        if (args.length < 3 || !args[0].equalsIgnoreCase("dye")) return false;
        if (!player.hasPermission("hmccosmetics.cmd.dye")) return true;   // HMCC's own dye permission
        Cosmetic c = HMCCosmeticsAPI.getCosmetic(args[1]);
        CosmeticUser user = HMCCosmeticsAPI.getUser(player.getUniqueId());
        int rgb = Colors.parse(args[2]);
        if (c == null || user == null || rgb < 0 || !c.isDyeable() || !user.canEquipCosmetic(c, false)) return true;
        if (worn(user, c)) HMCCosmeticsAPI.unequipCosmetic(user, c.getSlot());
        HMCCosmeticsAPI.equipCosmetic(user, c, Color.fromRGB(rgb));
        return true;
    }

    @Override
    public List<String> tabComplete(Player player, String[] args) {
        return args.length == 1 ? List.of("dye") : List.of();
    }

    private static boolean worn(CosmeticUser user, Cosmetic c) {
        Cosmetic now = user.getCosmetic(c.getSlot());
        return now != null && now.getId().equalsIgnoreCase(c.getId());
    }
}
