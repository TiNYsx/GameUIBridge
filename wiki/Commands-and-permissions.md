# Commands and permissions

| Command | Who | What |
|---|---|---|
| `/gub` or `/gub status` | everyone | version and active modules |
| `/gub reload` | `gameuibridge.admin` | reload `config.yml` and the modules |
| `/gub <module> <action> …` | `gameuibridge.use` | the module actions — see each module page |

`/gameuibridge` is the full name, `/gub` the alias.

| Permission | Default | |
|---|---|---|
| `gameuibridge.use` | everyone | use `/gub` actions (screens run them as the player) |
| `gameuibridge.admin` | op | `/gub reload` |

## What every action checks

The bridge never gives a player more than the plugin's own menu would. Every `/gub` action runs as the player and goes
through the same gates as that plugin's menu, plus a few of its own:

| Module | Checks before doing anything |
|---|---|
| all | `gameuibridge.use`; one action per player per `action-cooldown-ms` (default 250 ms) so a double click or macro can't run it twice |
| BattlePass | `battlepass.use`; `battlepass.block` when BattlePass's `enable-ban-permission` is on; claim: the tier must be pending **and** not claimed (a tier can't pay twice); claim all: stops before the inventory overflows; unlock: off by default, not after the season ended, one purchase at a time, refunded automatically if BattlePass doesn't apply the pass |
| Jobs | placeholders only; quests are only read for jobs the player has joined |
| O'DailyQuests | `odailyquests.progress`; then O'DailyQuests' own hand-in code (items, requirements, worlds) |
| EconomyShopGUI | ESGUI's section permission (`EconomyShopGUI.shop.<section>`), item requirements, stock, min/max amounts, inventory space, its disabled worlds for `/shop` (and `/sellall` for selling); amount 1–2304 |
| MCPets | `mcpets.use`; the pet's own `Permission`; then MCPets' own checks (max pets, worlds, flags) |
| CosmeticsCore | `cosmeticscore.user.command.dye`; the cosmetic must be worn and dyeable |
| HMCCosmetics | `hmccosmetics.cmd.dye`; HMCC's own "can equip" check; the cosmetic must be dyeable |

Admin actions (`/gub reload`, the module list in `/gub status`) need `gameuibridge.admin`. There are no other admin
actions: nothing in the bridge can give items, money, tiers or cosmetics by itself.
