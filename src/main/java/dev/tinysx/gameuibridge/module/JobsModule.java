package dev.tinysx.gameuibridge.module;

import com.gamingmesh.jobs.Jobs;
import com.gamingmesh.jobs.container.Job;
import com.gamingmesh.jobs.container.JobsPlayer;
import com.gamingmesh.jobs.container.QuestProgression;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;

import java.util.List;
import java.util.Locale;

import static dev.tinysx.gameuibridge.util.Text.*;

/**
 * Jobs Reborn -> GameUI: the player's own quests, so a screen can list them without /jobs quests.
 * <ul>
 *   <li>{@code %gub_jobs_quests_<job>%} - number of quests the player has for that job</li>
 *   <li>{@code %gub_jobs_quest_<job>_<n>_<name|desc|progress|goal|percent|done|reward>%}</li>
 * </ul>
 * The job name is matched without caring about upper/lower case. Spaces in job names: use "-" in the placeholder.
 */
public final class JobsModule implements BridgeModule {

    @Override public String id() { return "jobs"; }
    @Override public String configKey() { return "jobs"; }
    @Override public String requiredPlugin() { return "Jobs"; }

    @Override
    public String placeholder(OfflinePlayer player, String params) {
        if (player == null || !player.isOnline()) return "";
        String[] a = params.split("_");
        if (a.length < 2) return null;
        Job job = job(a[1]);
        if (job == null) return "";
        JobsPlayer jp = Jobs.getPlayerManager().getJobsPlayer(player.getUniqueId());
        if (jp == null) return "";
        List<QuestProgression> quests = jp.getQuestProgressions(job);
        switch (a[0].toLowerCase(Locale.ROOT)) {
            case "quests":
                return String.valueOf(quests.size());
            case "quest": {
                if (a.length < 4) return null;
                int n = parseInt(a[2]);
                if (n < 1 || n > quests.size()) return "";
                QuestProgression q = quests.get(n - 1);
                int goal = Math.max(1, q.getTotalAmountNeeded());
                int done = Math.min(goal, q.getTotalAmountDone());
                return switch (a[3].toLowerCase(Locale.ROOT)) {
                    case "name" -> strip(q.getQuest().getQuestName());
                    case "desc" -> q.getQuest().getDescription().isEmpty() ? "" : strip(q.getQuest().getDescription().get(0));
                    case "progress" -> String.valueOf(q.isCompleted() ? goal : done);
                    case "goal" -> String.valueOf(goal);
                    case "percent" -> String.valueOf(q.isCompleted() ? 100 : done * 100 / goal);
                    case "done" -> yes(q.isCompleted());
                    case "reward" -> number(q.getQuest().getRewardAmount());
                    default -> null;
                };
            }
            default:
                return null;
        }
    }

    private static Job job(String name) {
        String n = name.replace('-', ' ');
        for (Job j : Jobs.getJobs()) {
            if (j.getName().equalsIgnoreCase(n) || j.getName().equalsIgnoreCase(name)) return j;
        }
        return null;
    }

    @Override
    public boolean action(Player player, String[] args) {
        return false;   // joining / leaving: Jobs' own /jobs join|leave already works from a screen
    }
}
