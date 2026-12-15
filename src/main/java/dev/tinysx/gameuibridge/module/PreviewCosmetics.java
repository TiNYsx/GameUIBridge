package dev.tinysx.gameuibridge.module;

import org.bukkit.entity.Player;

import java.util.List;

/** Worn cosmetics for the player preview. Each plugin's API sits in its own class, loaded only when that plugin is installed. */
final class PreviewCosmetics {

    private PreviewCosmetics() {}

    static void cmc(Player p, List<PreviewModule.Worn> out) { Cmc.read(p, out); }

    static void hmcc(Player p, List<PreviewModule.Worn> out) { Hmcc.read(p, out); }

    private static final class Cmc {
        static void read(Player p, List<PreviewModule.Worn> out) {
            for (Object o : dev.lone.cosmeticscore.api.temporary.CosmeticsCoreApi.getEquippedCosmeticsAccessors(p)) {
                if (!(o instanceof dev.lone.cosmeticscore.api.temporary.CosmeticAccessor a)) continue;
                String kind = switch (a.getType().name()) {
                    case "HAT" -> "head";
                    case "BODY_ITEM", "BODY_ENTITY_ITEMSADDER" -> "back";
                    default -> "balloon";
                };
                // the worn model (dyed) is on the holder entity; the menu icon is the fallback
                org.bukkit.inventory.ItemStack item = null;
                if (a.isHolderEntityValid() && a.getHolderEntity() instanceof org.bukkit.entity.ItemDisplay d) item = d.getItemStack();
                if (item == null || item.getType().isAir()) item = a.getGuiModelItem();
                if (item != null) out.add(new PreviewModule.Worn(kind, item.clone()));
            }
        }
    }

    private static final class Hmcc {
        static void read(Player p, List<PreviewModule.Worn> out) {
            var user = com.hibiscusmc.hmccosmetics.api.HMCCosmeticsAPI.getUser(p.getUniqueId());
            if (user == null) return;
            for (var c : user.getCosmetics()) {
                String slot = c.getSlot().getName().toUpperCase(java.util.Locale.ROOT);
                String kind = slot.contains("HELMET") ? "head" : slot.contains("BACKPACK") ? "back" : slot.contains("BALLOON") ? "balloon" : null;
                if (kind == null) continue;   // hand items and armour pieces: the player model shows armour itself
                var item = user.getUserCosmeticItem(c);
                if (item != null) out.add(new PreviewModule.Worn(kind, item));
            }
        }
    }
}
