# CosmeticsCore

Module id `cmc` · config `modules.cosmeticscore` · needs CosmeticsCore

CosmeticsCore has no command that colours a worn cosmetic — only its dye menu. `/gub cmc dye` sets the colour directly,
so a screen can have its own palette.

## Commands

| Command | What |
|---|---|
| `/gub cmc dye <id> <#RRGGBB>` | dye a worn, dyeable cosmetic. Needs `cosmeticscore.user.command.dye` (default: everyone). A cosmetic put on by the same click is dyed a moment later. |

## Placeholders

| Placeholder | Value |
|---|---|
| `%gub_cmc_owned_<id>%` | `yes` / `no` — has `cosmeticscore.user.cosmetics.wear.<id>` |
| `%gub_cmc_worn_<id>%` | `yes` / `no` |
| `%gub_cmc_color_<id>%` | `#RRGGBB` of the worn cosmetic |

## Example: one palette swatch

```yaml
actions:
  - { type: RUN_COMMAND, target: 'gub cmc dye %screen.g.id% #E0474C' }
```
