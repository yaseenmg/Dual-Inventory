package com.example.dualinventory.capability;

import com.mojang.serialization.Codec;
import net.minecraft.nbt.CompoundTag;

/** Holds the two saved inventories (A and B) plus which one is currently active. */
public class DualInventoryData {

    public enum Slot { A, B }

    /** NBT-backed codec used by the persistent data attachment. */
    public static final Codec<DualInventoryData> CODEC =
            CompoundTag.CODEC.xmap(DualInventoryData::fromNbt, DualInventoryData::toNbt);

    private final InventorySnapshot slotA = new InventorySnapshot();
    private final InventorySnapshot slotB = new InventorySnapshot();
    private Slot active = Slot.A;

    public Slot getActive() { return active; }
    public void setActive(Slot active) { this.active = active; }
    public InventorySnapshot get(Slot slot) { return slot == Slot.A ? slotA : slotB; }
    public Slot other() { return active == Slot.A ? Slot.B : Slot.A; }

    public CompoundTag save() {
        CompoundTag tag = new CompoundTag();
        tag.putString("Active", active.name());
        tag.put("SlotA", slotA.save());
        tag.put("SlotB", slotB.save());
        return tag;
    }

    public void load(CompoundTag tag) {
        active = tag.contains("Active") && tag.getString("Active").equals("B") ? Slot.B : Slot.A;
        if (tag.contains("SlotA")) slotA.load(tag.getCompound("SlotA"));
        if (tag.contains("SlotB")) slotB.load(tag.getCompound("SlotB"));
    }

    public static DualInventoryData fromNbt(CompoundTag tag) {
        DualInventoryData data = new DualInventoryData();
        data.load(tag);
        return data;
    }

    public CompoundTag toNbt() {
        return save();
    }

    public void copyFrom(DualInventoryData other) {
        load(other.save());
    }
}
