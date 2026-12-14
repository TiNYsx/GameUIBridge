package dev.tinysx.gameuibridge.module;

import fr.nocsy.mcpets.data.Pet;
import fr.nocsy.mcpets.data.PetDespawnReason;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import static dev.tinysx.gameuibridge.util.Text.yes;

/**
 * MCPets -> GameUI. Summons as the player, the same way as clicking the pet in MCPets' menu
 * (MCPets' own permission check and messages), so screens no longer need a console command.
 * <ul>
 *   <li>{@code /gub pets summon <id>} - summon (or, when that pet is already out, send it back)</li>
 *   <li>{@code /gub pets dismiss} - send every active pet back</li>
 *   <li>{@code %gub_pets_owned_<id>%} - yes / no (the player may summon it)</li>
 *   <li>{@code %gub_pets_active_<id>%} - yes / no; {@code %gub_pets_active%} - id of the active pet</li>
 * </ul>
 */
public final class MCPetsModule implements BridgeModule {

    private dev.tinysx.gameuibridge.GameUIBridge plugin;

    @Override public void enable(dev.tinysx.gameuibridge.GameUIBridge plugin) { this.plugin = plugin; }

    @Override public String id() { return "pets"; }
    @Override public String configKey() { return "mcpets"; }
    @Override public String requiredPlugin() { return "MCPets"; }

    @Override
    public String placeholder(OfflinePlayer player, String params) {
        if (player == null) return "";
        String p = params.toLowerCase(Locale.ROOT);
        if (p.equals("active")) {
            List<Pet> active = Pet.getActivePetsForOwner(player.getUniqueId());
            return active == null || active.isEmpty() ? "" : active.get(0).getId();
        }
        if (p.startsWith("active_")) return yes(isActive(player, params.substring(7)));
        if (p.startsWith("owned_")) {
            Player online = player.getPlayer();
            Pet pet = Pet.getFromId(params.substring(6));
            if (online == null || pet == null) return "no";
            String perm = pet.getPermission();
            return yes(perm == null || perm.isEmpty() || online.hasPermission(perm));
        }
        return null;
    }

    @Override
    public boolean action(Player player, String[] args) {
        if (args.length == 0) return false;
        switch (args[0].toLowerCase(Locale.ROOT)) {
            case "summon" -> {
                if (args.length < 2) return false;
                if (!player.hasPermission("mcpets.use")) return true;   // same as MCPets' own /mcpets menu
                if (isActive(player, args[1])) {
                    dismiss(player, args[1]);
                    return true;
                }
                Pet pet = Pet.getFromId(args[1]);
                if (pet == null) return true;
                String perm = pet.getPermission();
                if (perm != null && !perm.isEmpty() && !player.hasPermission(perm)) return true;   // MCPets checks too: belt and braces
                // A few ticks later: a GameUI screen that was just closed gives the player back their real position first,
                // otherwise MCPets sees the owner "far away", keeps teleporting the pet and revokes it.
                org.bukkit.Bukkit.getScheduler().runTaskLater(plugin, () -> {
                    if (player.isOnline() && !isActive(player, args[1])) pet.copy().spawnWithMessage(player);   // MCPets' own checks + messages
                }, 5L);
            }
            case "dismiss" -> dismiss(player, null);
            default -> {
                return false;
            }
        }
        return true;
    }

    @Override
    public List<String> tabComplete(Player player, String[] args) {
        if (args.length == 1) return List.of("summon", "dismiss");
        if (args.length == 2 && args[0].equalsIgnoreCase("summon")) {
            List<String> ids = new ArrayList<>();
            for (Pet p : Pet.getAvailablePets(player)) ids.add(p.getId());
            return ids;
        }
        return List.of();
    }

    private static boolean isActive(OfflinePlayer player, String id) {
        List<Pet> active = Pet.getActivePetsForOwner(player.getUniqueId());
        if (active == null) return false;
        for (Pet p : active) if (p.getId().equalsIgnoreCase(id) && p.isStillHere()) return true;
        return false;
    }

    private static void dismiss(Player player, String id) {
        List<Pet> active = Pet.getActivePetsForOwner(player.getUniqueId());
        if (active == null) return;
        for (Pet p : new ArrayList<>(active)) {
            if (id == null || p.getId().equalsIgnoreCase(id)) p.despawn(PetDespawnReason.REVOKE);
        }
    }
}
