package com.example.dualinventory.capability;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

/**
 * A plain-data snapshot of everything a swap needs to cover: the main/hotbar slots (size
 * read dynamically - NOT hardcoded to vanilla's 36, so mods that resize the player's real
 * Inventory.items list are fully supported), the 4 armor slots, and the offhand slot.
 * <p>
 * NBT (de)serialization needs a registry lookup provider because 1.20.5+ ItemStacks are
 * made of data components, some of which reference registries.
 */
public class InventorySnapshot {

    public static final int ARMOR_SIZE = 4;

    /** Sized dynamically to whatever the live Inventory.items contained at capture time. */
    public List<ItemStack> main = new ArrayList<>();

    public final NonNullList<ItemStack> armor = NonNullList.withSize(ARMOR_SIZE, ItemStack.EMPTY);
    public ItemStack offhand = ItemStack.EMPTY;

    /** The worn Traveler's Backpack (with its contents preserved), if that mod is installed and one was worn at capture time. */
    public ItemStack travelersBackpack = ItemStack.EMPTY;

    /** Contents of every accessory slot, in slot order, when an accessory mod integration is present. */
    public List<ItemStack> trinketsData = new ArrayList<>();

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

    public CompoundTag save(HolderLookup.Provider provider) {
        CompoundTag tag = new CompoundTag();
        tag.put("Main", writeList(main, provider));
        tag.putInt("MainSize", main.size());
        tag.put("Armor", writeList(armor, provider));
        tag.put("Offhand", offhand.saveOptional(provider));
        if (!travelersBackpack.isEmpty()) {
            tag.put("TravelersBackpack", travelersBackpack.save(provider));
        }
        if (!trinketsData.isEmpty()) {
            tag.put("Trinkets", writeList(trinketsData, provider));
            tag.putInt("TrinketsSize", trinketsData.size());
        }
        return tag;
    }

    public void load(HolderLookup.Provider provider, CompoundTag tag) {
        int savedMainSize = tag.contains("MainSize") ? tag.getInt("MainSize") : 36;
        main = new ArrayList<>(savedMainSize);
        for (int i = 0; i < savedMainSize; i++) {
            main.add(ItemStack.EMPTY);
        }
        readList(provider, tag.getList("Main", 10), main);
        readList(provider, tag.getList("Armor", 10), armor);
        offhand = tag.contains("Offhand") ? ItemStack.parseOptional(provider, tag.getCompound("Offhand")) : ItemStack.EMPTY;
        travelersBackpack = tag.contains("TravelersBackpack")
                ? ItemStack.parseOptional(provider, tag.getCompound("TravelersBackpack"))
                : ItemStack.EMPTY;

        int trinketsSize = tag.contains("TrinketsSize") ? tag.getInt("TrinketsSize") : 0;
        trinketsData = new ArrayList<>(trinketsSize);
        for (int i = 0; i < trinketsSize; i++) {
            trinketsData.add(ItemStack.EMPTY);
        }
        readList(provider, tag.getList("Trinkets", 10), trinketsData);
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

    private static ListTag writeList(List<ItemStack> list, HolderLookup.Provider provider) {
        ListTag listTag = new ListTag();
        for (int i = 0; i < list.size(); i++) {
            ItemStack stack = list.get(i);
            if (stack.isEmpty()) continue;
            CompoundTag entry = new CompoundTag();
            entry.putInt("Slot", i);
            stack.save(provider, entry);
            listTag.add(entry);
        }
        return listTag;
    }

    private static void readList(HolderLookup.Provider provider, ListTag listTag, List<ItemStack> target) {
        // Clear first: load() may run on an already-populated snapshot, and the list only has
        // entries for non-empty slots - without this, a slot emptied since the last save
        // would incorrectly keep its stale item.
        for (int i = 0; i < target.size(); i++) {
            target.set(i, ItemStack.EMPTY);
        }
        for (int i = 0; i < listTag.size(); i++) {
            CompoundTag entry = listTag.getCompound(i);
            int slot = entry.getInt("Slot");
            if (slot >= 0 && slot < target.size()) {
                target.set(slot, ItemStack.parseOptional(provider, entry));
            }
        }
    }
}
