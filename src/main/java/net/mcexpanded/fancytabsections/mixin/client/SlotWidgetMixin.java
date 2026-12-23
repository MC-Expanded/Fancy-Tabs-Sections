package net.mcexpanded.fancytabsections.mixin.client;

import net.mcexpanded.fancytabsections.FTSInternal;
import net.mcexpanded.fancytabsections.creativetab.BannerRenderer;
import net.mcexpanded.fancytabsections.creativetab.ExpandableSlot;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.inventory.SlotWidget;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SlotWidget.class)
public abstract class SlotWidgetMixin
{
    @Inject(method = "extractWidgetRenderState", at = @At("HEAD"))
    private void fts$renderExpandedBackground(GuiGraphicsExtractor graphics, CallbackInfo ci)
    {
        SlotWidget self = (SlotWidget) (Object) this;
        if (!self.slot().isActive()) return;

        ExpandableSlot slot = FTSInternal.getExpandableSlot(BannerRenderer.CURRENT_TAB, self.slot().getItem());
        if (slot == null) return;
        if (!slot.expanded) return;

        //brighter on the slot which was clicked
        int color = slot.isIcon(self.slot().getItem()) ? 0x70FFFFFF : 0x38FFFFFF;
        graphics.fill(self.getX() + 1, self.getY() + 1, self.getX() + 17, self.getY() + 17, color);
    }

    @Inject(method = "extractWidgetRenderState", at = @At("TAIL"))
    private void fts$renderExpandIcon(GuiGraphicsExtractor graphics, CallbackInfo ci)
    {
        SlotWidget self = (SlotWidget) (Object) this;
        if (!self.slot().isActive()) return;

        ExpandableSlot slot = FTSInternal.getExpandableSlot(BannerRenderer.CURRENT_TAB, self.slot().getItem());
        if (slot == null) return;
        if (!slot.isIcon(self.slot().getItem())) return;

        int x = self.getX() + 10;
        int y = self.getY() + 1;

        //minus
        graphics.fill(x, y + 2, x + 7, y + 5, 0xFF000000);
        if (!slot.expanded)
            graphics.fill(x + 2, y, x + 5, y + 7, 0xFF000000);
        graphics.fill(x + 1, y + 3, x + 6, y + 4, 0xFFFFFFFF);

        //plus
        if (!slot.expanded)
            graphics.fill(x + 3, y + 1, x + 4, y + 6, 0xFFFFFFFF);
    }
}
