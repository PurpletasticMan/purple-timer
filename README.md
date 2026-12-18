# Purple Timer

A purple-themed timer for Minecraft (Fabric, 26.4). Made by **PurpletasticMan**.

- **Client only:** a timer only you can see. Open it from the pause menu (the purple clock button after the other icons).
- **Client + server:** ops also get a SERVER button to start timers for chosen players or everyone.

## Using it

1. Press `Esc`, click the purple clock button.
2. Type hours / minutes / seconds, press **START**. A box with your head, name and time shows in the top right.
3. **SETTINGS:** colour code (like `#B66BFF`), nickname, HUD on/off, sound, HUD corner.
4. **SERVER** (only on a server that has the mod, if you are an op): tick players (or **All**), type a time, **Start Selected**.
   The `+` buttons add that much time to the selected players' running timers.

Settings are saved in `config/purpletimer.json`.

## Building

Needs Java 25.

```
./gradlew build
```

The jar ends up in `build/libs/` (use the one without `-sources`).
Pushing to GitHub builds it automatically: open the run in the **Actions** tab and download the **PurpleTimer** artifact.

## Releasing to Modrinth and CurseForge

1. Create the project pages on both sites and note their project ids.
2. In the GitHub repo go to Settings > Secrets and variables > Actions:
   - Secrets: `MODRINTH_TOKEN`, `CURSEFORGE_TOKEN`
   - Variables: `MODRINTH_ID`, `CURSEFORGE_ID`
3. Tag a release: `git tag v1.0.0 && git push origin v1.0.0`

## License

MIT - Copyright (c) 2026 PurpletasticMan
