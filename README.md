# Dual Inventory - Forge 1.21.1

Forge 1.21.1 build of Dual Inventory (mod version 1.0.1).

Dual Inventory gives every player two independently saved inventories (A and B) that can be swapped instantly with a keybind (default: Z). A swap covers the main inventory/hotbar (dynamic slot count), the 4 armor slots and the offhand. Saved data survives logout/login, death and dimension changes.

## Tech

| Feature | Implementation |
|---|---|
| Persistent player data | Forge capability (`ICapabilitySerializable`) |
| Networking | Forge `SimpleChannel` |
| Swap key | `RegisterKeyMappingsEvent` |
| [A]/[B] indicator | `ScreenEvent.Render.Post` |
| Data on respawn | `PlayerEvent.Clone` |

## Build

`./gradlew build`

Output: `build/libs/DualInventory-forge-1.21.1-1.0.1.jar`

Requires Java 21 and Forge 52.1.21+ (ForgeGradle 6).

## License

MIT
