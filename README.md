# Swiftstring

A Minecraft mod for Paper, Fabric, NeoForge and Forge (Minecraft 1.21.1 to 26.4.1) that makes bows draw and crossbows charge faster, with times you choose. On a server, players don't need to install anything. The Fabric, NeoForge and Forge builds can also be installed on the client, for single-player worlds and to see the faster bow draw on servers.

## What players see

| | Server timing | Crossbow animation | Bow animation |
|---|---|---|---|
| Player without Swiftstring (vanilla client) | Faster | Faster | Normal speed (the shot still comes out at full power after the shorter draw) |
| Player with Swiftstring on Fabric, NeoForge or Forge | Faster | Faster | Faster |
| Single player with Swiftstring installed | Faster | Faster | Faster |

Crossbows show the faster charge on every client because Swiftstring puts a hidden enchantment on the crossbow while it is being charged; Minecraft's own charge time reads it. The enchantment comes off as soon as the charge ends, the crossbow doesn't shimmer, and Quick Charge still takes 5 ticks off per level on top. Bows have no such setting in Minecraft, so the draw animation is drawn by the client and only speeds up when the player has Swiftstring installed.

## Configuration

Fabric, NeoForge and Forge create `config/swiftstring.toml`. Paper creates `plugins/Swiftstring/config.toml`.

| Setting | Default | What it does |
|---|---|---|
| `swiftstring.enabled` | `true` | Turns Swiftstring on or off. |
| `swiftstring.bow_enabled` | `true` | Faster bow draw. |
| `swiftstring.bow_draw_ticks` | `10` | Ticks to full draw (20 ticks = 1 second; vanilla is 20). 1 to 100. |
| `swiftstring.crossbow_enabled` | `true` | Faster crossbow charge. |
| `swiftstring.crossbow_charge_ticks` | `12` | Ticks to charge without Quick Charge (vanilla is 25). 1 to 200. |
| `swiftstring.client_animation` | `true` | Use the hidden enchantment so players see the faster draw. When `false`, only the server timing changes. |

Operators can change a value with `/swiftstring set <key> <value>`, reload the file with `/swiftstring reload` and see every value with `/swiftstring status`. Changes apply immediately; invalid values are rejected without replacing the current configuration.

On Paper, the plugin writes a small data pack (`swiftstring`) into the main world's `datapacks` folder when the server starts, so the hidden enchantments load on the same start. It stays there if the plugin is removed, which keeps any item from ever pointing at a missing enchantment.

## Downloads

Every jar is attached to the [GitHub releases](https://github.com/OdieusG/Swiftstring/releases). Pick the one for your server type and Minecraft version; each jar's name says both. Each release also has a zip per server type (`swiftstring-paper-1.0.zip` and so on) and `swiftstring-all-1.0.zip` with every jar, each with a readme saying which jar fits which version.

| Jar | Server type | Minecraft |
|---|---|---|
| `swiftstring-paper-1.0+1.21.1-26.4.1.jar` | Paper | 1.21.1 to 26.4.1 |
| `swiftstring-fabric-1.0+1.21.1.jar` | Fabric | 1.21.1 |
| `swiftstring-fabric-1.0+1.21.2-1.21.4.jar` | Fabric | 1.21.2 to 1.21.4 |
| `swiftstring-fabric-1.0+1.21.5-1.21.8.jar` | Fabric | 1.21.5 to 1.21.8 |
| `swiftstring-fabric-1.0+1.21.9-1.21.10.jar` | Fabric | 1.21.9 to 1.21.10 |
| `swiftstring-fabric-1.0+1.21.11.jar` | Fabric | 1.21.11 |
| `swiftstring-fabric-1.0+26.1-26.1.2.jar` | Fabric | 26.1 to 26.1.2 |
| `swiftstring-fabric-1.0+26.2.jar` | Fabric | 26.2 |
| `swiftstring-fabric-1.0+26.3.jar` | Fabric | 26.3 |
| `swiftstring-fabric-1.0+26.4-26.4.1.jar` | Fabric | 26.4 to 26.4.1 |
| `swiftstring-neoforge-1.0+1.21.1.jar` | NeoForge | 1.21.1 |
| `swiftstring-neoforge-1.0+1.21.2-1.21.4.jar` | NeoForge | 1.21.2 to 1.21.4 |
| `swiftstring-neoforge-1.0+1.21.5-1.21.8.jar` | NeoForge | 1.21.5 to 1.21.8 |
| `swiftstring-neoforge-1.0+1.21.9-1.21.10.jar` | NeoForge | 1.21.9 to 1.21.10 |
| `swiftstring-neoforge-1.0+1.21.11.jar` | NeoForge | 1.21.11 |
| `swiftstring-neoforge-1.0+26.1-26.1.2.jar` | NeoForge | 26.1 to 26.1.2 |
| `swiftstring-neoforge-1.0+26.2.jar` | NeoForge | 26.2 |
| `swiftstring-neoforge-1.0+26.3.jar` | NeoForge | 26.3 |
| `swiftstring-neoforge-1.0+26.4-26.4.1.jar` | NeoForge | 26.4 to 26.4.1 |
| `swiftstring-forge-1.0+1.21.1.jar` | Forge | 1.21.1 |
| `swiftstring-forge-1.0+1.21.2-1.21.4.jar` | Forge | 1.21.2 to 1.21.4 |
| `swiftstring-forge-1.0+1.21.5.jar` | Forge | 1.21.5 |
| `swiftstring-forge-1.0+1.21.6-1.21.8.jar` | Forge | 1.21.6 to 1.21.8 |
| `swiftstring-forge-1.0+1.21.9-1.21.10.jar` | Forge | 1.21.9 to 1.21.10 |
| `swiftstring-forge-1.0+1.21.11.jar` | Forge | 1.21.11 |
| `swiftstring-forge-1.0+26.1-26.1.2.jar` | Forge | 26.1 to 26.1.2 |
| `swiftstring-forge-1.0+26.2.jar` | Forge | 26.2 |
| `swiftstring-forge-1.0+26.3.jar` | Forge | 26.3 |
| `swiftstring-forge-1.0+26.4-26.4.1.jar` | Forge | 26.4 to 26.4.1 |

- **Paper:** put the jar in the server's `plugins` folder.
- **Fabric:** put the jar in `mods`, together with Fabric API for the same Minecraft version. Needs Fabric Loader 0.20.1 or newer.
- **NeoForge:** put the jar in `mods`.
- **Forge:** put the jar in `mods`.

Players don't install anything. Minecraft 1.21.x servers run on Java 21; 26.x servers need Java 25.

## Building

`./gradlew release` builds every jar into `build/release`.

Publishing a release on GitHub runs the **Release jars** workflow, which builds every jar and attaches it to that release. It can also be run by hand from the Actions tab for an existing release tag.
