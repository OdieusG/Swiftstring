# Swiftstring

A Minecraft mod for Paper, Fabric, NeoForge and Forge (Minecraft 1.21.1 to 26.4.1) that makes bows draw and crossbows load faster, with the time set by the server. It can be turned on and off. On a server, players don't need to install anything.

## What it does

- **Bows:** a full-power shot after `bow_draw_ticks` instead of vanilla's 20 ticks (1 second). Default: 4 ticks (a fifth of a second).
- **Crossbows:** loaded after `crossbow_charge_ticks` instead of vanilla's 25 ticks (1.25 seconds). Default: 2 ticks (a tenth of a second). Quick Charge still makes it faster by the same share as in vanilla.
- A crossbow loads the moment it is charged, while the player still holds it, as in Minecraft 1.21.5 and later (on Fabric, NeoForge and Forge this also applies to 1.21.1 to 1.21.4).
- **Rapid fire (off by default):** with `crossbow_hold_to_fire = true`, a player who keeps the use button held fires the crossbow as soon as it is loaded, and it starts loading again. Arrows, Multishot and durability work as in vanilla.
- Only players are affected by default; skeletons, pillagers and other mobs shoot at vanilla speed. Set `affect_mobs = true` to speed them up too.

## What players see

Players don't need the mod. Its timing is decided by the server, so a full-power arrow and a loaded crossbow come sooner for everyone.

- **Players without the mod:** the bow still looks like it pulls back at vanilla speed. On Minecraft 1.21.5 and later the crossbow's pull speeds up too: while a player charges it, Swiftstring puts a hidden enchantment on it that changes Minecraft's own charge time (every client reads that), and takes it off as soon as the charge ends. Turn this off with `crossbow_pull_for_everyone = false`. On 1.21.1 to 1.21.4, and with it off, the crossbow pulls at vanilla speed and switches to the loaded look at the set time.
- **Players who also install the mod (Fabric, NeoForge or Forge, same jar as the server's):** the pulled-back bow, the zoom while drawing and the crossbow's pull all animate at the server's speed. The server tells them its settings when they join and whenever an operator changes them (turn this off with `sync_to_clients = false`). On a server without Swiftstring they see vanilla animations.
- **Single player:** the same as installing the mod.

A note on the hidden enchantment: it is only on a crossbow while a player charges it. If the server stops in the middle of a charge, that one crossbow keeps it until its owner next plays; if Swiftstring is removed before then, Minecraft can't read that enchantment on that crossbow. On Paper, the plugin writes a small data pack (`datapacks/swiftstring`) into the world folder for it.

## Configuration

Fabric, NeoForge and Forge create `config/swiftstring.toml`. Paper creates `plugins/Swiftstring/config.toml`.

```toml
[swiftstring]
enabled = true
bow_draw_ticks = 4
crossbow_charge_ticks = 2
sync_to_clients = true
crossbow_pull_for_everyone = true
crossbow_hold_to_fire = false
affect_mobs = false
```

Anyone can check whether Swiftstring is on, and its bow and crossbow times, with `/swiftstring status` (it also works in single player without cheats); the server log shows the same line at start-up. Operators can see every setting with `/swiftstring`, change one with `/swiftstring set <section.key> <value>` (for example `/swiftstring set swiftstring.bow_draw_ticks 8`) and reload the file with `/swiftstring reload`. Changes apply immediately; invalid values are rejected without replacing the current configuration. 20 ticks = 1 second.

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
