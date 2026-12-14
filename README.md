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
| Jobs Reborn | 5.2.6.7 | `jobs` | 🟡 planned — quest list & progress |
| O'DailyQuests | 3.0.14 | `odailyquests` | 🟡 planned — hand in delivery quests |
| EconomyShopGUI | 7.3.4 | `economyshopgui` | 🟡 planned — native buy / sell, every item type |
| CosmeticsCore | 1.3.16 | `cosmeticscore` | 🟡 planned — dye, real ownership |
| HMCCosmetics + HibiscusCommons | 2.9.2 / 0.9.3 | `hmccosmetics` | 🟡 planned — ownership, dye without re-equip |
| MythicCosmetics + MythicMobs | 5.14.0 / 5.14.0 | `mythiccosmetics` | 🟡 planned — ownership |
| MCPets | 4.2.1 | `mcpets` | 🟡 planned — summon as player, ownership |
| DailyRewards | 2.14.0 | `dailyrewards` | 🟡 planned — language-proof states |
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

The other planned placeholders and commands are in **[docs/GAP_REPORT.md](docs/GAP_REPORT.md)**.

---

## 🗺️ Roadmap

- [x] Core: module loader, PlaceholderAPI expansion, `/gub` command, config, permissions
- [x] **BattlePass** — tier states, click to claim, claim all, click to unlock premium
- [ ] **BattlePass** — quest progress, leaderboard
- [ ] **EconomyShopGUI** — buy / sell any item with ESGUI's own prices, stock and limits
- [ ] **Jobs** — quest list with progress, inside GameUI
- [ ] **O'DailyQuests** — deliver items for GET quests
- [ ] **Cosmetics** (CosmeticsCore / HMCC / MythicCosmetics) — ownership placeholders, dye command
- [ ] **MCPets** — summon / dismiss as the player
- [ ] **DailyRewards, BankPlus, BetterRTP** — state placeholders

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
