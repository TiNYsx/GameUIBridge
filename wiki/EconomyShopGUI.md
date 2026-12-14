# EconomyShopGUI

Module id `shop` · config `modules.economyshopgui` · needs EconomyShopGUI

Buys and sells through ESGUI's own API: its prices, discounts, stock, limits, permissions and requirements, and the
**real shop item** (potions, enchanted books, spawners, custom items) — all as the player.

`<item>` is `<section>.<item id>` from ESGUI's `shops/<section>.yml`, e.g. `Blocks.stone`, `Potions.speed_potion`.
ESGUI's full path (`Blocks.page1.items.stone`) works too.

## Commands

| Command | What |
|---|---|
| `/gub shop buy <item> <amount>` | buy |
| `/gub shop sell <item> <amount>` | sell |

Result messages: `shop-…` keys in [config](Configuration#messages).

## Placeholders

| Placeholder | Value |
|---|---|
| `%gub_shop_buy_<item>%` | price for one (with the player's discounts) |
| `%gub_shop_sell_<item>%` | sell price for one |
| `%gub_shop_stock_<item>%` | stock left, `-1` = unlimited |
| `%gub_shop_name_<item>%` | display name |

## Example: BUY button with an amount variable

```yaml
actions:
  - { type: RUN_COMMAND, target: 'gub shop buy Blocks.stone %var.shop_amt%' }
```
