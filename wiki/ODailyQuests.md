# O'DailyQuests

Module id `odq` · config `modules.odailyquests` · needs ODailyQuests

**Delivery (GET) quests** are finished by handing the items in, which O'DailyQuests only allows by clicking the quest in
its `/dq` menu. `/gub odq deliver` goes through the very same code, so O'DailyQuests checks and takes the items and
gives the reward.

`<n>` = the n-th quest, in the same order as O'DailyQuests' own menu and its `%odailyquests_..._<n>%` placeholders.

## Commands

| Command | What |
|---|---|
| `/gub odq deliver <n>` | hand in the items of the n-th quest |

## Placeholders

| Placeholder | Value |
|---|---|
| `%gub_odq_quests%` | number of quests the player has today |
| `%gub_odq_<n>_name%` / `_desc%` | quest name / first description line |
| `%gub_odq_<n>_progress%` / `_required%` / `_percent%` | progress |
| `%gub_odq_<n>_done%` | `yes` / `no` |
| `%gub_odq_<n>_type%` | the quest type, e.g. `GET`, `BREAK` |
| `%gub_odq_<n>_deliver%` | `yes` when it's an open GET quest (show a "hand in" hint) |

## Example

```yaml
actions:
  - { type: RUN_COMMAND, target: 'gub odq deliver 2', if: "{= %gub_odq_2_deliver% == 'yes' }" }
```
