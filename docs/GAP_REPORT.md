# Gap report — what GameUI can't do today

Checked on the test server (Paper 26.3, GameUI 0.0.35.1) against the Simple Game UI screens, December 2026.
For every gap: **what happens now**, and **how the bridge fixes it** so the player stays inside GameUI.

Legend: 🔴 player is sent to a vanilla menu / chat · 🟠 works, but through a workaround · 🟡 information missing

---

## BattlePass 5.0.12 (AdvancedPlugins)

| # | Gap | Now | Bridge fix |
|---|---|---|---|
| BP-1 | 🔴 **Click to claim a tier** | No command exists. CLAIM opens BattlePass's rewards chest menu. | `/gub bp claim <free\|premium> <tier>` — calls the BattlePass API: checks the tier is in `getPendingTiers(pass)`, gives it with `api.reward(user, pass, tier, false)`, marks it claimed (`addClaimedTier`). Same checks as the plugin's own menu. |
| BP-2 | 🔴 **Claim all** | Same as above. | `/gub bp claimall` — claims every pending tier of the player's pass(es) in one go; returns how many in the action bar. |
| BP-3 | 🟡 **Per-tier state** (locked / claimable / claimed) | Only `has_unclaimed_rewards` yes/no. Screens can't draw a "claimed" slot. | `%gub_bp_tier_<n>_<free\|premium>%` → `locked`, `claimable`, `claimed`, `none` (no reward on that tier). |
| BP-4 | 🔴 **Click to unlock** (premium pass) | Only `/bpa set pass` (admin, off by default). | `/gub bp unlock premium` — price + currency from the bridge config (Vault money, PlayerPoints, or BattlePass currency); takes the price, then `api.setPassId(user, "premium")`. `%gub_bp_unlock_price%`, `%gub_bp_can_unlock%`. |
| BP-5 | 🔴 Optional: **buy a tier** | Not possible. | `/gub bp buytier` — price from config, then `api.givePoints(user, pointsToNextTier)`. Off by default. |
| BP-6 | 🟡 **Per-quest progress** | Only completed counts; the week row opens BattlePass's menu. | `%gub_bp_quest_<week>_<n>_name/progress/required/done%` from `QuestController.getQuestProgress`. The quests page shows every quest with a bar, no menu needed. |
| BP-7 | 🟡 Daily quests list | `bp open daily-quests` (menu). | `%gub_bp_daily_<n>_name/progress/required/done%`. |
| BP-8 | 🔴 Leaderboard / stats | Leaderboard menu, stats in chat. | `%gub_bp_top_<n>_name/tier%`, `%gub_bp_rank%`; stats as placeholders. |
| BP-9 | 🟡 Reward names per tier | Read from config at build time (screen rebuild after edits). | `%gub_bp_reward_<tier>_<pass>_<line>%` live from `rewards.yml`. |

## Jobs Reborn 5.2.6.7

| # | Gap | Now | Bridge fix |
|---|---|---|---|
| JOB-1 | 🔴 **Quest list** | "OPEN QUEST LIST" closes GameUI and runs `/jobs quests` (chest menu). | `%gub_jobs_quest_<job>_<n>_name/progress/goal/reward/done%` from the Jobs API (`JobsPlayer.getQuestProgressions`); the quests page lists them with bars. |
| JOB-2 | 🟡 Possible quests ≠ player's quests | Removed from the screen (Jobs picks them at random). | Solved by JOB-1 (the player's real quests). |
| JOB-3 | 🟠 Join / leave | `jobs join/leave` commands — works. | `%gub_jobs_can_join_<job>%` (max jobs, permission) so the button can grey out. |
| JOB-4 | 🟡 Job icons / how to earn | Read from `jobs/*.yml` at build time. | `%gub_jobs_income_<job>_<n>_…%` live. Optional. |

## O'DailyQuests 3.0.14

| # | Gap | Now | Bridge fix |
|---|---|---|---|
| ODQ-1 | 🔴 **Hand in a delivery (GET) quest** | Clicking runs `/dq` → ODailyQuests' chest menu. | `/gub odq deliver <n>` — removes the items from the inventory and completes the quest through the ODailyQuests API. |
| ODQ-2 | 🟡 Quest icon / rewards | Matched by quest name at build time. | `%gub_odq_<n>_icon/reward_<line>%` live. |

## EconomyShopGUI 7.3.4

| # | Gap | Now | Bridge fix |
|---|---|---|---|
| SHOP-1 | 🔴 **Buy items with extra data** (potions, enchanted books, spawners, custom items) | "BUY IN SHOP" opens ESGUI's own menu. | `/gub shop buy <section> <index> <amount>` through the ESGUI API — the real item with its data. |
| SHOP-2 | 🟠 **Buy uses a workaround** | `cmi money take` + `minecraft:give` as **console**: skips ESGUI discounts, stock, limits, sell-back rules; needs CMI and `consoleCommands`. | Same command as SHOP-1 for every item: ESGUI's own price, stock, limits and messages, as the player. |
| SHOP-3 | 🟡 Price / stock / limits | Prices read at build time; no stock or limits. | `%gub_shop_<section>_<index>_buy/sell/stock/limit%`. |
| SHOP-4 | 🟠 Sell | `/sellall <item> <amount>` — works. | `/gub shop sell …` for symmetry; `%gub_shop_sell_value_hand%`. |

## Cosmetics

| # | Plugin | Gap | Now | Bridge fix |
|---|---|---|---|---|
| COS-1 | CosmeticsCore 1.3.16 | 🔴 **Dye a cosmetic** | No dye command: DYE opens CosmeticsCore's menu. | `/gub cmc dye <id> <#hex>` through the CosmeticsCore API. |
| COS-2 | all three | 🟠 **Owned / locked** | Permission check through a hover workaround (permissions contain dots, which GameUI can't pass to PlaceholderAPI). | `%gub_<cmc\|hmcc\|mcc>_owned_<id>%` → `yes/no`, read from each plugin's own ownership check. |
| COS-3 | HMCCosmetics 2.9.2 | 🟠 Dye | Unapply + apply with colour (HMCC skips apply when already worn). | `/gub hmcc dye <id> <#hex>` in one step. |
| COS-4 | MythicCosmetics 5.14.0 | 🔴 Balloons | Not supported by MythicCosmetics itself. | Out of scope (plugin limit). |
| COS-5 | HMCCosmetics | 🟠 Off-hand cosmetic shows in first person while a screen is open | Known, left as is. | Optional: hide while a GameUI screen is open. |

## MCPets 4.2.1

| # | Gap | Now | Bridge fix |
|---|---|---|---|
| PET-1 | 🟠 **Summon** | `mcpets spawn <id> <player> true` as **console** (MCPets has no player command for it). | `/gub pets summon <id>` as the player, with MCPets' own permission check. |
| PET-2 | 🟠 Owned check | `%player_has_permission_…%`. | `%gub_pets_owned_<id>%`. |
| PET-3 | 🟡 Pet inventory / skins | Not on the screen. | `/gub pets inventory` (optional), skin list placeholders. |

## DailyRewards 2.14.0

| # | Gap | Now | Bridge fix |
|---|---|---|---|
| DR-1 | 🟠 Ready / waiting state | Needs the lang file set to `available: READY` (breaks if the server translates it). | `%gub_dr_<daily\|weekly\|monthly>_ready%` → `yes/no`, language-proof. |
| DR-2 | 🔴 **PREMIUM** button | Only shows a tooltip. | `%gub_dr_premium%` + `/gub dr claim <type>` that also gives premium rewards when the player has the permission. |

## BankPlus 6.4 · BetterRTP 3.6.13

| # | Gap | Now | Bridge fix |
|---|---|---|---|
| BANK-1 | 🟡 Upgrade requirements (items) | Read from `banks/bank.yml` at build time. | `%gub_bank_upgrade_item_<n>_…%`, `%gub_bank_can_upgrade%`. |
| RTP-1 | 🟡 Cooldown / world on cooldown | Not shown. | `%gub_rtp_cooldown%`, `%gub_rtp_world_<n>_allowed%`. |
| RTP-2 | 🟠 World cards use GameUI variables | Server owner edits `variables.yml`. | `%gub_rtp_world_<n>%` from BetterRTP's own world list. |

## GameUI-wide

| # | Gap | Now | Bridge fix |
|---|---|---|---|
| UI-1 | 🟠 `actions.consoleCommands: true` required | Shop buy, pet summon, HMCC apply run as console. | Every action becomes a `/gub` player command → console commands can be turned off. |
| UI-2 | 🟡 Permissions with dots | Hover / SET_VALUE workaround. | `%gub_perm_<alias>%` with aliases in config (`vip: group.vip`). |
| UI-3 | 🔴 **Profile card** (new art) | No plugin behind it. | Profile module: playtime, join date, kills, money, points, jobs, pass tier; social buttons from config (`/gub profile link <x|youtube|facebook|tiktok>` sends a clickable link in chat). |
| UI-4 | 🟠 Screens rebuilt after config edits | Lists (shop items, quests, rewards, pets) are baked when screens are built. | Live list placeholders (`…_count`, `…_<n>_…`) so screens only need rebuilding when the layout changes. |

---

## Priority

1. **BattlePass** BP-1 … BP-4 (click to claim / unlock — the main request)
2. **EconomyShopGUI** SHOP-1 / SHOP-2 (removes the console workaround and CMI dependency)
3. **Jobs** JOB-1, **O'DailyQuests** ODQ-1, **CosmeticsCore** COS-1
4. Ownership / permission placeholders (COS-2, PET-2, UI-2) → turn off `consoleCommands`
5. Everything else
