# MCPets

Module id `pets` · config `modules.mcpets` · needs MCPets

Summons the same way as clicking a pet in MCPets' menu (MCPets' permission check and messages), as the player.

## Commands

| Command | What |
|---|---|
| `/gub pets summon <id>` | summon the pet; if that pet is already out, send it back |
| `/gub pets dismiss` | send every active pet back |

The summon happens a quarter of a second (5 ticks) after the command. **Close the screen first** in the same click:
while a GameUI screen is open, MCPets sees the player somewhere else and would keep teleporting the new pet.

```yaml
actions:
  - { type: CLOSE, target: my_pets_screen }
  - { type: RUN_COMMAND, target: 'gub pets summon blue_wizard' }
```

## Placeholders

| Placeholder | Value |
|---|---|
| `%gub_pets_owned_<id>%` | `yes` / `no` — the player may summon it (the pet's `Permission`) |
| `%gub_pets_active_<id>%` | `yes` / `no` |
| `%gub_pets_active%` | id of the active pet, empty when none |

**Tip:** a pet whose MythicMob is a monster (zombie, skeleton…) disappears at once on a peaceful world. Use a passive
base mob (wolf, cat…) for model pets.
