# Using it in a screen

Everything the bridge adds is used like any other PlaceholderAPI placeholder or player command in a GameUI screen.

## Placeholders

`%gub_<module>_<what>%` — use them in `text:`, `visible:`, `fill:` or any GameUI expression.

```yaml
- type: TEXT
  id: ready
  text: 'READY TO CLAIM: %gub_bp_claimable%'
```

Compare text values **without** quotes around the placeholder (GameUI only fills in placeholders that are outside quotes):

```yaml
visible: "{= %gub_bp_state_free_5% == 'claimable' }"     # right
visible: "{= '%gub_bp_state_free_5%' == 'claimable' }"   # wrong: the placeholder stays as text
```

For a placeholder about another player (e.g. a profile screen opened with a target), GameUI's `@target` works too:
`%gub_jobs_quests_miner@target%`.

## Commands

`/gub <module> <action> …` — run them with GameUI's `RUN_COMMAND` action **as the player** (no `asConsole`):

```yaml
actions:
  - { type: RUN_COMMAND, target: 'gub bp claim free 5' }
```

The bridge does the plugin's own checks (permission, money, inventory space, limits) and sends the plugin's or the
bridge's [messages](Configuration#messages).

## A full example: one battle pass tier slot

```yaml
- type: IMAGE
  id: tier5_free
  sprite: slot.png
  position: { x: 700, y: 500 }
  size: { width: 96, height: 96 }
  actions:
    - { type: RUN_COMMAND, target: 'gub bp claim free 5', if: "{= %gub_bp_state_free_5% == 'claimable' }" }
- type: IMAGE                 # green frame while it can be claimed
  id: tier5_free_ready
  sprite: frame_green.png
  position: { x: 700, y: 500 }
  size: { width: 96, height: 96 }
  visible: "{= %gub_bp_state_free_5% == 'claimable' }"
- type: IMAGE                 # dark cover while it is locked
  id: tier5_free_locked
  sprite: rect.png
  color: '#000000'
  alpha: 0.5
  position: { x: 700, y: 500 }
  size: { width: 96, height: 96 }
  visible: "{= %gub_bp_state_free_5% == 'locked' || %gub_bp_state_free_5% == 'nopass' }"
```

## Lists ("the n-th quest")

Lists are numbered from 1: `%gub_jobs_quest_miner_1_name%`, `%gub_jobs_quest_miner_2_name%`… Read the count first
(`%gub_jobs_quests_miner%`) and hide rows past it:

```yaml
visible: "{= %gub_jobs_quests_miner% >= 3 }"
```

Progress bars: use the `percent` value (0–100):

```yaml
fill: "{= clamp(%gub_jobs_quest_miner_1_percent% / 100, 0, 1) }"
fillAnchor: LEFT
```
