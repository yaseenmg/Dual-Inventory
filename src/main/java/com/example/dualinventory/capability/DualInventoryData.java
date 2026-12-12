package com.example.dualinventory.capability;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;

/** Holds the two saved inventories (A and B) plus which one is currently active. */
public class DualInventoryData {

    public enum Slot { A, B }

    private final InventorySnapshot slotA = new InventorySnapshot();
    private final InventorySnapshot slotB = new InventorySnapshot();
    private Slot active = Slot.A;

    public Slot getActive() { return active; }
    public void setActive(Slot active) { this.active = active; }
    public InventorySnapshot get(Slot slot) { return slot == Slot.A ? slotA : slotB; }
    public Slot other() { return active == Slot.A ? Slot.B : Slot.A; }

    public CompoundTag save(HolderLookup.Provider provider) {
        CompoundTag tag = new CompoundTag();
        tag.putString("Active", active.name());
        tag.put("SlotA", slotA.save(provider));
        tag.put("SlotB", slotB.save(provider));
        return tag;
    }

    public void load(HolderLookup.Provider provider, CompoundTag tag) {
        active = tag.contains("Active") && tag.getString("Active").equals("B") ? Slot.B : Slot.A;
        if (tag.contains("SlotA")) slotA.load(provider, tag.getCompound("SlotA"));
        if (tag.contains("SlotB")) slotB.load(provider, tag.getCompound("SlotB"));
    }
}
