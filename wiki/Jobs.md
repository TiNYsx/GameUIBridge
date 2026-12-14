# Jobs Reborn

Module id `jobs` · config `modules.jobs` · needs Jobs

Shows **the player's own** daily quests of a job (Jobs picks them at random per player), so a screen doesn't need
`/jobs quests`. Joining and leaving still use Jobs' own `/jobs join <job>` / `/jobs leave <job>`.

`<job>` is the job name, any upper/lower case. Use `-` for spaces (`Wood-Cutter`).

## Placeholders

| Placeholder | Value |
|---|---|
| `%gub_jobs_quests_<job>%` | number of quests the player has for that job |
| `%gub_jobs_quest_<job>_<n>_name%` | quest name |
| `%gub_jobs_quest_<job>_<n>_desc%` | first line of the quest's `RewardDesc` |
| `%gub_jobs_quest_<job>_<n>_desc_<line>%` | a line of `RewardDesc` (1 = first) |
| `%gub_jobs_quest_<job>_<n>_progress%` / `_goal%` | all objectives together |
| `%gub_jobs_quest_<job>_<n>_percent%` | 0–100 |
| `%gub_jobs_quest_<job>_<n>_done%` | `yes` / `no` |
| `%gub_jobs_quest_<job>_<n>_reward%` | the quest's reward amount |
| `%gub_jobs_quest_<job>_<n>_expires%` | time until Jobs gives new quests, e.g. `5H 12M` |
| `%gub_jobs_quest_<job>_<n>_objectives%` | number of objectives |
| `%gub_jobs_quest_<job>_<n>_obj_<k>_text%` | e.g. `BREW GLOWSTONE DUST` |
| `%gub_jobs_quest_<job>_<n>_obj_<k>_progress%` / `_goal%` | one objective's progress |

## Example: quest row + hover tooltip

```yaml
- type: TEXT
  text: '%gub_jobs_quest_brewer_1_name%'
  visible: "{= %gub_jobs_quests_brewer% >= 1 }"
- type: IMAGE                       # the row: hovering it shows the tooltip group
  id: row1
  hitboxOnly: true
  reveals: tip1
- type: TEXT
  text: '%gub_jobs_quest_brewer_1_obj_1_text%  %gub_jobs_quest_brewer_1_obj_1_progress%/%gub_jobs_quest_brewer_1_obj_1_goal%'
  startHidden: true
  revealGroup: tip1
  visible: "{= %gub_jobs_quest_brewer_1_objectives% >= 1 }"
```
