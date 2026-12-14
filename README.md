<div align="center">

# GameUI Bridge

**Make every plugin fully playable inside GameUI screens — no vanilla chest menus, no chat-only steps.**

![Paper](https://img.shields.io/badge/Paper-26.3-blue?style=flat-square)
![Java](https://img.shields.io/badge/Java-21-orange?style=flat-square)
![GameUI](https://img.shields.io/badge/GameUI-0.0.35.1-8A2BE2?style=flat-square)
![PlaceholderAPI](https://img.shields.io/badge/PlaceholderAPI-required-brightgreen?style=flat-square)
![Status](https://img.shields.io/badge/status-in%20development-yellow?style=flat-square)

*By tinysx — works with any GameUI screens*

</div>

---

## ✨ What it does

GameUI draws beautiful screens, but it can only show what other plugins expose through PlaceholderAPI and only click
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
| BattlePass (AdvancedPlugins) | 5.0.12 | `battlepass` | ✅ claim, claim all, unlock premium, tier states |
| Jobs Reborn | 5.2.6.7 | `jobs` | ✅ quest list with progress |
| O'DailyQuests | 3.0.14 | `odailyquests` | ✅ hand in GET quests, quest states |
| EconomyShopGUI | 7.3.4 | `economyshopgui` | ✅ buy / sell with ESGUI's rules |
| CosmeticsCore | 1.3.16 | `cosmeticscore` | ✅ owned, worn, dye |
| HMCCosmetics + HibiscusCommons | 2.9.2 / 0.9.3 | `hmccosmetics` | ✅ owned, worn, dye in one step |
| MythicCosmetics + MythicMobs | 5.14.0 / 5.14.0 | `mythiccosmetics` | 🟡 planned — ownership |
| MCPets | 4.2.1 | `mcpets` | ✅ summon as the player |
| DailyRewards | 2.14.0 | `dailyrewards` | ✅ ready / premium (language-proof) |
| BankPlus | 6.4 | `bankplus` | 🟡 planned — upgrade requirements |
| BetterRTP | 3.6.13 | `betterrtp` | 🟡 planned — cooldown & world states |
| PlayerPoints | 3.3.5 | — | ✅ works through PlaceholderAPI already |

**Test server:** Paper 26.3 (build 262) · GameUI 0.0.35.1 · PlaceholderAPI 2.12.3 · Nexo 1.30 · Vault · CMI 9.8.11.3

Legend: ✅ works · 🟡 planned · 🔵 in progress

---

## 📦 Installation

1. Download `GameUIBridge-x.y.z.jar` from [Releases](../../releases).
2. Drop it into `plugins/` together with **PlaceholderAPI** (required) and the plugins you use.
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

The other planned placeholders and commands are in **[docs/GAP_REPORT.md](docs/GAP_REPORT.md)**.

---

## 🗺️ Roadmap

- [x] Core: module loader, PlaceholderAPI expansion, `/gub` command, config, permissions
- [x] **BattlePass** — tier states, click to claim, claim all, click to unlock premium
- [x] **BattlePass** — quest progress (weekly + daily)
- [ ] **BattlePass** — leaderboard
- [x] **EconomyShopGUI** — buy / sell any item with ESGUI's own prices, stock and limits
- [x] **Jobs** — quest list with progress, inside GameUI
- [x] **O'DailyQuests** — deliver items for GET quests
- [x] **Cosmetics** (CosmeticsCore / HMCC) — ownership placeholders, dye command
- [x] **MCPets** — summon / dismiss as the player
- [x] **DailyRewards** — ready / premium placeholders
- [ ] **BankPlus, BetterRTP** — state placeholders

See **[docs/GAP_REPORT.md](docs/GAP_REPORT.md)** for every function GameUI can't do today and how the bridge fixes it.

---

## 🛠️ Building

```bash
./gradlew build    # Windows: gradlew.bat build   -> build/libs/GameUIBridge-<version>.jar (JDK 21+)
```

Plugin jars the modules compile against go in `libs/` (not committed — they are paid plugins). See `libs/README.md`.

---

<div align="center">

**tinysx** · also made WelcomeAds

</div>
