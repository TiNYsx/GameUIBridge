# DailyRewards

Module id `dr` · config `modules.dailyrewards` · needs DailyRewards

DailyRewards' own placeholders show translated text (`READY`, `Ready!`, `Bereit`…), so screens comparing them break
when the language file changes. These are always `yes` / `no`.

Claiming stays DailyRewards' own `/reward claim <daily|weekly|monthly>`: it works from a screen and already gives the
premium part to players with the premium permission.

## Placeholders

| Placeholder | Value |
|---|---|
| `%gub_dr_<type>_ready%` | `yes` / `no` — `<type>` = `daily`, `weekly`, `monthly` |
| `%gub_dr_<type>_premium%` | `yes` / `no` — the player also gets that reward's premium rewards |
| `%gub_dr_ready%` | how many rewards are ready |
