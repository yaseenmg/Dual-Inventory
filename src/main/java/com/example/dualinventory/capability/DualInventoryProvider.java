package com.example.dualinventory.capability;

import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ICapabilitySerializable;
import net.minecraftforge.common.util.LazyOptional;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

/**
 * Standard capability provider wiring: exposes one {@link DualInventoryData} instance
 * through the {@link CapabilityHandler#DUAL_INVENTORY} capability token, and handles its
 * own NBT (de)serialization so Forge saves/loads it automatically with the player entity.
 */
public class DualInventoryProvider implements ICapabilitySerializable<CompoundTag> {

    private final DualInventoryData data = new DualInventoryData();
    private final LazyOptional<DualInventoryData> optional = LazyOptional.of(() -> data);

    public DualInventoryData getData() {
        return data;
    }

    @Nonnull
    @Override
    public <T> LazyOptional<T> getCapability(@Nonnull Capability<T> cap, @Nullable Direction side) {
        return cap == CapabilityHandler.DUAL_INVENTORY ? optional.cast() : LazyOptional.empty();
    }

    @Override
    public CompoundTag serializeNBT(HolderLookup.Provider provider) {
        return data.save(provider);
    }

    @Override
    public void deserializeNBT(HolderLookup.Provider provider, CompoundTag tag) {
        data.load(provider, tag);
    }
}
