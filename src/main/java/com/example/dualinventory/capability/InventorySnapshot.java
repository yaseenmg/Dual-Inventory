package com.example.dualinventory.capability;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.NonNullList;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

/**
 * A plain-data snapshot of everything a swap needs to cover: the main/hotbar slots (size
 * read dynamically - NOT hardcoded to vanilla's 36, so mods that resize the player's real
 * Inventory.items list are fully supported), the 4 armor slots, and the offhand slot.
 * <p>
 * Serialized through a proper Codec (not raw NBT) because 1.20.5+ ItemStacks are made of
 * data components, some of which need registry access - the codec context provides it.
 */
public class InventorySnapshot {

    public static final int ARMOR_SIZE = 4;

    public static final Codec<InventorySnapshot> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            ItemStack.OPTIONAL_CODEC.listOf().fieldOf("Main").orElseGet(ArrayList::new)
                    .forGetter(s -> s.main),
            ItemStack.OPTIONAL_CODEC.listOf().fieldOf("Armor").orElseGet(ArrayList::new)
                    .forGetter(s -> List.copyOf(s.armor)),
            ItemStack.OPTIONAL_CODEC.fieldOf("Offhand").orElse(ItemStack.EMPTY)
                    .forGetter(s -> s.offhand),
            ItemStack.OPTIONAL_CODEC.fieldOf("TravelersBackpack").orElse(ItemStack.EMPTY)
                    .forGetter(s -> s.travelersBackpack),
            ItemStack.OPTIONAL_CODEC.listOf().fieldOf("Trinkets").orElseGet(ArrayList::new)
                    .forGetter(s -> s.trinketsData)
    ).apply(instance, InventorySnapshot::new));

    /** Sized dynamically to whatever the live Inventory.items contained at capture time. */
    public List<ItemStack> main = new ArrayList<>();

    public final NonNullList<ItemStack> armor = NonNullList.withSize(ARMOR_SIZE, ItemStack.EMPTY);
    public ItemStack offhand = ItemStack.EMPTY;

    /** The worn Traveler's Backpack (with its contents preserved), if that mod is installed and one was worn at capture time. */
    public ItemStack travelersBackpack = ItemStack.EMPTY;

    /** Contents of every accessory slot, in slot order, when an accessory mod integration is present. */
    public List<ItemStack> trinketsData = new ArrayList<>();

    public InventorySnapshot() {}

    private InventorySnapshot(List<ItemStack> main, List<ItemStack> armor, ItemStack offhand,
                              ItemStack travelersBackpack, List<ItemStack> trinketsData) {
        this.main = new ArrayList<>(main);
        for (int i = 0; i < ARMOR_SIZE; i++) {
            this.armor.set(i, i < armor.size() ? armor.get(i) : ItemStack.EMPTY);
        }
        this.offhand = offhand;
        this.travelersBackpack = travelersBackpack;
        this.trinketsData = new ArrayList<>(trinketsData);
    }

    /** Copies the live contents of the player's vanilla inventory into this snapshot. */
    public void captureFrom(Inventory inv) {
        int liveMainSize = inv.items.size();
        main = new ArrayList<>(liveMainSize);
        for (int i = 0; i < liveMainSize; i++) {
            main.add(inv.items.get(i).copy());
        }
        for (int i = 0; i < ARMOR_SIZE; i++) {
            armor.set(i, inv.armor.get(i).copy());
        }
        offhand = inv.offhand.get(0).copy();
    }

    /**
     * Writes this snapshot into the player's live inventory. Every live main-inventory slot
     * is explicitly written - either the saved item, or EMPTY when this snapshot has no data
     * for that slot - so a slot is never left holding whatever was there before the swap.
     */
    public void applyTo(Inventory inv) {
        int liveMainSize = inv.items.size();
        for (int i = 0; i < liveMainSize; i++) {
            ItemStack toSet = i < main.size() ? main.get(i).copy() : ItemStack.EMPTY;
            inv.items.set(i, toSet);
        }
        for (int i = 0; i < ARMOR_SIZE; i++) {
            inv.armor.set(i, armor.get(i).copy());
        }
        inv.offhand.set(0, offhand.copy());
    }

    public void copyFrom(InventorySnapshot other) {
        this.main = new ArrayList<>(other.main);
        for (int i = 0; i < ARMOR_SIZE; i++) {
            this.armor.set(i, other.armor.get(i));
        }
        this.offhand = other.offhand;
        this.travelersBackpack = other.travelersBackpack;
        this.trinketsData = new ArrayList<>(other.trinketsData);
    }
}
