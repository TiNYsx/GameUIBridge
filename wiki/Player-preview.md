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

## Profile picture (`gub_profile`)
An element with id `gub_profile` shows a player from the waist up instead: standing still, head straight, turned to face
the camera, with their worn cosmetics. The model is cut off at the element's box, so the legs below it are hidden.
The element can sit in a scroll window (as below) or on its own.

```yaml
scrollables:
  - { id: pcard, position: { x: 468, y: 388 }, size: { width: 176, height: 164 }, step: 0, edge: CUT }
elements:
  - type: IMAGE
    id: gub_profile
    sprite: rect.png
    alpha: 0
    position: { x: 556, y: 610 }
    size: { width: 176, height: 164 }
    scrollRegion: pcard
```

Config (`modules.preview.profile`):
| Key | Default | Meaning |
|---|---|---|
| `player` | `%player_name@target%` | Whose model; a GameUI placeholder. Empty or not resolved = the viewer |
| `clip-window` | auto | What cuts the model off: `auto` = the `gub_profile` box itself (the legs below it are hidden); a number = a GameUI clip window id; 0 = no cut |
| `height` | 1.5 | Model height as a share of the box height |
| `feet-below` | 0.57 | How far below the box the feet stand (share of the box height) |
| `yaw` | 45 | Turn after facing the camera: 0 = straight at the viewer |
| `tilt` | 1 | Tilts the model towards the camera (seen from above), in degrees; 0 = off. Experimental: larger values may lean the model |
| `pose-yaw-sign`, `pose-order` | -1, tilt-first | How the turn and the tilt are combined when tilting (advanced) |
| `tilt-axis` | 0 | Turns the tilt axis if the model leans sideways instead of towards the camera |
| `offset-x`, `offset-y` | 0 | Move the model |
| `cosmetics` | true | Show the player's worn cosmetics |

Needs GameUI 0.0.35.1 or newer.
