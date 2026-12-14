# Gap report — what GameUI can't do today

Checked on the test server (Paper 26.3, GameUI 0.0.35.1) using a full set of GameUI test screens, December 2026.
For every gap: **what happens now**, and **how the bridge fixes it** so the player stays inside GameUI.

Legend: 🔴 player is sent to a vanilla menu / chat · 🟠 works, but through a workaround · 🟡 information missing

---

## BattlePass 5.0.12 (AdvancedPlugins)

| # | Gap | Now | Bridge fix |
|---|---|---|---|
| BP-1 | ✅ **Click to claim a tier** | Done. | `/gub bp claim <free\|premium> <tier>` — same as the BattlePass rewards menu: `api.reward(user, pass, tier, true)`, then the pending tier is removed. |
| BP-2 | ✅ **Claim all** | Done. | `/gub bp claimall [pass]` — every pending tier, stops when the inventory is full. |
| BP-3 | ✅ **Per-tier state** | Done. | `%gub_bp_state_<pass>_<tier>%` → `claimable`, `claimed`, `locked`, `nopass`, `none`. Also `%gub_bp_claimable%`, `%gub_bp_premium%`. |
| BP-4 | ✅ **Click to unlock** (premium pass) | Done (off by default). | `/gub bp unlock` — price + currency (vault, playerpoints, battlepass) from config, then `api.setPassId(user, "premium")`; BattlePass adds the premium rewards of tiers already reached. Optional console `commands`. |
| BP-5 | 🔴 Optional: **buy a tier** | Not possible. | `/gub bp buytier` — price from config, then `api.givePoints(user, pointsToNextTier)`. Off by default. |
| BP-6 | ✅ **Per-quest progress** | Done. | `%gub_bp_quest_week-<N>_<n>_name\|progress\|required\|percent\|done%`, `%gub_bp_quests_week-<N>%`. |
| BP-7 | ✅ Daily quests list | Done. | Same placeholders with `daily` (today's daily quests). |
| BP-8 | 🔴 Leaderboard / stats | Leaderboard menu, stats in chat. | `%gub_bp_top_<n>_name/tier%`, `%gub_bp_rank%`; stats as placeholders. |
| BP-9 | ✅ Reward names per tier | Done. | `%gub_bp_rewards_<pass>_<tier>%` live from `rewards.yml`. |

## Jobs Reborn 5.2.6.7

| # | Gap | Now | Bridge fix |
|---|---|---|---|
| JOB-1 | ✅ **Quest list** | Done. | `%gub_jobs_quest_<job>_<n>_name\|progress\|goal\|percent\|done\|reward%`, `%gub_jobs_quests_<job>%`. |
| JOB-2 | ✅ Possible quests ≠ player's quests | Done (JOB-1 shows the player's own). | — |
| JOB-3 | 🟠 Join / leave | `jobs join/leave` commands — works. | `%gub_jobs_can_join_<job>%` (max jobs, permission) so the button can grey out. |
| JOB-4 | 🟡 Job icons / how to earn | Read from `jobs/*.yml` at build time. | `%gub_jobs_income_<job>_<n>_…%` live. Optional. |

## O'DailyQuests 3.0.14

| # | Gap | Now | Bridge fix |
|---|---|---|---|
| ODQ-1 | ✅ **Hand in a delivery (GET) quest** | Done. | `/gub odq deliver <n>` — same path as clicking it in /dq (ODailyQuests takes the items and rewards). |
| ODQ-2 | 🟡 Quest icon / rewards | Matched by quest name at build time. | `%gub_odq_<n>_icon/reward_<line>%` live. |

## EconomyShopGUI 7.3.4

| # | Gap | Now | Bridge fix |
|---|---|---|---|
| SHOP-1 | ✅ **Buy items with extra data** | Done. | `/gub shop buy <Section.id> <amount>` — ESGUI API, the real item. |
| SHOP-2 | ✅ **Buy uses a workaround** | Done: no CMI / console needed. | Same command: ESGUI's own price, stock, limits, messages. |
| SHOP-3 | ✅ Price / stock | Done. | `%gub_shop_<buy\|sell\|stock\|name>_<Section.id>%`. |
| SHOP-4 | ✅ Sell | Done. | `/gub shop sell <Section.id> <amount>`. |

## Cosmetics

| # | Plugin | Gap | Now | Bridge fix |
|---|---|---|---|---|
| COS-1 | CosmeticsCore 1.3.16 | ✅ **Dye a cosmetic** | Done. | `/gub cmc dye <id> <#hex>` (the pack's CosmeticsCore art has a DYE button, no palette: it still opens the dye menu). |
| COS-2 | CosmeticsCore, HMCC | ✅ **Owned / worn** | Done. | `%gub_cmc_owned_<id>%`, `%gub_hmcc_owned_<id>%` (+ `_worn_`). MythicCosmetics: still the permission workaround. |
| COS-3 | HMCCosmetics 2.9.2 | ✅ Dye | Done. | `/gub hmcc dye <id> <#hex>` in one step, as the player. |
| COS-4 | MythicCosmetics 5.14.0 | 🔴 Balloons | Not supported by MythicCosmetics itself. | Out of scope (plugin limit). |
| COS-5 | HMCCosmetics | 🟠 Off-hand cosmetic shows in first person while a screen is open | Known, left as is. | Optional: hide while a GameUI screen is open. |

## MCPets 4.2.1

| # | Gap | Now | Bridge fix |
|---|---|---|---|
| PET-1 | ✅ **Summon** | Done. | `/gub pets summon <id>` as the player (MCPets' permission check + messages); again = send back. |
| PET-2 | ✅ Owned check | Done. | `%gub_pets_owned_<id>%`, `%gub_pets_active_<id>%`. |
| PET-3 | 🟡 Pet inventory / skins | Not on the screen. | `/gub pets inventory` (optional), skin list placeholders. |

## DailyRewards 2.14.0

| # | Gap | Now | Bridge fix |
|---|---|---|---|
| DR-1 | ✅ Ready / waiting state | Done. | `%gub_dr_<daily\|weekly\|monthly>_ready%` — language-proof. |
| DR-2 | ✅ **PREMIUM** | Done: DailyRewards already gives the premium part on claim. | `%gub_dr_<type>_premium%` shows if the player has it. |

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
| UI-3 | ✅ **Profile card** | Done in GameUI alone (no bridge needed): `/profile [player]`, LuckPerms rank, money, points, jobs level, playtime, pass tier; social buttons = the server's links in GameUI `variables.yml`. | — |
| UI-4 | 🟠 Screens rebuilt after config edits | Lists (shop items, quests, rewards, pets) are baked when screens are built. | Live list placeholders (`…_count`, `…_<n>_…`) so screens only need rebuilding when the layout changes. |

---

## Priority

1. **BattlePass** BP-1 … BP-4 (click to claim / unlock — the main request)
2. **EconomyShopGUI** SHOP-1 / SHOP-2 (removes the console workaround and CMI dependency)
3. **Jobs** JOB-1, **O'DailyQuests** ODQ-1, **CosmeticsCore** COS-1
4. Ownership / permission placeholders (COS-2, PET-2, UI-2) → turn off `consoleCommands`
5. Everything else
