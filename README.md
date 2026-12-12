# Dual Inventory - Fabric 1.20.1

Fabric 1.20.1 build of Dual Inventory (mod version 1.0.0).

Dual Inventory gives every player two independently saved inventories (A and B) that can be swapped instantly with a keybind (default: Z). A swap covers the main inventory/hotbar (dynamic slot count), the 4 armor slots and the offhand. Saved data survives logout/login, death and dimension changes.

## Tech

| Feature | Implementation |
|---|---|
| Persistent player data | Fabric data attachment |
| Networking | Fabric legacy channel API |
| Swap key | Fabric key binding API |
| [A]/[B] indicator | Mixin on the inventory screen |
| Data on respawn | `ServerPlayerEvents.COPY_FROM` |
| Optional integrations | Trinkets, Traveler's Backpack (soft dependencies) |

## Build

`./gradlew build`

Output: `build/libs/DualInventory-fabric-1.20.1-1.0.0.jar`

Requires Java 17, Fabric Loader and Fabric API.

## License

MIT
