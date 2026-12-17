# GameUIBridge Spigot artwork

Suggested resource title: **GameUIBridge | Independent GameUI Add-on | Plugin Integrations**

Suggested short description: **Use supported plugin actions, placeholders and player previews in your GameUI screens.**

## Publishing

1. Use `icon_96.png` as the resource icon. `icon_512.png` is the larger export of the same symbol.
2. The main [SPIGOT.bbcode](../../SPIGOT.bbcode) uses public raw GitHub image URLs pointing to `main/docs/spigot/v2/`. **Commit and push these assets to that branch before using those URLs on Spigot.** This artwork task does not publish or push the repository.
3. Alternatively, upload the five banners to Spigot and replace the five `[IMG]...[/IMG]` URLs with the resulting attachment URLs.
4. Paste the BBCode into the resource description's BBCode/source editor. The banner contains only the mouse-plus symbol and the plugin name. The description text states it is not an official GameUI release and links the original GameUI page near the top and at the end.

No demo image is included or referenced: add a real in-game screenshot or GIF when one is available.

## Files

| File | Pixels | Use |
| --- | --- | --- |
| `banner.png` | 1000 x 170 | Title and clicking mouse with a plus |
| `information.png` | 1000 x 170 | Information heading |
| `functions.png` | 1000 x 170 | Functions heading |
| `installation.png` | 1000 x 170 | Installation & Commands heading |
| `end.png` | 1000 x 170 | Thank you heading |
| `icon_96.png` | 96 x 96 | Spigot resource icon |
| `icon_512.png` | 512 x 512 | Larger resource icon |

The earlier files directly under `docs/spigot/` are preserved. The description references this `v2` set.

## Style and editable source

The five banners match the WelcomeAds reference's canvas size and main lettering scale: seven logical pixels high at 5x, with a one-logical-pixel downward shadow. The lettering is stored as bitmap rows in [source/lettering.json](source/lettering.json). Most letter shapes were reconstructed from the user's WelcomeAds artwork; missing letters were drawn to match. No installed font is required. The wider name naturally takes more horizontal space than WelcomeAds.

The warm palette preserves the direction of the existing GameUIBridge draft:

- Background: `#E8CBB3`
- Ink: `#5A2418`
- Shadow: `#B0705A`
- Mouse highlight: `#FCF1E6`

The symbol is a physical computer mouse with a pressed left button, click marks and a separate plus on its right. It is drawn directly in the editable pixel geometry in [source/render.py](source/render.py) for sharp edges and consistent colors. This revision replaces the earlier bridge symbol and removes the banner's credit line. See [source/icon-design.txt](source/icon-design.txt) for the design specification.

Rebuild with Pillow installed:

```powershell
py -3.14 docs/spigot/v2/source/render.py
```

Use another Python interpreter with Pillow if preferred. The renderer only updates the seven PNG exports in this `v2` directory.

Reference artwork: [WelcomeAds on Spigot](https://www.spigotmc.org/resources/122137/), especially its [title banner](https://www.spigotmc.org/attachments/banner-png.877608/), [information heading](https://www.spigotmc.org/attachments/information-png.877605/), [functions heading](https://www.spigotmc.org/attachments/functions-png.878309/), [installation heading](https://www.spigotmc.org/attachments/installandcommand-png.877607/) and [thank-you heading](https://www.spigotmc.org/attachments/end-png.877606/).

## Copy accuracy

The public description follows the implementation and installation wiki: supported integrations only, manual screen wiring, optional modules, built-in bridge placeholders, admin-only module status, and separate GameUI ownership. Paper's minimum is listed as 1.21.11+ to match `build.gradle.kts` and `wiki/Installation.md`, rather than the older 1.21.4 claim in the previous description. GameUI 0.0.35.1 is identified as the repository's reference version, without promising compatibility with every future update.

Only artwork and publishing copy were changed; plugin behavior was not changed or tested on a running Minecraft server for this task.
