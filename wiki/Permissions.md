# Permissions

Module id `perm` · always on

GameUI can't hand a permission with dots (`group.vip`) to PlaceholderAPI. Give it a short alias in
[config](Configuration#permission-aliases):

```yaml
permission-aliases:
  vip: group.vip
```

| Placeholder | Value |
|---|---|
| `%gub_perm_<alias>%` | `yes` / `no` |

Without an alias, `-` stands for `.`: `%gub_perm_group-vip%` checks `group.vip`.

```yaml
visible: "{= %gub_perm_vip% == 'yes' }"
```
