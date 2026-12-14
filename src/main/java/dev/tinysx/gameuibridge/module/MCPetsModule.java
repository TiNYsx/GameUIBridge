package dev.tinysx.gameuibridge.module;

import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;

/**
 * MCPets -> GameUI. Plan (ids from docs/GAP_REPORT.md):
 * PET-1 /gub pets summon <id> | dismiss    as the player, MCPets' own permission check (no console)
 * PET-2 %gub_pets_owned_<id>%
 * PET-3 /gub pets inventory, skin placeholders (optional)
 */
public final class MCPetsModule implements BridgeModule {

    @Override public String id() { return "pets"; }
    @Override public String configKey() { return "mcpets"; }
    @Override public String requiredPlugin() { return "MCPets"; }

    @Override
    public String placeholder(OfflinePlayer player, String params) {
        return null;   // TODO see class comment
    }

    @Override
    public boolean action(Player player, String[] args) {
        return false;  // TODO see class comment
    }
}
