package com.example.dualinventory.capability;

import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.RegistryOps;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ICapabilitySerializable;
import net.minecraftforge.common.util.LazyOptional;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

/**
 * Standard capability provider wiring: exposes one {@link DualInventoryData} instance
 * through the {@link CapabilityHandler#DUAL_INVENTORY} capability token, and handles its
 * own NBT (de)serialization so Forge saves/loads it automatically with the player entity.
 * <p>
 * The data is serialized with its Codec under {@link RegistryOps} (1.20.5+ ItemStacks are
 * data components, some of which need registry access).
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
        RegistryOps<Tag> ops = RegistryOps.create(NbtOps.INSTANCE, provider);
        Tag encoded = DualInventoryData.MAP_CODEC.codec()
                .encodeStart(ops, data)
                .getOrThrow(message -> new IllegalStateException("Failed to save Dual Inventory data: " + message));
        return (CompoundTag) encoded;
    }

    @Override
    public void deserializeNBT(HolderLookup.Provider provider, CompoundTag tag) {
        RegistryOps<Tag> ops = RegistryOps.create(NbtOps.INSTANCE, provider);
        DualInventoryData loaded = DualInventoryData.MAP_CODEC.codec()
                .parse(ops, tag)
                .getOrThrow(message -> new IllegalStateException("Failed to load Dual Inventory data: " + message));
        data.copyFrom(loaded);
    }
}
