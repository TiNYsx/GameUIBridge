package dev.tinysx.gameuibridge.module;

import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;

/**
 * ODailyQuests -> GameUI. Plan (ids from docs/GAP_REPORT.md):
 * ODQ-1 /gub odq deliver <n>    take the required items, complete the quest through the ODailyQuests API
 * ODQ-2 %gub_odq_<n>_icon|reward_<line>%
 */
public final class ODailyQuestsModule implements BridgeModule {

    @Override public String id() { return "odq"; }
    @Override public String configKey() { return "odailyquests"; }
    @Override public String requiredPlugin() { return "ODailyQuests"; }

    @Override
    public String placeholder(OfflinePlayer player, String params) {
        return null;   // TODO see class comment
    }

    @Override
    public boolean action(Player player, String[] args) {
        return false;  // TODO see class comment
    }
}
