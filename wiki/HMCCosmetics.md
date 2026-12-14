# HMCCosmetics

Module id `hmcc` · config `modules.hmccosmetics` · needs HMCCosmetics

HMCC skips "apply" for a cosmetic that is already on, colour included, so a screen had to take it off and put it back
on as console. `/gub hmcc dye` does it in one step, as the player, with HMCC's own `canEquip` check.

## Commands

| Command | What |
|---|---|
| `/gub hmcc dye <id> <#RRGGBB>` | put on / re-dye a dyeable cosmetic |

## Placeholders

| Placeholder | Value |
|---|---|
| `%gub_hmcc_owned_<id>%` | `yes` / `no` — HMCC's own check |
| `%gub_hmcc_worn_<id>%` | `yes` / `no` |
