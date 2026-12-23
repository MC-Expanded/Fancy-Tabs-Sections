package net.mcexpanded.fancytabsections.mixin.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.mcexpanded.fancytabsections.FTSInternal;
import net.mcexpanded.fancytabsections.FancyTabSections;
import net.mcexpanded.fancytabsections.Section.Section;
import net.mcexpanded.fancytabsections.creativetab.BannerRenderer;
import net.mcexpanded.fancytabsections.creativetab.ExpandableSlot;
import net.mcexpanded.fancytabsections.creativetab.IndexPanel;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Collection;
import java.util.List;
import java.util.Objects;

@Mixin(CreativeModeInventoryScreen.class)
public abstract class CreativeModeInventoryScreenMixin
{
    @Shadow
    private static CreativeModeTab selectedTab;

    @Shadow
    private float scrollOffs;

    @Shadow
    protected abstract void refreshCurrentTabContents(Collection<ItemStack> items);

    @WrapOperation(
            method = "renderTabButton",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/GuiGraphics;blit(Lnet/minecraft/resources/ResourceLocation;IIIIII)V"))
    private void fts$customTabTexture(GuiGraphics guiGraphics, ResourceLocation atlas, int x, int y, int u, int v, int width, int height, Operation<Void> original, @Local(argsOnly = true) CreativeModeTab tab)
    {
        ResourceLocation texture = FancyTabSections.getTabSettings(BuiltInRegistries.CREATIVE_MODE_TAB.getKey(tab)).texture;
        if (texture == null)
        {
            original.call(guiGraphics, atlas, x, y, u, v, width, height);
            return;
        }

        CreativeModeInventoryScreen self = (CreativeModeInventoryScreen) (Object) this;
        String row = self.getCurrentPage().isTop(tab) ? "top" : "bottom";
        String state = tab == selectedTab ? "selected" : "unselected";
        ResourceLocation rl = texture.withPath("textures/gui/sprites/" + texture.getPath() + "_" + row + "_" + state + ".png");
        guiGraphics.blit(rl, x, y, 0, 0, 26, 32, 26, 32);
    }

    //second blit is the scrollbar
    @WrapOperation(
            method = "renderBg",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/GuiGraphics;blit(Lnet/minecraft/resources/ResourceLocation;IIIIII)V",
                    ordinal = 1))
    private void fts$customScrollbarTexture(GuiGraphics guiGraphics, ResourceLocation atlas, int x, int y, int u, int v, int width, int height, Operation<Void> original)
    {
        ResourceLocation texture = FancyTabSections.getTabSettings(BuiltInRegistries.CREATIVE_MODE_TAB.getKey(selectedTab)).scrollbarTexture;
        if (texture == null)
        {
            original.call(guiGraphics, atlas, x, y, u, v, width, height);
            return;
        }

        ResourceLocation rl = texture.withPath("textures/gui/sprites/" + texture.getPath() + ".png");
        guiGraphics.blit(rl, x, y, 0, 0, 12, 15, 12, 15);
    }

    @Inject(method = "renderBg", at = @At("TAIL"))
    private void fts$renderBanners(GuiGraphics guiGraphics, float partialTick, int mouseX, int mouseY, CallbackInfo ci)
    {
        CreativeModeInventoryScreen self = (CreativeModeInventoryScreen) (Object) this;
        ResourceLocation tab = BuiltInRegistries.CREATIVE_MODE_TAB.getKey(selectedTab);

        if (!Objects.equals(BannerRenderer.CURRENT_TAB, tab))
        {
            BannerRenderer.CURRENT_TAB = tab;
            if (FancyTabSections.REGISTERED_TABS.containsKey(tab))
            {
                FTSInternal.applyItems(selectedTab);
                this.refreshCurrentTabContents(selectedTab.getDisplayItems());
            }
        }

        if (FancyTabSections.REGISTERED_TABS.containsKey(tab))
        {
            List<Section<?>> sections = FancyTabSections.REGISTERED_TABS.get(tab);

            BannerRenderer.render(self, guiGraphics, sections, mouseX, mouseY);

            float jumpTo = IndexPanel.tick();
            if (jumpTo >= 0f)
            {
                this.scrollOffs = jumpTo;
                self.getMenu().scrollTo(jumpTo);
            }
            List<Section<?>> indexSections = IndexPanel.getIndexSections(tab);
            if (IndexPanel.active(indexSections))
                IndexPanel.render(self, guiGraphics, indexSections, mouseX, mouseY);
        }
    }

    @Inject(method = "mouseClicked", at = @At("HEAD"), cancellable = true)
    private void fts$mouseClicked(double mouseX, double mouseY, int button, CallbackInfoReturnable<Boolean> cir)
    {
        if (button != 0) return;

        CreativeModeInventoryScreen self = (CreativeModeInventoryScreen) (Object) this;

        //only run for tabs registered in FTS
        ResourceLocation tab = BuiltInRegistries.CREATIVE_MODE_TAB.getKey(selectedTab);
        if (!FancyTabSections.REGISTERED_TABS.containsKey(tab)) return;

        List<Section<?>> sections = FancyTabSections.REGISTERED_TABS.get(tab);

        List<Section<?>> indexSections = IndexPanel.getIndexSections(tab);
        if (IndexPanel.active(indexSections) && IndexPanel.mouseClicked(self, indexSections, this.scrollOffs, mouseX, mouseY, button))
        {
            cir.setReturnValue(true);
            return;
        }

        if (BannerRenderer.isInBanner(self, mouseX, mouseY))
            if (!self.getMenu().getCarried().isEmpty())
            {
                self.getMenu().setCarried(ItemStack.EMPTY);
                cir.cancel();
                return;
            }

        if (!self.getMenu().getCarried().isEmpty()) return;

        for (Section<?> section : sections)
        {
            if (section.collapsible() && BannerRenderer.isInToggle(self, section, mouseX, mouseY))
            {
                //toggle all
                if (Screen.hasShiftDown())
                {
                    if (FTSInternal.isCollapsed(section))
                        sections.stream().filter(Section::collapsible).forEach(o -> FTSInternal.expand(o, o.equals(section)));
                    else
                        sections.stream().filter(Section::collapsible).forEach(o -> FTSInternal.collapse(o, o.equals(section)));

                    FTSInternal.saveCollapsed(sections.stream().filter(Section::collapsible).toList());
                }
                //toggle clicked
                else
                {
                    FTSInternal.toggle(section);
                    FTSInternal.saveCollapsed(List.of(section));
                }

                //refresh tab
                FTSInternal.applyItems(selectedTab);
                this.refreshCurrentTabContents(selectedTab.getDisplayItems());

                cir.setReturnValue(true);
                return;
            }
        }
    }

    @Inject(method = "slotClicked", at = @At("HEAD"), cancellable = true)
    private void fts$toggleExpandableSlot(Slot clickedSlot, int slotId, int buttonNum, ClickType clickType, CallbackInfo ci)
    {
        //only left clicks with nothing on the cursor
        if (clickedSlot == null) return;
        if (buttonNum != 0) return;
        if (clickType != ClickType.PICKUP) return;
        if (!((CreativeModeInventoryScreen) (Object) this).getMenu().getCarried().isEmpty()) return;

        ItemStack stack = clickedSlot.getItem();
        ExpandableSlot slot = FTSInternal.getExpandableSlot(BuiltInRegistries.CREATIVE_MODE_TAB.getKey(selectedTab), stack);
        if (slot == null) return;
        if (!slot.isIcon(stack)) return;

        slot.expanded = !slot.expanded;
        FTSInternal.Client.playExpandableSlotSound(slot.expanded);

        //refresh tab
        FTSInternal.applyItems(selectedTab);
        this.refreshCurrentTabContents(selectedTab.getDisplayItems());
        ci.cancel();
    }

    @ModifyArg(
            method = "renderLabels",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/GuiGraphics;drawString(Lnet/minecraft/client/gui/Font;Lnet/minecraft/network/chat/Component;IIIZ)I"),
            index = 2)
    private int fts$shiftTitleForIndexPanel(int x)
    {
        ResourceLocation tab = BuiltInRegistries.CREATIVE_MODE_TAB.getKey(selectedTab);
        return IndexPanel.active(IndexPanel.getIndexSections(tab)) ? IndexPanel.titleX() : x;
    }

    @Inject(method = "mouseScrolled", at = @At("HEAD"), cancellable = true)
    private void fts$indexPanelScroll(double mouseX, double mouseY, double delta, CallbackInfoReturnable<Boolean> cir)
    {
        ResourceLocation tab = BuiltInRegistries.CREATIVE_MODE_TAB.getKey(selectedTab);
        List<Section<?>> indexSections = IndexPanel.getIndexSections(tab);
        if (!IndexPanel.active(indexSections)) return;

        if (IndexPanel.mouseScrolled((CreativeModeInventoryScreen) (Object) this, indexSections, mouseX, mouseY, delta))
        {
            cir.setReturnValue(true);
        }
    }
}
