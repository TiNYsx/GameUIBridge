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

## Config (`modules.preview`)
| Key | Default | Meaning |
|---|---|---|
| `yaw` | 0 | Direction the model faces (0 = towards the viewer) |
| `face-camera` | 1.0 | Turns the model towards the camera when the box is away from the screen centre (0 = off, -1.0 = the other way) |
| `height` | 0.78 | Model height as a share of the box height |
| `feet` | 0.1 | Where the feet stand, measured up from the bottom of the box |
| `offset-x`, `offset-y` | 0 | Move the model inside the box |
| `debug` | false | Logs the box position when a preview spawns |
| `slots.<head/back/hand/balloon>` | | `show`, `offset: [x, y, z]` and `scale` for each kind of cosmetic |

Needs GameUI 0.0.35.1 or newer.
