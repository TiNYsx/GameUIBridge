# Commands and permissions

| Command | Who | What |
|---|---|---|
| `/gub` or `/gub status` | everyone | version and active modules |
| `/gub reload` | `gameuibridge.admin` | reload `config.yml` and the modules |
| `/gub <module> <action> …` | `gameuibridge.use` | the module actions — see each module page |

`/gameuibridge` is the full name, `/gub` the alias.

| Permission | Default | |
|---|---|---|
| `gameuibridge.use` | everyone | use `/gub` actions (screens run them as the player) |
| `gameuibridge.admin` | op | `/gub reload` |

The module actions add no permissions of their own: they use the bridged plugin's permissions (a pet's permission,
ESGUI's shop permissions, CosmeticsCore's wear permission…). Players can type the commands themselves, but they can't
do anything with them that the plugin's own menu wouldn't let them do.
