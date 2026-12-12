# Dual Inventory - Fabric 26.3

Fabric 26.3 build of Dual Inventory (mod version 1.0.1).

Dual Inventory gives every player two independently saved inventories (A and B) that can be swapped instantly with a keybind (default: Z). A swap covers the main inventory/hotbar (dynamic slot count), the 4 armor slots and the offhand. Saved data survives logout/login, death and dimension changes.

## Tech

| Feature | Implementation |
|---|---|
| Persistent player data | Fabric data attachment |
| Networking | Fabric Networking API payloads |
| Swap key | `KeyMappingHelper` + `KeyMapping.Category` |
| [A]/[B] indicator | Mixin on `InventoryScreen#extractRenderState` |
| Data on respawn | `ServerPlayerEvents.COPY_FROM` |

## Build

`./gradlew build`

Output: `build/libs/DualInventory-fabric-26.3-1.0.1.jar`

Requires Java 25, Gradle 9.9.4+ and Fabric API 0.169.x. Minecraft 26.x ships unobfuscated, so the project uses the `net.fabricmc.fabric-loom` no-remap plugin.

## License

MIT
