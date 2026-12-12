# Dual Inventory - Fabric 1.21.1

Fabric 1.21.1 build of Dual Inventory (mod version 1.0.1).

Dual Inventory gives every player two independently saved inventories (A and B) that can be swapped instantly with a keybind (default: Z). A swap covers the main inventory/hotbar (dynamic slot count), the 4 armor slots and the offhand. Saved data survives logout/login, death and dimension changes.

## Tech

| Feature | Implementation |
|---|---|
| Persistent player data | Fabric data attachment |
| Networking | Fabric Networking API payloads |
| Swap key | Fabric key binding API |
| [A]/[B] indicator | Mixin on the inventory screen |
| Data on respawn | `ServerPlayerEvents.COPY_FROM` |

## Build

`./gradlew build`

Output: `build/libs/DualInventory-fabric-1.21.1-1.0.1.jar`

Requires Java 21, Fabric Loader 0.15.11+ and Fabric API 0.116.0+1.21.1.

## License

MIT
