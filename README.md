# Dual Inventory - NeoForge 26.1.2

NeoForge 26.1.2 build of Dual Inventory (mod version 1.0.1).

Dual Inventory gives every player two independently saved inventories (A and B) that can be swapped instantly with a keybind (default: Z). A swap covers the main inventory/hotbar (dynamic slot count), the 4 armor slots and the offhand. Saved data survives logout/login, death and dimension changes.

## Tech

| Feature | Implementation |
|---|---|
| Persistent player data | NeoForge data attachment (`AttachmentType`) |
| Networking | NeoForge payloads |
| Swap key | `RegisterKeyMappingsEvent` + `KeyMapping.Category` |
| [A]/[B] indicator | `ContainerScreenEvent.Render.Foreground` |
| Data on respawn | `copyOnDeath` + `PlayerEvent.Clone` |

## Build

`./gradlew build`

Output: `build/libs/DualInventory-neoforge-26.1.2-1.0.1.jar`

Requires Java 25, Gradle 9.2.1+ and NeoForge 26.1.2.130 (ModDevGradle 2.0.150).

## License

MIT
