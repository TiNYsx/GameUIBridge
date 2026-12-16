# Changelog

## 1.0.0 — 2026-12-16
First public release.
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
