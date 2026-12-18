<p align="center"><img src="https://raw.githubusercontent.com/TiNYsx/GameUIBridge/main/docs/spigot/v2/banner.png" alt="GameUI Bridge"></p>

**GameUI Bridge** lets [GameUI](https://builtbybit.com/resources/gameui-zero-delay-cursor-guis-and-hud.120765/) screens use other plugins' functions: claim a battle pass tier, hand in a quest, buy from a shop, summon a pet, dye a cosmetic. Players stay in the screen the whole time, with no chest menus and no chat commands.

> [!IMPORTANT]
> GameUI Bridge is **not an official GameUI plugin**. It's a free add-on made by tinysx. Please get GameUI from its [official page](https://builtbybit.com/resources/gameui-zero-delay-cursor-guis-and-hud.120765/), and report GameUI Bridge issues [here](https://github.com/TiNYsx/GameUIBridge/issues), not to the GameUI team.

**Download:** [SpigotMC](https://www.spigotmc.org/resources/gameuibridge-let-gameui-use-cosmetics-battlepass-etc-function.141536/)

## How it works

- **Placeholders** `%gub_<module>_…%` give a screen the information it needs: tier states, quest progress, prices, ownership.
- **Commands** `/gub <module> …` do the actions **as the player**, through each plugin's own API, with that plugin's own checks, prices and messages. Screens don't need `consoleCommands`.

Each supported plugin has its own module, which loads only when that plugin is installed. PlaceholderAPI is the only plugin you must have.

## Get started

1. [Installation](Installation): requirements, install, and how to check it works.
2. [Using it in a screen](Using-it-in-a-screen): placeholders and commands inside a GameUI screen, with examples.
3. [Configuration](Configuration): `config.yml` explained.
4. [Commands and permissions](Commands-and-permissions): `/gub`, permissions, and what each action checks.

## Modules

| Page | What it adds |
|---|---|
| [BattlePass](BattlePass) | Claim, claim all, unlock premium, tier states, quest progress |
| [Jobs Reborn](Jobs) | Job quests with progress and time left, job points |
| [O'DailyQuests](ODailyQuests) | Hand in delivery quests, quest states |
| [EconomyShopGUI](EconomyShopGUI) | Buy / sell with ESGUI's own rules, prices, stock |
| [MCPets](MCPets) | Summon / send back as the player, ownership |
| [DailyRewards](DailyRewards) | Ready / premium states that work in any language |
| [CosmeticsCore](CosmeticsCore) | Dye from a palette, owned / worn / colour, syncs its resource pack into GameUI |
| [HMCCosmetics](HMCCosmetics) | Dye in one step, owned / worn |
| [Player preview](Player-preview) | The player's own model with their worn cosmetics, inside a screen |
| [Permissions](Permissions) | `%gub_perm_<alias>%` for permission checks |

Need help? Read the [FAQ](FAQ) first.

## Tested on

| Plugin | Version |
|---|---|
| Paper | 26.3 (Java 21) |
| GameUI | 0.0.35.1 |
| PlaceholderAPI | 2.12.3 |
| BattlePass (AdvancedPlugins) | 5.0.12 |
| Jobs Reborn | 5.2.6.7 |
| O'DailyQuests | 3.0.14 |
| EconomyShopGUI | 7.3.4 |
| MCPets | 4.2.1 |
| DailyRewards | 2.14.0 |
| CosmeticsCore | 1.3.16 |
| HMCCosmetics | 2.9.2 |

BankPlus, BetterRTP, MythicCosmetics and PlayerPoints work in GameUI with their own commands and placeholders, so they don't need a module.
