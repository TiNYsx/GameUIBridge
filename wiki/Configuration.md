# Configuration

`plugins/GameUIBridge/config.yml`. Apply changes with `/gub reload` (or a restart).

## modules

Every module is on by default and only loads when its plugin is installed. Turn one off with `enabled: false`.

```yaml
modules:
  battlepass:
    enabled: true
    unlock-premium:            # /gub bp unlock
      enabled: false           # off by default: nothing can be bought until you turn it on
      price: 50000
      currency: vault          # vault | playerpoints | battlepass (the pass's own currency)
      commands: []             # console commands after a purchase, %player% = the buyer
  jobs: { enabled: true }
  odailyquests: { enabled: true }
  economyshopgui: { enabled: true }
  cosmeticscore: { enabled: true }
  hmccosmetics: { enabled: true }
  mcpets: { enabled: true }
  dailyrewards: { enabled: true }
```

**Premium pass with a permission:** if `BattlePass/passes/premium.yml` has a `required-permission`, give it after the
purchase so BattlePass doesn't take the pass back:

```yaml
      commands:
        - "lp user %player% permission set battlepass.premium"
```

## action-cooldown-ms

```yaml
action-cooldown-ms: 250
```

Minimum time between two `/gub` actions of the same player. Stops double clicks and macros from running a purchase
or claim twice.

## permission-aliases

GameUI can't pass a permission with dots (`group.vip`) to PlaceholderAPI, so give it a short name:

```yaml
permission-aliases:
  vip: group.vip
  builder: myserver.build
```

Then `%gub_perm_vip%` → `yes` / `no`. See [Permissions](Permissions).

## messages

MiniMessage format. `prefix` goes in front of every message. Leave a message empty (`""`) to send nothing.

| Key | When | Tags |
|---|---|---|
| `module-missing` | `/gub <module>` for a plugin that isn't installed | |
| `bp-no-permission` | no `battlepass.use` (or blocked) | |
| `bp-season-ended` | unlock after the season ended | |
| `bp-unlock-failed` | BattlePass didn't apply the pass; the price was given back | `<price>` |
| `bp-not-loaded` | the player's battle pass data isn't loaded yet | |
| `bp-claimed` | tiers claimed | `<count>` |
| `bp-nothing-to-claim` | nothing to claim | |
| `bp-inventory-full` | claiming stopped, inventory full | |
| `bp-unlock-disabled` | `unlock-premium.enabled: false` | |
| `bp-already-premium` | player already has premium | |
| `bp-cannot-afford` | not enough money/points | `<price>` |
| `bp-unlocked` | premium bought | `<price>` |
| `shop-bought` / `shop-sold` | ESGUI transaction done (empty by default: ESGUI sends its own message) | `<amount>` |
| `shop-disabled-world` | ESGUI's disabled worlds for `/shop` / `/sellall` | |
| `shop-unknown-item` | the item isn't in the shop | |
| `shop-<result>` | an ESGUI result, lower case with `-`: `shop-insufficient-funds`, `shop-no-inventory-space`, `shop-no-permissions`, `shop-not-enough-items`, `shop-no-item-stock-left`, `shop-reached-sell-limit`, … | |
