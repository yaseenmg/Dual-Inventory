package com.example.dualinventory.mixin;

import com.example.dualinventory.client.ClientDualInventoryState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Draws the "[A]"/"[B]" label on the vanilla inventory screen. */
@Mixin(InventoryScreen.class)
public class InventoryScreenMixin {

    @Inject(method = "extractRenderState(Lnet/minecraft/client/gui/GuiGraphicsExtractor;IIF)V", at = @At("TAIL"))
    private void dualinventory$renderActiveSlotLabel(GuiGraphicsExtractor graphics, int mouseX, int mouseY,
                                                     float delta, CallbackInfo ci) {
        Minecraft client = Minecraft.getInstance();
        if (client.player == null) return;

        String label = "[" + ClientDualInventoryState.label() + "]";

        AbstractContainerScreenAccessor accessor = (AbstractContainerScreenAccessor) (Object) this;
        int x = accessor.dualinventory$getLeftPos() + 90;
        int y = accessor.dualinventory$getTopPos() + 6;

        graphics.text(client.font, label, x, y, 0x55FF55, false);
    }
}
