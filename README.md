# Scoreboard Scale

A lightweight, client-side Fabric mod for Minecraft that customizes the in-game **Scoreboard Sidebar** without altering anything else.

## Features

- **Scoreboard Scale:** Resize the Scoreboard Sidebar from **50% to 150%** (default **100%**), anchored cleanly to the right edge of the screen.
- **Hide Score Numbers:** Hide the score numbers on the right side of the Scoreboard Sidebar and shrink the background box tightly around the text.

## Configuration

Settings are saved to `config/scoreboard-scale.json` and integrate into **Options > Video Settings > Scoreboard Scale** when **Reese's Sodium Options** (with **Sodium**) is installed.

## Building from Source

```bash
./gradlew build
```

The built mod JAR is output to `build/libs/sidebar-<version>.jar`.

## License

This project is licensed under the MIT License - see [LICENSE](LICENSE) for details.
