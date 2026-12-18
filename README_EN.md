# AnonClient

**AnonClient** is a Minecraft Java Edition client-side Fabric mod with a separate desktop launcher. The interface uses the black-and-purple multi-panel ClickGUI direction shown in the project reference.

> Project status: early prototype. Source code is provided for development and testing. Build and in-game compatibility still need verification on a local Minecraft installation.

## Project targets

| Component | Target |
|---|---|
| Minecraft | Java Edition 1.21.11 |
| Mod loader | Fabric Loader 0.18.1 |
| Fabric API | 0.141.7+1.21.11 |
| Yarn mappings | 1.21.11+build.6 |
| Java | 21 |
| Gradle | 9.2.1 (bootstrapped by the included scripts) |
| Fabric Loom | 1.14.7 |

## Repository layout

```text
AnonClient/
├── .github/workflows/build.yml
├── client-mod/
│   └── src/main/
│       ├── java/dev/anonclient/
│       │   ├── AnonClient.java
│       │   ├── ClickGuiScreen.java
│       │   └── ModuleManager.java
│       └── resources/
│           ├── fabric.mod.json
│           └── assets/anonclient/lang/
├── launcher/
│   └── src/main/java/dev/anonclient/launcher/LauncherApp.java
├── gradle/wrapper/gradle-wrapper.properties
├── build.gradle
├── settings.gradle
├── gradle.properties
├── gradlew
├── gradlew.bat
└── README.md
```

## Features currently in source

### Combat
- **TriggerBot** — attacks a living entity already under the crosshair while the attack key is held. Uses the vanilla attack cooldown.
- **AutoTool** — selects a suitable hotbar tool when mining a targeted block and restores the previous slot when mining stops.

### Movement
- **AutoSprint** — enables sprint while moving forward, subject to basic movement conditions.

### Render / HUD
- **Fullbright** — temporarily sets the client's gamma option to its maximum and restores the previous value when disabled or disconnected.
- **Coordinates** — XYZ position.
- **FPS Counter** — current frames per second.
- **Potion Status** — active status effects and remaining time.
- **Armor HUD** — equipped armor icons.
- **Totem Counter** — totems in the player's inventory.
- **Active Modules** — enabled module list.
- **Target HUD** — name and health of the entity under the crosshair.
- **Speedometer** — horizontal movement speed.
- **Inventory HUD** — hotbar item icons.

### Player / Misc
- **AutoRespawn** — requests respawn when the player is dead and the death screen is open.
- **Zoom** — eases the FOV in/out while the configured key is held.

Some items in the ClickGUI reference layout (such as external staff lists, event schedules, or server chat) are not implemented as network services. The menu displays client-side information only and does not fabricate remote server data.

## Build the repository

Requirements: JDK 21 and an internet connection for the first build. The included `gradlew` / `gradlew.bat` scripts bootstrap Gradle 9.2.1 into the user's Gradle cache and verify the downloaded distribution's SHA-256 checksum.

### Linux / macOS

```bash
chmod +x gradlew
./gradlew build
```

### Windows

```bat
gradlew.bat build
```

The root `build` task builds both projects.

### Build only one project

```bash
./gradlew :client-mod:build
./gradlew :launcher:build
```

### Run the desktop launcher during development

```bash
./gradlew :launcher:run
```

### Build outputs

- Fabric mod: `client-mod/build/libs/anonclient-0.3.0.jar`
- Desktop launcher JAR: `launcher/build/libs/launcher-0.3.0.jar`

The included GitHub Actions workflow builds both projects on pushes and pull requests and uploads the generated JAR files as a workflow artifact.

## Install the Fabric mod

1. Install Minecraft Java Edition 1.21.11.
2. Install Fabric Loader 0.18.1 for Minecraft 1.21.11.
3. Install Fabric API `0.141.7+1.21.11` into the same Fabric profile.
4. Build the project with `./gradlew :client-mod:build` (or `gradlew.bat :client-mod:build` on Windows).
5. Copy `client-mod/build/libs/anonclient-0.3.0.jar` into the profile's `.minecraft/mods` folder.
6. Launch the Fabric 1.21.11 profile using the official Minecraft Launcher.

The AnonClient desktop launcher can also copy a selected mod JAR into the default `.minecraft/mods` folder. It does not replace the official Minecraft launcher or handle Microsoft sign-in.

## Default key bindings

| Key | Action |
|---|---|
| Right Shift | Open / close ClickGUI |
| F6 | Toggle Fullbright |
| F7 | Toggle AutoSprint |
| F8 | Toggle AutoTool |
| F9 | Toggle TriggerBot |
| C (hold) | Zoom, after enabling the Zoom module in ClickGUI |

Module settings are saved in `config/anonclient/modules.properties` inside the Minecraft game directory.

## GitHub setup

To create your own GitHub repository from this source archive:

1. Extract the ZIP file.
2. Create an empty repository on GitHub (for example, `AnonClient`).
3. Open a terminal in the extracted `AnonClient` folder and run:

```bash
git init
git add .
git commit -m "Initial AnonClient source"
git branch -M main
git remote add origin https://github.com/YOUR-USERNAME/AnonClient.git
git push -u origin main
```

Replace `YOUR-USERNAME` with your GitHub username. Alternatively, upload the extracted project files using GitHub's **Add file → Upload files** interface.

## Important limitations

- This is an early source prototype, not a fully QA-tested release. Run the build and test in Minecraft 1.21.11 before distributing it.
- Some module settings are currently fixed in code; the UI is not yet a complete per-module settings editor.
- External services such as staff detection, event schedules, remote chat, and server integrations are not included.
- No anti-cheat bypass, packet spoofing, or server-side exploit code is included.
- The desktop launcher does not download Minecraft, authenticate accounts, or bypass the official login flow.

## License

MIT. See [LICENSE](LICENSE).
