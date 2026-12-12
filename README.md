# Dual Inventory - Source Code

## Build

This is a standard ForgeGradle 6 project for **Minecraft 1.20.1 / Forge 47.4.10** on **Java 17**.

```bash
./gradlew build
```

The mod jar is produced in `build/libs/`.

Optional integrations are declared as compile-only dependencies (Curios and Traveler's Backpack) and are downloaded from their public Maven repositories during the build. They are never bundled into the jar.

---

## Project structure
```
src/main/java/com/example/dualinventory/
├── DualInventoryMod.java          - Main class, registers everything on the correct Bus
├── capability/
│   ├── InventorySnapshot.java     - One "snapshot" of a full inventory (save/load, including the backpack and Curios)
│   ├── DualInventoryData.java     - Holds the two copies A and B + which one is active
│   ├── DualInventoryProvider.java - Binds the data to the Forge Capability system
│   ├── CapabilityHandler.java     - Registers the Capability and attaches it to every player
│   └── InventorySwapService.java  - The actual swap logic (the heart) + wiring optional integrations
├── compat/
│   ├── TravelersBackpackCompat.java - Optional integration (soft dependency) with Traveler's Backpack
│   └── CuriosCompat.java            - Optional integration (soft dependency) with all Curios slots
├── network/
│   ├── SwapInventoryPacket.java   - "swap" message from client to server
│   └── NetworkHandler.java        - Registers the network channel
├── client/
│   ├── KeyBindings.java           - Registers the Z key
│   ├── ClientEvents.java          - Watches for the key press (Forge Bus)
│   ├── ClientSetup.java           - Basic client setup (Mod Bus)
│   └── ClientForgeEvents.java     - Draws [A]/[B] on screen (Forge Bus - deliberately separate from ClientSetup)
└── event/
    └── PlayerEvents.java          - Preserves the data after death/dimension change (Forge Bus)
```

## 🔌 Optional integrations (soft dependencies)

Both are **completely optional**: if the mod is not installed, the code simply ignores it (`ModList.isLoaded(...)`) without any crash.

- **Traveler's Backpack**: uses its own `CapabilityUtils.getWearingBackpack`/`equipBackpack`, because it has a separate "wearing" system from the normal inventory.
- **Curios**: walks **all** Curios slots (rings, belts, anything - not just backpacks) through the standard Forge `IItemHandlerModifiable` interface (`getStackInSlot`/`setStackInSlot`) - the same way the real equip/unequip screen uses it, so it stays compatible with Curios' internal sync system.

## 🐛 Real bugs fixed during development (documented for reference)
1. Wrong SRG names for several methods/fields (`items`→`f_35974_`, `getInventory()`→`m_150109_`... etc.) - the source now uses the official Mojang names throughout
2. Registering `PlayerEvents` and `ClientForgeEvents` on the wrong Event Bus (Mod Bus instead of Forge Bus) - this prevented the mod from loading at all
3. Using `broadcastChanges()` (diff-based) instead of `sendAllDataToRemote()` (forced full send) on `containerMenu` - the reason the normal inventory change did not actually reach the player
4. Dynamic support for the inventory slot count (instead of always assuming 36) - to support mods that expand the inventory
5. Curios integration: swapping through the bulk `readTag()` changed the server data correctly but did not send an update to the client (a Curios-specific sync problem) - changed to update each slot individually through `setStackInSlot` instead of bulk replacement

## 🐛 Latest fix (most recent)
**Duplication bug on the first swap:** `applyTo()` stopped writing when the "target inventory" (main list) was completely empty (0 slots - the first-use case of a set that had never been saved before) - so it left the live slots as they were instead of clearing them. The result: on the first swap, hotbar items were "duplicated" into the other set instead of disappearing. Fixed so every live slot is always written explicitly (if there is no saved data for it, it is actually written as "empty").
