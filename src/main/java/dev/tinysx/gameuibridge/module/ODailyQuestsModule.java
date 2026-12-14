package dev.tinysx.gameuibridge.module;

import com.ordwen.odailyquests.api.ODailyQuestsAPI;
import com.ordwen.odailyquests.quests.player.PlayerQuests;
import com.ordwen.odailyquests.quests.player.progression.Progression;
import com.ordwen.odailyquests.quests.player.progression.clickable.ClickableChecker;
import com.ordwen.odailyquests.quests.player.progression.clickable.QuestContext;
import com.ordwen.odailyquests.quests.types.AbstractQuest;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import static dev.tinysx.gameuibridge.util.Text.*;

/**
 * O'DailyQuests -> GameUI.
 * <ul>
 *   <li>{@code /gub odq deliver <n>} - hand in the items of the n-th quest (GET quests), exactly like clicking it in /dq</li>
 *   <li>{@code %gub_odq_quests%} - number of quests the player has today</li>
 *   <li>{@code %gub_odq_<n>_<name|desc|progress|required|percent|done|type|deliver>%} - deliver = yes for an open GET quest</li>
 * </ul>
 * n = 1 is the first quest, in the same order as O'DailyQuests' own menu and placeholders.
 */
public final class ODailyQuestsModule implements BridgeModule {

    /** O'DailyQuests' own click handler; it has no abstract methods, we only need its public processQuestCompletion. */
    private ClickableChecker checker;

    @Override public String id() { return "odq"; }
    @Override public String configKey() { return "odailyquests"; }
    @Override public String requiredPlugin() { return "ODailyQuests"; }

    @Override
    public String placeholder(OfflinePlayer player, String params) {
        if (player == null || player.getName() == null) return "";
        List<Map.Entry<AbstractQuest, Progression>> quests = quests(player.getName());
        String[] a = params.toLowerCase(Locale.ROOT).split("_");
        if (a[0].equals("quests")) return String.valueOf(quests.size());
        if (a.length < 2) return null;
        int n = parseInt(a[0]);
        if (n < 1 || n > quests.size()) return "";
        AbstractQuest q = quests.get(n - 1).getKey();
        Progression p = quests.get(n - 1).getValue();
        int required = Math.max(1, p.getRequiredAmount());
        int progress = p.isAchieved() ? required : Math.min(required, p.getAdvancement());
        return switch (a[1]) {
            case "name" -> strip(q.getQuestName());
            case "desc" -> q.getQuestDesc().isEmpty() ? "" : strip(q.getQuestDesc().get(0));
            case "progress" -> String.valueOf(progress);
            case "required" -> String.valueOf(required);
            case "percent" -> String.valueOf(progress * 100 / required);
            case "done" -> yes(p.isAchieved());
            case "type" -> q.getQuestType();
            case "deliver" -> yes(!p.isAchieved() && "GET".equalsIgnoreCase(q.getQuestType()));
            default -> null;
        };
    }

    @Override
    public boolean action(Player player, String[] args) {
        if (args.length < 2 || !args[0].equalsIgnoreCase("deliver")) return false;
        if (!player.hasPermission("odailyquests.progress")) return true;   // O'DailyQuests' own "may progress" permission
        List<Map.Entry<AbstractQuest, Progression>> quests = quests(player.getName());
        int n = parseInt(args[1]);
        if (n < 1 || n > quests.size()) return true;
        Map.Entry<AbstractQuest, Progression> e = quests.get(n - 1);
        if (e.getValue().isAchieved()) return true;
        // Same path as clicking the quest in /dq: O'DailyQuests checks and takes the items and gives the reward.
        if (checker == null) checker = new ClickableChecker() {};
        checker.processQuestCompletion(new QuestContext.Builder(player).clickedItem(e.getKey().getMenuItem()).build());
        return true;
    }

    @Override
    public List<String> tabComplete(Player player, String[] args) {
        return args.length == 1 ? List.of("deliver") : List.of();
    }

    private static List<Map.Entry<AbstractQuest, Progression>> quests(String name) {
        PlayerQuests pq = ODailyQuestsAPI.getPlayerQuests(name);
        return pq == null ? List.of() : new ArrayList<>(pq.getQuests().entrySet());
    }
}
