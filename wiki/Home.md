# GameUI Bridge — Wiki

**GameUI Bridge** is a library plugin for [GameUI](https://www.spigotmc.org/) screen makers. GameUI can only show what other
plugins give to PlaceholderAPI, and only click what they allow with commands. Many plugins keep their important parts
inside their own chest menus: claiming a battle pass tier, handing in a quest item, buying a shop item with its real data,
dyeing a cosmetic…

The bridge opens those parts up:

- **Placeholders** `%gub_<module>_…%` — the information a screen needs (tier states, quest progress, prices, ownership…).
- **Commands** `/gub <module> …` — the actions, run **as the player** through each plugin's own API, with that plugin's
  own checks, prices, limits and messages. No console commands needed.

One module per plugin. A module only loads when its plugin is installed; the only hard requirement is PlaceholderAPI.

## Pages

| Page | What's in it |
|---|---|
| [Installation](Installation) | Requirements, install, check that it works |
| [Using it in a screen](Using-it-in-a-screen) | How placeholders and commands fit in a GameUI screen, with examples |
| [Configuration](Configuration) | `config.yml` explained |
| [Commands and permissions](Commands-and-permissions) | `/gub`, admin commands, permission nodes |
| **Modules** | |
| [BattlePass](BattlePass) | Click to claim, claim all, unlock premium, tier states, quest progress |
| [Jobs Reborn](Jobs) | The player's job quests with objectives, progress and time left |
| [O'DailyQuests](ODailyQuests) | Hand in delivery (GET) quests, quest states |
| [EconomyShopGUI](EconomyShopGUI) | Buy / sell through ESGUI's own rules, prices, stock |
| [MCPets](MCPets) | Summon / send back as the player, ownership |
| [DailyRewards](DailyRewards) | Ready / premium states that don't depend on the language file |
| [CosmeticsCore](CosmeticsCore) | Dye from a palette, owned / worn / colour |
| [HMCCosmetics](HMCCosmetics) | Dye in one step, owned / worn |
| [Permissions](Permissions) | `%gub_perm_<alias>%` for permission checks |
| [FAQ and troubleshooting](FAQ) | Common questions |

## Supported versions

| Plugin | Tested version |
|---|---|
| Paper | 26.3 (works on 1.21.11+, Java 21) |
| GameUI | 0.0.35.1 |
| PlaceholderAPI | 2.11.6+ |
| BattlePass (AdvancedPlugins) | 5.0.12 |
| Jobs Reborn | 5.2.6.7 |
| O'DailyQuests | 3.0.14 |
| EconomyShopGUI | 7.3.4 |
| MCPets | 4.2.1 |
| DailyRewards | 2.14.0 |
| CosmeticsCore | 1.3.16 |
| HMCCosmetics | 2.9.2 |

Plugins not listed (BankPlus, BetterRTP, MythicCosmetics, PlayerPoints…) already work in GameUI with their own
commands and placeholders, so they need no module.
