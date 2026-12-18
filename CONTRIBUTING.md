# Contributing to AnonClient

Thanks for considering a contribution.

## Development setup

- JDK 21
- Internet access for the first Gradle dependency resolution
- Minecraft 1.21.11 and Fabric Loader 0.18.1 for in-game testing

## Build

```bash
./gradlew build
```

On Windows:

```bat
gradlew.bat build
```

## Pull requests

- Keep changes focused and explain the player-facing behavior.
- Do not commit generated `build/` output, local game files, logs, or personal configuration.
- Test the Fabric mod in a clean Minecraft 1.21.11 + Fabric profile where practical.
- Include reproduction steps for bug fixes.
