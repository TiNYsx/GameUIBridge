package dev.tinysx.gameuibridge.module;

import dev.tinysx.gameuibridge.GameUIBridge;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;

import java.util.List;

/**
 * One plugin bridged into GameUI.
 * Placeholders: %gub_<id>_<params>%   Actions: /gub <id> <args...> (run by the player, with the plugin's own checks).
 */
public interface BridgeModule {

    /** Short id used in placeholders and commands, e.g. "bp". */
    String id();

    /** config.yml key under modules:, e.g. "battlepass". */
    String configKey();

    /** Plugin that must be enabled for this module to load (null = always). */
    String requiredPlugin();

    default void enable(GameUIBridge plugin) {}

    default void disable() {}

    /** Value of %gub_<id>_<params>%, or null when unknown. */
    String placeholder(OfflinePlayer player, String params);

    /** /gub <id> <args>. Returns false when the arguments are not understood. */
    boolean action(Player player, String[] args);

    default List<String> tabComplete(Player player, String[] args) { return List.of(); }
}
