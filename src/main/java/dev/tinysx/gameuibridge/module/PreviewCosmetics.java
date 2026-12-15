package dev.tinysx.gameuibridge.module;

import org.bukkit.entity.Player;

import java.util.List;

/** Worn cosmetics for the player preview. Each plugin's API sits in its own class, loaded only when that plugin is installed. */
final class PreviewCosmetics {

    private PreviewCosmetics() {}

    static void cmc(Player p, List<PreviewModule.Worn> out) { Cmc.read(p, out); }

    static void hmcc(Player p, List<PreviewModule.Worn> out) { Hmcc.read(p, out); }

    static void mcc(Player p, List<PreviewModule.Worn> out) { Mcc.read(p, out); }

    private static final class Mcc {
        static void read(Player p, List<PreviewModule.Worn> out) {
            var profile = io.lumine.cosmetics.MCCosmeticsPlugin.inst().getProfiles().getProfile(p);
            if (profile == null) return;
            for (var eq : profile.getEquipped().values()) {
                var c = eq.getCosmetic();
                if (!(c instanceof io.lumine.cosmetics.api.cosmetics.ItemCosmetic ic)) continue;
                // the cosmetic's class says what it is (Hat, BackAccessory, Offhand); its type string is the fallback
                String t = (c.getClass().getSimpleName() + " " + c.getType()).toUpperCase(java.util.Locale.ROOT);
                String kind = t.contains("HAT") || t.contains("HEAD") ? "head" : t.contains("BACK") ? "back"
                        : t.contains("OFFHAND") || t.contains("HAND") ? "hand" : null;
                if (kind == null) continue;
                var item = ic.getCosmetic(eq);
                if (item != null) out.add(new PreviewModule.Worn(kind, item));
            }
        }
    }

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
                if (item == null) continue;
                item = item.clone();
                if (a.isDyeable()) dye(item, a.getColor());   // the preview copy may carry the default colour
                out.add(new PreviewModule.Worn(kind, item));
            }
        }
    }

    /** colour an item the ways Minecraft dyes models: potion colour, leather colour (dyed_color) */
    static void dye(org.bukkit.inventory.ItemStack item, int rgb) {
        var meta = item.getItemMeta();
        var c = org.bukkit.Color.fromRGB(rgb & 0xFFFFFF);
        if (meta instanceof org.bukkit.inventory.meta.PotionMeta pm) pm.setColor(c);
        else if (meta instanceof org.bukkit.inventory.meta.LeatherArmorMeta lm) lm.setColor(c);
        else if (meta instanceof org.bukkit.inventory.meta.MapMeta mm) mm.setColor(c);
        else return;
        item.setItemMeta(meta);
    }

    private static final class Hmcc {
        static void read(Player p, List<PreviewModule.Worn> out) {
            var user = com.hibiscusmc.hmccosmetics.api.HMCCosmeticsAPI.getUser(p.getUniqueId());
            if (user == null) return;
            for (var c : user.getCosmetics()) {
                String slot = c.getSlot().getName().toUpperCase(java.util.Locale.ROOT);
                String kind = slot.contains("HELMET") ? "head" : slot.contains("BACKPACK") ? "back" : slot.contains("BALLOON") ? "balloon"
                        : slot.contains("OFFHAND") ? "hand" : null;
                if (kind == null) continue;   // armour pieces and main-hand items: not drawn on the preview
                var item = user.getUserCosmeticItem(c);
                if (item != null) out.add(new PreviewModule.Worn(kind, item));
            }
        }
    }
}
