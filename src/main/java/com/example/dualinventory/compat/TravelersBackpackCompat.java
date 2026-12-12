package com.example.dualinventory.compat;

import com.tiviacz.travelersbackpack.component.ComponentUtils;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/**
 * Optional integration with Traveler's Backpack (Fabric) - soft dependency, only referenced
 * from InventorySwapService behind a FabricLoader.isModLoaded check.
 * <p>
 * Traveler's Backpack stores the worn backpack in its own entity component, completely
 * separate from the vanilla armor/inventory slots - which is why a worn backpack would
 * otherwise be untouched by A/B swaps. equipBackpack() removes whatever is worn first,
 * then equips the given stack (a no-op for EMPTY), and syncs the client automatically.
 */
public final class TravelersBackpackCompat {

    private TravelersBackpackCompat() {}

    /** Returns a copy of the currently worn backpack, or ItemStack.EMPTY if none is worn. */
    public static ItemStack capture(Player player) {
        return ComponentUtils.getWearingBackpack(player).copy();
    }

    /** Equips the given backpack stack (or removes the worn one if it's empty/not a backpack). */
    public static void apply(Player player, ItemStack backpack) {
        ComponentUtils.equipBackpack(player, backpack.copy());
    }
}
