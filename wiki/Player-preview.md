# Player preview

Shows the player's own model, wearing their worn cosmetics (CosmeticsCore, HMCCosmetics or MythicCosmetics), inside a GameUI screen.

## Use it in a screen
Give any element the id `gub_preview`. Its box decides where the model stands and how tall it is. The model appears when the screen opens and is removed when the screen closes.

```yaml
- type: IMAGE
  id: gub_preview
  sprite: blank.png
  position: { x: 360, y: 540 }
  size: { width: 328, height: 448 }
  layer: 6
  actions:
    - { type: RUN_COMMAND, target: 'gub preview turn' }
```

## Commands (run by the player)
| Command | What it does |
|---|---|
| `/gub preview refresh` | Puts the worn cosmetics on the model again. Add it to the click that wears or removes a cosmetic. |
| `/gub preview turn` | Turns the model around. |
| `/gub preview set <slot> <x> <y> <z> <scale> [yaw]` | Admin: moves one kind of cosmetic on the preview live and saves it to the config. |

## Config (`modules.preview`)
| Key | Default | Meaning |
|---|---|---|
| `yaw` | 0 | Direction the model faces (0 = towards the viewer) |
| `face-camera` | 1.0 | Turns the model towards the camera when the box is away from the screen centre (0 = off, -1.0 = the other way) |
| `camera-distance` | 912 | How far the camera is from the screen, in canvas pixels; larger turns the model less |
| `height` | 0.585 | Model height as a share of the box height |
| `feet` | 0.15 | Where the feet stand, measured up from the bottom of the box |
| `offset-x`, `offset-y` | 0 | Move the model inside the box |
| `debug` | false | Logs the box position when a preview spawns |
| `slots.<head/back/hand/balloon>` | | `show`, `offset: [x, y, z]`, `scale`, `yaw` and an optional `model` and `context` for each kind of cosmetic. `context` picks which display of the item model is used: `HEAD` (default for head/back), `THIRD_PERSON_RIGHT_HAND` (default for hand), `FIXED`, `GROUND`, `GUI` or `NONE`. `model` (e.g. `mypack:held_{arm}/{namespace}/{path}`, where `{arm}` is `right` or `left`) shows the cosmetic with another item model on the preview only, for a pose made for it; the real item is not changed |

Needs GameUI 0.0.35.1 or newer.
