package com.example.dualinventory.mixin;

import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** Exposes the protected screen offsets so the label can be positioned like the original. */
@Mixin(AbstractContainerScreen.class)
public interface AbstractContainerScreenAccessor {

    @Accessor("leftPos")
    int dualinventory$getLeftPos();

    @Accessor("topPos")
    int dualinventory$getTopPos();
}
