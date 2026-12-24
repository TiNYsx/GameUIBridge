# Changelog

## 1.0.4 — 2026-12-24
- Player preview / profile picture: drag to turn. Hold the left mouse button on the model and move left / right; the
  model turns with its cosmetics, and every opening starts at the default view again. GameUI only follows a held
  mouse button on screens that have a turnable `PLAYER` element, so add a tiny one placed off the screen (README).
  Settings: `modules.preview.drag`, `drag-speed`, `modules.preview.profile.drag`, `drag-speed`.
- New placeholder `%gub_p_name%`: the player's name (works with GameUI's @target), so screens don't need
  PlaceholderAPI's Player expansion for `%player_name%`.
- New command `/gub link <label> <value>`: sends the player "LABEL: value" in chat, clickable when the value is a
  link (https://..., or a bare domain like example.com), plain text otherwise. For screen buttons showing a server's
  links: `tellraw` with `open_url` throws on a value that is not a full URL.

## 1.0.3 — 2026-12-23
- Item light: items on GameUI screens are drawn at their real texture colour. GameUI's item shader darkens flat
  items to about 74%; a small shader extension brightens screen items only (world items are not changed).
  Settings: `modules.item-light` (factor 1.36).
- Pet icons: each MCPets pet's BetterModel model is written as a GameUI item (`GameUI/contents/items/gub_pet_<pet>.bbmodel`)
  at server start, so pet lists show the real model, sharp, in place of a picture. `%gub_petmodel_icon_<pet>%` = yes
  while the icon exists. Settings: `modules.pet-model.icons`, `icon-yaw`.
- Pet model: faces the viewer by default (fixed turn, `yaw: 0`), whichever way the player looks.

## 1.0.2 — 2026-12-22
- Pet model: the active MCPets pet's own BetterModel model, animated, on any screen with an element `gub_pet_model`
  (pinned with GameUI's DisplayPinApi, only the viewer sees it, cut at the box). Pet -> its MythicMob -> the model
  its `model{m=...}` skill uses. `%gub_petmodel_shown%` = yes while it is shown. Settings: `modules.pet-model`.
  Needs BetterModel; without it the screens keep their pictures.

## 1.0.1 — 2026-12-22
- Profile picture: a config.yml made by an older version is updated by itself to the tested view (3/4, facing the viewer:
  yaw 45, tilt 0, feet-below 0.65). The old file is kept as `config.v1.yml`; other settings are not changed.
- `config-version` added to config.yml.
- Shop: `/gub shop buy` now charges the price. EconomyShopGUI 7.3.4's purchase API charged $0 and skipped the
  balance check; the bridge now sets ESGUI's own price (discounts included) before ESGUI checks and withdraws it.

## 1.0.0 — 2026-12-16
First public release.
- bStats metrics (plugin id 36116): server count, active modules, GameUI version. Owners can opt out in plugins/bStats/config.yml.
- Profile picture default is the 3/4 view facing the viewer (tilt 0, feet-below 0.65).
- Player info placeholders `%gub_p_money%`, `%gub_p_money_short%`, `%gub_p_joined%`, `%gub_p_playtime%`,
  `%gub_p_count_<MATERIAL>%` (no PlaceholderAPI expansions needed).
- Jobs: `%gub_jobs_points%` - the player's Jobs points as a plain number (Jobs' own placeholder shows 00.0).
- CosmeticsCore: its own resource pack (`plugins/CosmeticsCore/default_assets.zip`) is copied into GameUI's
  `contents/pack_overlay` at startup, so cosmetic models reach players with GameUI's pack (`sync-pack`, default on).
- `plugins/GameUIBridge/preview-settings.yml` (shipped by screen packs) is read by itself and wins over config.yml;
  `/gub preview set` saves to it too.
- Profile picture: an element with id `gub_profile` shows a player (the screen's `@target`, else the viewer) from the
  waist up, facing the camera with the head straight, cut at the screen's scroll window (`modules.preview.profile`).
  Replaces GameUI's PLAYER element for profile cards: no tilted head, nothing to scroll.
- Player preview: off-hand cosmetics can use a preview-only item model (`slots.hand.model`, `{arm}` = right / left) so
  they are held like in game; `context` per slot; `/gub preview set` (admin) places a slot live.
- Player preview: dye colours of CosmeticsCore / HMCCosmetics cosmetics are shown; `/gub preview` is not slowed down by
  the action cooldown (the refresh after a dye was being dropped).

## Development (0.1.0)
- Player preview: the player's model with worn cosmetics on any screen element `gub_preview` (/gub preview refresh|turn)
- Security review: every action checks the plugin's own permission (battlepass.use / block, odailyquests.progress,
  mcpets.use + pet permission, cosmeticscore / hmccosmetics dye); EconomyShopGUI now always checks section permissions
  and requirements (the short API call skipped them); BattlePass premium unlock can't be paid twice and is refunded if
  BattlePass doesn't apply it; claim all can't overflow the inventory; per-player action cooldown; Jobs quests only for
  joined jobs; `/gub status` module list for admins only.
- Project set up: module loader, `%gub_*%` PlaceholderAPI expansion, `/gub` command, config.
- Working: `%gub_perm_<alias>%`.
- BattlePass module: `/gub bp claim|claimall|unlock`, `%gub_bp_state_<pass>_<tier>%` and more (README).
- Modules: Jobs (quests), O'DailyQuests (deliver), EconomyShopGUI (buy/sell), MCPets (summon), DailyRewards (ready/premium),
  CosmeticsCore + HMCCosmetics (owned, dye). BattlePass quest progress.
- MythicCosmetics, BankPlus, BetterRTP: no module (their own commands/placeholders already cover the screens).
