package com.example.dualinventory.capability;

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
 * Inventory.items list, e.g. some backpack/expanded-hotbar mods, are fully supported), the
 * 4 armor slots, and the offhand slot.
 * <p>
 * Every vanilla member below is the exact SRG identifier, verified directly via `javap`
 * against the real client-1.20.1-47.4.10 SRG jar and Mojang's official mappings:
 *   Inventory.items   -> items
 *   Inventory.armor   -> armor
 *   Inventory.offhand -> offhand
 *   ItemStack.isEmpty()      -> isEmpty
 *   ItemStack.copy()         -> copy
 *   ItemStack.save(Tag)      -> save
 *   ItemStack.of(Tag) static -> of
 *   CompoundTag.put          -> put
 *   CompoundTag.putInt       -> putInt
 *   CompoundTag.getInt       -> getInt
 *   CompoundTag.getCompound  -> getCompound
 *   CompoundTag.getList      -> getList
 */
public class InventorySnapshot {

    public static final int ARMOR_SIZE = 4;

    /**
     * Not a fixed-size NonNullList anymore: sized dynamically to whatever the live
     * Inventory.items actually contains at capture time (see captureFrom). A plain
     * ArrayList is fine here since this is purely our own save/restore buffer, never
     * passed back into vanilla code expecting NonNullList's non-null guarantee.
     */
    public List<ItemStack> main = new ArrayList<>();

    public final NonNullList<ItemStack> armor = NonNullList.withSize(ARMOR_SIZE, ItemStack.EMPTY);
    public ItemStack offhand = ItemStack.EMPTY;

    /**
     * The worn Traveler's Backpack (with all its contents preserved in its own NBT), if that
     * mod is installed and the player was wearing one at capture time. Stays ItemStack.EMPTY
     * (and is simply ignored) when the mod isn't present.
     */
    public ItemStack travelersBackpack = ItemStack.EMPTY;

    /** Contents of every Curios slot, in slot order, if the Curios mod is installed. */
    public List<ItemStack> curiosData = new ArrayList<>();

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
     * Writes this snapshot's contents into the player's live vanilla inventory. Every live
     * main-inventory slot is explicitly written - either to the saved item, or to EMPTY if
     * this snapshot doesn't have data for that slot (e.g. a completely fresh/never-captured
     * snapshot, or a backpack mod added slots after this snapshot was last saved). This is
     * deliberate: a slot must never be left holding whatever was there before the swap.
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

    public CompoundTag save() {
        CompoundTag tag = new CompoundTag();
        tag.put("Main", writeList(main));
        tag.putInt("MainSize", main.size());
        tag.put("Armor", writeList(armor));
        tag.put("Offhand", offhand.save(new CompoundTag()));
        if (!travelersBackpack.isEmpty()) {
            tag.put("TravelersBackpack", travelersBackpack.save(new CompoundTag()));
        }
        if (!curiosData.isEmpty()) {
            tag.put("Curios", writeList(curiosData));
            tag.putInt("CuriosSize", curiosData.size());
        }
        return tag;
    }

    public void load(CompoundTag tag) {
        int savedMainSize = tag.contains("MainSize") ? tag.getInt("MainSize") : 36;
        main = new ArrayList<>(savedMainSize);
        for (int i = 0; i < savedMainSize; i++) {
            main.add(ItemStack.EMPTY);
        }
        readList(tag.getList("Main", 10), main);
        readList(tag.getList("Armor", 10), armor);
        offhand = tag.contains("Offhand") ? ItemStack.of(tag.getCompound("Offhand")) : ItemStack.EMPTY;
        travelersBackpack = tag.contains("TravelersBackpack")
                ? ItemStack.of(tag.getCompound("TravelersBackpack"))
                : ItemStack.EMPTY;

        int curiosSize = tag.contains("CuriosSize") ? tag.getInt("CuriosSize") : 0;
        curiosData = new ArrayList<>(curiosSize);
        for (int i = 0; i < curiosSize; i++) {
            curiosData.add(ItemStack.EMPTY);
        }
        readList(tag.getList("Curios", 10), curiosData);
    }

    private static ListTag writeList(List<ItemStack> list) {
        ListTag listTag = new ListTag();
        for (int i = 0; i < list.size(); i++) {
            ItemStack stack = list.get(i);
            if (stack.isEmpty()) continue;
            CompoundTag entry = new CompoundTag();
            entry.putInt("Slot", i);
            stack.save(entry);
            listTag.add(entry);
        }
        return listTag;
    }

    private static void readList(ListTag listTag, List<ItemStack> target) {
        // Clear first: load() may run on an already-populated snapshot (e.g. a capability
        // re-sync), and this list only contains entries for non-empty slots (see writeList) -
        // without this, a slot that became empty since the last save would incorrectly keep
        // its old, stale item instead of turning empty.
        for (int i = 0; i < target.size(); i++) {
            target.set(i, ItemStack.EMPTY);
        }
        for (int i = 0; i < listTag.size(); i++) {
            CompoundTag entry = listTag.getCompound(i);
            int slot = entry.getInt("Slot");
            if (slot >= 0 && slot < target.size()) {
                target.set(slot, ItemStack.of(entry));
            }
        }
    }
}

