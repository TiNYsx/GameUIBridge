# Installation

## Requirements

- Paper 1.21.11+ (tested on 26.3), Java 21+
- [PlaceholderAPI](https://www.spigotmc.org/resources/6245/)
- GameUI
- Any of the [supported plugins](Home#supported-versions) you want to bridge
- Vault and/or PlayerPoints only if you sell the premium battle pass for money/points

## Install

1. Put `GameUIBridge-<version>.jar` in `plugins/`.
2. Restart the server (not `/reload`).
3. Run `/gub status`. It lists the active modules, e.g.

   ```
   GameUI Bridge 0.1.0 - active: [bp, jobs, odq, shop, pets, dr, perm]
   ```

   A module that's missing here means its plugin isn't installed/enabled, or it's turned off in
   [config.yml](Configuration).

4. Check a placeholder: `/papi parse me %gub_bp_claimable%`.

## Updating

Replace the jar and restart. Your `config.yml` is kept; new keys are documented in [Configuration](Configuration) and
in `CHANGELOG.md`.

## Building from source

```
git clone <repo>
cd GameUIBridge
# put the jars of the bridged plugins in libs/ (they are not on Maven, and not committed)
./gradlew build        # Windows: .\gradlew.bat build
```

The jar is in `build/libs/`.
