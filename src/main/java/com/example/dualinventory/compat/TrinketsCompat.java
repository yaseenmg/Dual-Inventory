package com.example.dualinventory.compat;

import dev.emi.trinkets.api.TrinketInventory;
import dev.emi.trinkets.api.TrinketsApi;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Optional integration with Trinkets - the Fabric accessory system (soft dependency: this
 * class is only referenced from InventorySwapService behind a FabricLoader.isModLoaded
 * check, so the JVM never loads it when Trinkets isn't installed).
 * <p>
 * Trinkets stores accessories in per-slot {@link TrinketInventory} instances (each one is a
 * regular vanilla Container). Mutating them one-by-one through setItem() goes through the
 * same path Trinkets' own equip/unequip UI uses, so its internal client sync is triggered
 * normally. The flattened capture order (group, slot, index) is stable between calls, which
 * is what lets apply() put every stack back into the slot it came from.
 */
public final class TrinketsCompat {

    private TrinketsCompat() {}

    /** Returns a copy of every Trinkets slot's contents, in slot order. */
    public static List<ItemStack> capture(Player player) {
        List<ItemStack> result = new ArrayList<>();
        TrinketsApi.getTrinketComponent(player).ifPresent(component -> {
            for (Map<String, TrinketInventory> group : component.getInventory().values()) {
                for (TrinketInventory inventory : group.values()) {
                    for (int i = 0; i < inventory.getContainerSize(); i++) {
                        result.add(inventory.getItem(i).copy());
                    }
                }
            }
        });
        return result;
    }

    /** Restores previously captured Trinkets contents (or clears all slots if stacks is empty/null). */
    public static void apply(Player player, List<ItemStack> stacks) {
        TrinketsApi.getTrinketComponent(player).ifPresent(component -> {
            int index = 0;
            for (Map<String, TrinketInventory> group : component.getInventory().values()) {
                for (TrinketInventory inventory : group.values()) {
                    for (int i = 0; i < inventory.getContainerSize(); i++) {
                        ItemStack toSet = (stacks != null && index < stacks.size())
                                ? stacks.get(index).copy()
                                : ItemStack.EMPTY;
                        inventory.setItem(i, toSet);
                        index++;
                    }
                }
            }
            component.update();
        });
    }
}
