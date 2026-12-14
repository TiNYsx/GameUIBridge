# BattlePass (AdvancedPlugins 5.x)

Module id `bp` · config `modules.battlepass` · needs BattlePass

Claiming does exactly what BattlePass's own rewards menu does (`reward(user, pass, tier, true)`, then the pending tier
is removed), so a tier can never pay twice.

## Commands

| Command | What |
|---|---|
| `/gub bp claim <free\|premium> <tier>` | claim one reached tier |
| `/gub bp claimall [free\|premium]` | claim every reached tier (both passes without an argument); stops when the inventory is full |
| `/gub bp unlock` | buy the premium pass — price and currency in [config](Configuration#modules), off by default |

After `unlock`, BattlePass itself makes the premium rewards of the tiers already reached claimable.

## Placeholders

| Placeholder | Value |
|---|---|
| `%gub_bp_state_<pass>_<tier>%` | `claimable`, `claimed`, `locked` (not reached), `nopass` (premium tier, no premium pass), `none` (no such tier) |
| `%gub_bp_claimable%` | tiers ready to claim, both passes |
| `%gub_bp_claimable_<pass>%` | tiers ready to claim on one pass |
| `%gub_bp_premium%` | `yes` / `no` |
| `%gub_bp_maxtier%`, `%gub_bp_maxtier_<pass>%` | highest tier |
| `%gub_bp_rewards_<pass>_<tier>%` | reward names of a tier, joined with `, ` |
| `%gub_bp_unlock_enabled%` | `yes` / `no` |
| `%gub_bp_unlock_price%` | e.g. `50,000` |
| `%gub_bp_unlock_currency%` | `vault`, `playerpoints` or `battlepass` |
| `%gub_bp_unlock_afford%` | `yes` / `no` |
| `%gub_bp_quests_<category>%` | number of quests; category = `week-1`, `week-2`, … or `daily` (today's daily quests) |
| `%gub_bp_quest_<category>_<n>_name%` | quest name (colours removed) |
| `%gub_bp_quest_<category>_<n>_progress%` / `_required%` | whole numbers, progress never above required |
| `%gub_bp_quest_<category>_<n>_percent%` | 0–100 |
| `%gub_bp_quest_<category>_<n>_done%` | `yes` / `no` |

`<pass>` is `free` or `premium`. Quests are ordered by quest id (`1`, `2`, …).

BattlePass's own placeholders (`%battlepass_tier%`, `%battlepass_points%`, `%battlepass_top_tier_name_1%`, …) still
work for everything else: tier, points, timers, leaderboards.

## Example: CLAIM ALL button with a counter

```yaml
- type: IMAGE
  id: claim
  sprite: button_green.png
  actions:
    - { type: RUN_COMMAND, target: 'gub bp claimall' }
- type: TEXT
  id: claim_text
  text: "{= if(%gub_bp_claimable% > 0, 'CLAIM ALL (' + %gub_bp_claimable% + ')', 'CLAIM ALL') }"
```

## Example: a quest row

```yaml
- type: TEXT
  text: '%gub_bp_quest_week-1_1_name%'
  visible: "{= %gub_bp_quests_week-1% >= 1 }"
- type: TEXT
  text: '%gub_bp_quest_week-1_1_progress%/%gub_bp_quest_week-1_1_required%'
- type: IMAGE
  sprite: bar.png
  fillAnchor: LEFT
  fill: "{= clamp(%gub_bp_quest_week-1_1_percent% / 100, 0, 1) }"
```
