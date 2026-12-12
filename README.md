# Dual Inventory - Forge 26.1.2

Forge 26.1.2 build of Dual Inventory (mod version 1.0.1).

Dual Inventory gives every player two independently saved inventories (A and B) that can be swapped instantly with a keybind (default: Z). A swap covers the main inventory/hotbar (dynamic slot count), the 4 armor slots and the offhand. Saved data survives logout/login, death and dimension changes.

## Tech

| Feature | Implementation |
|---|---|
| Persistent player data | Forge capability (`ICapabilitySerializable`) |
| Networking | Forge `SimpleChannel` |
| Swap key | `RegisterKeyMappingsEvent` |
| [A]/[B] indicator | `ContainerScreenEvent.Render.Foreground` |
| Data on respawn | `PlayerEvent.Clone` |

## Build

`./gradlew build`

Output: `build/libs/DualInventory-forge-26.1.2-1.0.1.jar`

Requires Java 25, Gradle 9.6+ and Forge 64.x (ForgeGradle 7).

## License

MIT
