package com.example.dualinventory.capability;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

/** Holds the two saved inventories (A and B) plus which one is currently active. */
public class DualInventoryData {

    public enum Slot {
        A, B;

        public static final Codec<Slot> CODEC =
                Codec.STRING.xmap(name -> name.equals("B") ? B : A, Enum::name);
    }

    /** Codec used by the persistent data attachment. */
    public static final Codec<DualInventoryData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            InventorySnapshot.CODEC.fieldOf("SlotA").orElseGet(InventorySnapshot::new)
                    .forGetter(d -> d.slotA),
            InventorySnapshot.CODEC.fieldOf("SlotB").orElseGet(InventorySnapshot::new)
                    .forGetter(d -> d.slotB),
            Slot.CODEC.fieldOf("Active").orElse(Slot.A)
                    .forGetter(DualInventoryData::getActive)
    ).apply(instance, DualInventoryData::new));

    private InventorySnapshot slotA = new InventorySnapshot();
    private InventorySnapshot slotB = new InventorySnapshot();
    private Slot active = Slot.A;

    public DualInventoryData() {}

    private DualInventoryData(InventorySnapshot slotA, InventorySnapshot slotB, Slot active) {
        this.slotA = slotA;
        this.slotB = slotB;
        this.active = active;
    }

    public Slot getActive() { return active; }
    public void setActive(Slot active) { this.active = active; }
    public InventorySnapshot get(Slot slot) { return slot == Slot.A ? slotA : slotB; }
    public Slot other() { return active == Slot.A ? Slot.B : Slot.A; }

    public void copyFrom(DualInventoryData other) {
        this.slotA.copyFrom(other.slotA);
        this.slotB.copyFrom(other.slotB);
        this.active = other.active;
    }
}
