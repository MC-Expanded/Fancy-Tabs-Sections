package net.mcexpanded.fancytabsections.mixin.client;

import net.mcexpanded.fancytabsections.FTSInternal;
import net.mcexpanded.fancytabsections.creativetab.BannerRenderer;
import net.mcexpanded.fancytabsections.creativetab.ExpandableSlot;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractContainerScreen.class)
public abstract class AbstractContainerScreenMixin
{
    @Inject(method = "renderSlot", at = @At("HEAD"))
    private void fts$renderExpandedBackground(GuiGraphics graphics, Slot slot, CallbackInfo ci)
    {
        ExpandableSlot expandableSlot = FTSInternal.getExpandableSlot(BannerRenderer.CURRENT_TAB, slot.getItem());
        if (expandableSlot == null) return;
        if (!expandableSlot.expanded) return;

        //brighter on the slot which was clicked
        int color = expandableSlot.isIcon(slot.getItem()) ? 0x70FFFFFF : 0x38FFFFFF;
        graphics.fill(slot.x, slot.y, slot.x + 16, slot.y + 16, color);
    }

    @Inject(method = "renderSlot", at = @At("TAIL"))
    private void fts$renderExpandIcon(GuiGraphics graphics, Slot slot, CallbackInfo ci)
    {
        ExpandableSlot expandableSlot = FTSInternal.getExpandableSlot(BannerRenderer.CURRENT_TAB, slot.getItem());
        if (expandableSlot == null) return;
        if (!expandableSlot.isIcon(slot.getItem())) return;

        int x = slot.x + 9;
        int y = slot.y;

        //above the item
        graphics.pose().pushPose();
        graphics.pose().translate(0, 0, 300);

        //minus
        graphics.fill(x, y + 2, x + 7, y + 5, 0xFF000000);
        if (!expandableSlot.expanded)
            graphics.fill(x + 2, y, x + 5, y + 7, 0xFF000000);
        graphics.fill(x + 1, y + 3, x + 6, y + 4, 0xFFFFFFFF);

        //plus
        if (!expandableSlot.expanded)
            graphics.fill(x + 3, y + 1, x + 4, y + 6, 0xFFFFFFFF);

        graphics.pose().popPose();
    }
}
