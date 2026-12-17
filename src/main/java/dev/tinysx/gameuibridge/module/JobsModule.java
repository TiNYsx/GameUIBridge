package dev.tinysx.gameuibridge.module;

import com.gamingmesh.jobs.Jobs;
import com.gamingmesh.jobs.container.Job;
import com.gamingmesh.jobs.container.JobsPlayer;
import com.gamingmesh.jobs.container.QuestObjective;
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
 *   <li>{@code %gub_jobs_quest_<job>_<n>_<name|desc|progress|goal|percent|done|reward|expires>%}</li>
 *   <li>{@code %gub_jobs_quest_<job>_<n>_desc_<line>%} - a line of the quest's RewardDesc (1 = first)</li>
 *   <li>{@code %gub_jobs_quest_<job>_<n>_objectives%}, {@code %gub_jobs_quest_<job>_<n>_obj_<k>_<text|progress|goal>%}
 *       - each objective, e.g. text "BREW GLOWSTONE DUST", progress 1, goal 2</li>
 *   <li>{@code %gub_jobs_points%} - the player's Jobs points, e.g. 0, 12.5, 1,250 (Jobs' own placeholder shows 00.0)</li>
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
        if (params.equalsIgnoreCase("points")) {
            JobsPlayer p = Jobs.getPlayerManager().getJobsPlayer(player.getUniqueId());
            double v = p == null || p.getPointsData() == null ? 0 : p.getPointsData().getCurrentPoints();
            return new java.text.DecimalFormat("#,##0.#", java.text.DecimalFormatSymbols.getInstance(Locale.ROOT)).format(v);
        }
        String[] a = params.split("_");
        if (a.length < 2) return null;
        Job job = job(a[1]);
        if (job == null) return "";
        JobsPlayer jp = Jobs.getPlayerManager().getJobsPlayer(player.getUniqueId());
        if (jp == null) return "";
        if (!jp.isInJob(job)) return a[0].equalsIgnoreCase("quests") ? "0" : "";   // never hands out quests for a job the player hasn't joined
        List<QuestProgression> quests = jp.getQuestProgressions(job);
        switch (a[0].toLowerCase(Locale.ROOT)) {
            case "quests":
                return String.valueOf(quests.size());
            case "quest": {
                if (a.length < 4) return null;
                int n = parseInt(a[2]);
                if (n < 1 || n > quests.size()) return "";
                QuestProgression q = quests.get(n - 1);
                if (a[3].equalsIgnoreCase("desc") && a.length >= 5) {
                    int line = parseInt(a[4]);
                    List<String> d = q.getQuest().getDescription();
                    return line < 1 || line > d.size() ? "" : strip(d.get(line - 1));
                }
                List<QuestObjective> objs = new java.util.ArrayList<>();
                q.getQuest().getObjectives().values().forEach(m -> objs.addAll(m.values()));
                if (a[3].equalsIgnoreCase("objectives")) return String.valueOf(objs.size());
                if (a[3].equalsIgnoreCase("obj") && a.length >= 6) {
                    int k = parseInt(a[4]);
                    if (k < 1 || k > objs.size()) return "";
                    QuestObjective o = objs.get(k - 1);
                    int og = Math.max(1, o.getAmount());
                    return switch (a[5].toLowerCase(Locale.ROOT)) {
                        case "text" -> (o.getAction().getName() + " " + o.getTargetName().replace('_', ' ')).toUpperCase(Locale.ROOT);
                        case "progress" -> String.valueOf(q.isCompleted() ? og : Math.min(og, q.getAmountDone(o)));
                        case "goal" -> String.valueOf(og);
                        default -> null;
                    };
                }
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
                    case "expires" -> left(q.getValidUntil());
                    default -> null;
                };
            }
            default:
                return null;
        }
    }

    /** "5H 12M" until the quest is replaced. */
    private static String left(long until) {
        long s = Math.max(0, (until - System.currentTimeMillis()) / 1000);
        long h = s / 3600, m = s % 3600 / 60;
        return h > 0 ? h + "H " + m + "M" : m + "M";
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
