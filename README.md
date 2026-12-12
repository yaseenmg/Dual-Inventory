# Dual Inventory - NeoForge 1.21.11

NeoForge 1.21.11 build of Dual Inventory (mod version 1.0.1).

Dual Inventory gives every player two independently saved inventories (A and B) that can be swapped instantly with a keybind (default: Z). A swap covers the main inventory/hotbar (dynamic slot count), the 4 armor slots and the offhand. Saved data survives logout/login, death and dimension changes.

## Tech

| Feature | Implementation |
|---|---|
| Persistent player data | NeoForge data attachment (`AttachmentType`) |
| Networking | NeoForge payloads |
| Swap key | `RegisterKeyMappingsEvent` |
| [A]/[B] indicator | `ScreenEvent.Render.Post` |
| Data on respawn | `copyOnDeath` + `PlayerEvent.Clone` |

## Build

`./gradlew build`

Output: `build/libs/DualInventory-neoforge-1.21.11-1.0.1.jar`

Requires Java 21 and NeoForge 21.11.48 (ModDevGradle 2.0.150).

## License

MIT
