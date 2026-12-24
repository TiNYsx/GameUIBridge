<div align="center">

# GameUI Bridge

**Make every plugin fully playable inside GameUI screens — no vanilla chest menus, no chat-only steps.**

![Paper](https://img.shields.io/badge/Paper-26.3-blue?style=flat-square)
![Java](https://img.shields.io/badge/Java-21-orange?style=flat-square)
![GameUI](https://img.shields.io/badge/GameUI-0.0.35.1-8A2BE2?style=flat-square)
![PlaceholderAPI](https://img.shields.io/badge/PlaceholderAPI-required-brightgreen?style=flat-square)
![Version](https://img.shields.io/badge/version-1.0.3-brightgreen?style=flat-square)

</div>

> [!IMPORTANT]
> **GameUI Bridge is not an official GameUI plugin.** It is an independent add-on made by tinysx, built so that GameUI screens can use other plugins' functions.
> All credit for the screens, cursor and rendering goes to the [GameUI](https://builtbybit.com/resources/gameui-zero-delay-cursor-guis-and-hud.120765/) team, whose amazing work makes all of this possible. Please support them by getting GameUI from its official page.
> GameUI Bridge is not made or supported by the GameUI team, so please report any GameUI Bridge issues here instead of to them.

---

## ✨ What it does

[GameUI](https://builtbybit.com/resources/gameui-zero-delay-cursor-guis-and-hud.120765/) draws beautiful screens, but it can only show what other plugins expose through PlaceholderAPI and only click
what they allow through commands. Many plugins keep their best parts locked inside their own chest menus:
claiming a battle pass tier, handing in a quest, dyeing a cosmetic, buying an enchanted item…

**GameUI Bridge** sits between GameUI and those plugins:

| | |
|---|---|
| 📊 **Information** | New placeholders for everything a screen needs: per-tier and per-quest states, real ownership checks, prices, stock… |
| 🖱️ **Actions** | Safe player commands (`/gub …`) that do the real thing through each plugin's own API — claim, unlock, deliver, dye, buy. |
| 🔒 **No console tricks** | Screens no longer need `actions.consoleCommands: true`: every action runs as the player, with the plugin's own checks. |
| 🧩 **Modular** | One module per plugin. A module only loads when its plugin is installed; nothing is required except PlaceholderAPI. |

> The goal: a player opens a GameUI screen and **never** gets sent to a vanilla menu or a chat command again.

---

## 🔌 Supported plugins

| Plugin | Tested version | Module | Status |
|---|---|---|---|
| [BattlePass](https://www.spigotmc.org/resources/63076/) (AdvancedPlugins) | 5.0.12 | `battlepass` | ✅ claim, claim all, unlock premium, tier states |
| [Jobs Reborn](https://www.spigotmc.org/resources/4216/) | 5.2.6.7 | `jobs` | ✅ quest list with progress |
| [O'DailyQuests](https://www.spigotmc.org/resources/odailyquests-daily-quests-plugin-1-16-1-21.100990/) | 3.0.14 | `odailyquests` | ✅ hand in GET quests, quest states |
| [EconomyShopGUI](https://www.spigotmc.org/resources/69927/) | 7.3.4 | `economyshopgui` | ✅ buy / sell with ESGUI's rules |
| [CosmeticsCore](https://www.spigotmc.org/resources/105324/) | 1.3.16 | `cosmeticscore` | ✅ owned, worn, dye |
| [HMCCosmetics](https://www.spigotmc.org/resources/hmccosmetics.100107/) + HibiscusCommons | 2.9.2 / 0.9.3 | `hmccosmetics` | ✅ owned, worn, dye in one step |
| [MCPets](https://www.spigotmc.org/resources/97628/) | 4.2.1 | `mcpets` | ✅ summon as the player |
| [DailyRewards](https://www.spigotmc.org/resources/81780/) | 2.14.0 | `dailyrewards` | ✅ ready / premium (language-proof) |
| [PlayerPoints](https://www.spigotmc.org/resources/playerpoints.80745/) | 3.3.5 | — | ✅ works through PlaceholderAPI already |
| [MythicCosmetics](https://mythiccraft.io/index.php?resources/mythiccosmetics.818/), [BankPlus](https://www.spigotmc.org/resources/93130/), [BetterRTP](https://www.spigotmc.org/resources/betterrtp-random-wild-teleport.36081/) | 5.14.0, 6.4, 3.6.13 | — | ✅ no module needed: their own commands and placeholders already cover everything a screen needs |

**Test server:** [Paper](https://papermc.io/downloads/paper) 26.3 (build 262) · [GameUI](https://builtbybit.com/resources/gameui-zero-delay-cursor-guis-and-hud.120765/) 0.0.35.1 · [PlaceholderAPI](https://www.spigotmc.org/resources/placeholderapi.6245/) 2.12.3 · [Nexo](https://polymart.org/r/6901) 1.30 · [Vault](https://www.spigotmc.org/resources/vault.34315/) · [CMI](https://www.spigotmc.org/resources/3742/) 9.8.11.3



---

## 📦 Installation

1. Download `GameUIBridge-x.y.z.jar` from [Releases](../../releases).
2. Drop it into `plugins/` together with **[PlaceholderAPI](https://www.spigotmc.org/resources/placeholderapi.6245/)** (required) and the plugins you use.
3. Start the server once. `plugins/GameUIBridge/config.yml` is created with every module **on** — turn off the ones you don't want.
4. Use the bridge placeholders and commands in your own GameUI screens (any screen pack can use them).
5. `/gub reload` after editing the config. `/gub status` shows which modules are active.

> **Requirements:** Paper 1.21.4+ or 26.x, Java 21, PlaceholderAPI. Each module only needs its own plugin.

---

## 🧭 How screens use it

Placeholders start with `%gub_<module>_…%`, commands with `/gub <module> …`.

```yaml
# a battle pass tier slot in a GameUI screen
- type: IMAGE
  id: tier5
  sprite: tier_claimable.png
  visible: "{= %gub_bp_state_free_5% == 'claimable' }"
  actions:
    - { type: RUN_COMMAND, target: 'gub bp claim free 5' }
```

### BattlePass

| Command (run by the player) | What it does |
|---|---|
| `/gub bp claim <free\|premium> <tier>` | Claims one reached tier, same as the BattlePass rewards menu |
| `/gub bp claimall [free\|premium]` | Claims every reached tier |
| `/gub bp unlock` | Buys the premium pass (price and currency in `config.yml`, off by default) |

| Placeholder | Value |
|---|---|
| `%gub_bp_state_<free\|premium>_<tier>%` | `claimable`, `claimed`, `locked`, `nopass` (premium tier, no premium pass) or `none` (no such tier) |
| `%gub_bp_claimable%`, `%gub_bp_claimable_<pass>%` | Number of tiers ready to claim |
| `%gub_bp_premium%` | `yes` / `no` |
| `%gub_bp_maxtier%`, `%gub_bp_maxtier_<pass>%` | Highest tier |
| `%gub_bp_rewards_<pass>_<tier>%` | Reward names of a tier |
| `%gub_bp_unlock_enabled%`, `%gub_bp_unlock_price%`, `%gub_bp_unlock_currency%`, `%gub_bp_unlock_afford%` | Premium unlock info |
| `%gub_bp_quests_<week-N\|daily>%` | Number of quests in a week, or today's daily quests |
| `%gub_bp_quest_<week-N\|daily>_<n>_<name\|progress\|required\|percent\|done>%` | The n-th quest (ordered by quest id) |

### Other plugins

| Module | Commands (run by the player) | Placeholders |
|---|---|---|
| Jobs Reborn | — | `%gub_jobs_quests_<job>%`, `%gub_jobs_quest_<job>_<n>_<name\|desc\|progress\|goal\|percent\|done\|reward\|expires>%`, `..._desc_<line>%`, `..._obj_<k>_<text\|progress\|goal>%` |
| O'DailyQuests | `/gub odq deliver <n>` — hand in a GET quest | `%gub_odq_quests%`, `%gub_odq_<n>_<name\|desc\|progress\|required\|percent\|done\|type\|deliver>%` |
| EconomyShopGUI | `/gub shop buy <Section.id> <amount>`, `/gub shop sell <Section.id> <amount>` | `%gub_shop_<buy\|sell\|stock\|name>_<Section.id>%` |
| MCPets | `/gub pets summon <id>` (again = send back), `/gub pets dismiss` | `%gub_pets_owned_<id>%`, `%gub_pets_active_<id>%`, `%gub_pets_active%` |
| DailyRewards | — (`/reward claim <type>` already works) | `%gub_dr_<daily\|weekly\|monthly>_<ready\|premium>%`, `%gub_dr_ready%` |
| CosmeticsCore | `/gub cmc dye <id> <#RRGGBB>` | `%gub_cmc_<owned\|worn\|color>_<id>%` |
| HMCCosmetics | `/gub hmcc dye <id> <#RRGGBB>` | `%gub_hmcc_<owned\|worn>_<id>%` |

### Player preview & profile picture

| Element id | What GameUI Bridge draws there |
|---|---|
| `gub_preview` | The player's own model wearing their cosmetics (CosmeticsCore, HMCCosmetics or MythicCosmetics). `/gub preview refresh` after wearing one, `/gub preview turn` to turn around. |
| `gub_profile` | A profile picture: the player from the waist up, facing the camera, cut at the screen's scroll window. |

Both can be turned by dragging (hold the left mouse button on the model and move; cosmetics turn with it, every opening
starts at the default view). GameUI only follows a held mouse button on screens that have a turnable `PLAYER` element,
so add one to the screen. A PLAYER is drawn over the art at any layer, so put a tiny one far above the screen:
```yaml
  - type: PLAYER
    id: gub_drag_helper
    player: '%player_name%'
    position: { x: 960, y: 2600 }
    size: { width: 8, height: 16 }
    layer: 0
    turnable: true
```
Settings: `modules.preview.drag`, `drag-speed` (and `modules.preview.profile.drag`, `drag-speed`).

See [wiki/Player-preview.md](wiki/Player-preview.md).

📖 **Full documentation: [wiki/](wiki/Home.md)** (every command, placeholder and a ready-to-copy screen example per plugin).

---

## 🗺️ Roadmap

- [x] Core: module loader, PlaceholderAPI expansion, `/gub` command, config, permissions
- [x] **BattlePass** — tier states, click to claim, claim all, click to unlock premium
- [x] **BattlePass** — quest progress (weekly + daily)
- [x] **EconomyShopGUI** — buy / sell any item with ESGUI's own prices, stock and limits
- [x] **Jobs** — quest list with progress, inside GameUI
- [x] **O'DailyQuests** — deliver items for GET quests
- [x] **Cosmetics** (CosmeticsCore / HMCC) — ownership placeholders, dye command
- [x] **MCPets** — summon / dismiss as the player
- [x] **DailyRewards** — ready / premium placeholders

See **[docs/GAP_REPORT.md](docs/GAP_REPORT.md)** for every function GameUI can't do today and how the bridge fixes it.

---

## 🛠️ Building

```bash
./gradlew build    # Windows: gradlew.bat build   -> build/libs/GameUIBridge-<version>.jar (JDK 21+)
```

Plugin jars the modules compile against go in `libs/` (not committed — they are paid plugins). See `libs/README.md`.

---