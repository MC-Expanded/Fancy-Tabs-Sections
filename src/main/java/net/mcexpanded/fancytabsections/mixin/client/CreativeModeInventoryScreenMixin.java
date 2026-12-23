package net.mcexpanded.fancytabsections.mixin.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.mcexpanded.fancytabsections.FTSInternal;
import net.mcexpanded.fancytabsections.FancyTabSections;
import net.mcexpanded.fancytabsections.creativetab.BannerRenderer;
import net.mcexpanded.fancytabsections.Section.Section;
import net.mcexpanded.fancytabsections.creativetab.ExpandableSlot;
import net.mcexpanded.fancytabsections.creativetab.IndexPanel;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.ItemTabButton;
import net.minecraft.client.gui.components.WidgetSprites;
import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.client.gui.components.tabs.Tab;
import net.minecraft.client.gui.components.tabs.TabManager;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.inventory.ContainerInput;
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
            method = "init",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/components/ItemTabButton;builder(Lnet/minecraft/client/gui/components/tabs/TabManager;Lnet/minecraft/client/gui/components/tabs/Tab;Lnet/minecraft/client/gui/components/WidgetSprites;)Lnet/minecraft/client/gui/components/ItemTabButton$Builder;"))
    private ItemTabButton.Builder fts$customTabTexture(TabManager tabManager, Tab tab, WidgetSprites sprites, Operation<ItemTabButton.Builder> original, @Local CreativeModeTab creativeTab, @Local String row)
    {
        Identifier texture = FancyTabSections.getTabSettings(BuiltInRegistries.CREATIVE_MODE_TAB.getKey(creativeTab)).texture;
        if (texture == null) return original.call(tabManager, tab, sprites);

        //row is either top or bottom
        WidgetSprites customSprites = new WidgetSprites(
                texture.withSuffix("_" + row + "_unselected"),
                texture.withSuffix("_" + row + "_selected")
        );
        return original.call(tabManager, tab, customSprites);
    }

    @Inject(method = "extractBackground", at = @At("TAIL"))
    private void fts$renderBanners(GuiGraphicsExtractor graphics, CallbackInfo ci)
    {
        int mouseX = graphics.mouseX();
        int mouseY = graphics.mouseY();
        CreativeModeInventoryScreen self = (CreativeModeInventoryScreen) (Object) this;
        Identifier tab = BuiltInRegistries.CREATIVE_MODE_TAB.getKey(selectedTab);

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

            BannerRenderer.render(self, graphics, sections, mouseX, mouseY);

            float jumpTo = IndexPanel.tick();
            if (jumpTo >= 0f)
            {
                this.scrollOffs = jumpTo;
                self.getMenu().scrollTo(jumpTo);
            }
            List<Section<?>> indexSections = IndexPanel.getIndexSections(tab);
            if (IndexPanel.active(indexSections))
                IndexPanel.render(self, graphics, indexSections, mouseX, mouseY);
        }
    }

    @Inject(method = "mouseClicked", at = @At("HEAD"), cancellable = true)
    private void fts$mouseClicked(MouseButtonEvent event, boolean doubleClick, CallbackInfoReturnable<Boolean> cir)
    {
        if (!event.isLeftMouse()) return;

        CreativeModeInventoryScreen self = (CreativeModeInventoryScreen) (Object) this;

        //only run for tabs registered in FTS
        Identifier tab = BuiltInRegistries.CREATIVE_MODE_TAB.getKey(selectedTab);
        if (!FancyTabSections.REGISTERED_TABS.containsKey(tab)) return;

        List<Section<?>> sections = FancyTabSections.REGISTERED_TABS.get(tab);

        List<Section<?>> indexSections = IndexPanel.getIndexSections(tab);
        if (IndexPanel.active(indexSections) && IndexPanel.mouseClicked(self, indexSections, this.scrollOffs, event.x(), event.y(), event.button()))
        {
            cir.setReturnValue(true);
            return;
        }

        if (BannerRenderer.isInBanner(self, event.x(), event.y()))
            if (!self.getMenu().getCarried().isEmpty())
            {
                self.getMenu().setCarried(ItemStack.EMPTY);
                cir.cancel();
                return;
            }

        if (!self.getMenu().getCarried().isEmpty()) return;

        for (Section<?> section : sections)
        {
            if (section.collapsible() && BannerRenderer.isInToggle(self, section, event.x(), event.y()))
            {
                //toggle all
                if (Minecraft.getInstance().hasShiftDown())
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
    private void fts$toggleExpandableSlot(SlotWidget slotWidget, int slotId, int buttonNum, ContainerInput containerInput, CallbackInfo ci)
    {
        //only left clicks with nothing on the cursor
        if (slotWidget == null) return;
        if (buttonNum != 0) return;
        if (containerInput != ContainerInput.PICKUP) return;
        if (!((CreativeModeInventoryScreen) (Object) this).getMenu().getCarried().isEmpty()) return;

        ItemStack stack = slotWidget.slot().getItem();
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
            method = "extractLabels",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;text(Lnet/minecraft/client/gui/Font;Lnet/minecraft/network/chat/Component;IIIZ)V"),
            index = 2)
    private int fts$shiftTitleForIndexPanel(int x)
    {
        Identifier tab = BuiltInRegistries.CREATIVE_MODE_TAB.getKey(selectedTab);
        return IndexPanel.active(IndexPanel.getIndexSections(tab)) ? IndexPanel.titleX() : x;
    }

    @Inject(method = "mouseScrolled", at = @At("HEAD"), cancellable = true)
    private void fts$indexPanelScroll(double mouseX, double mouseY, double scrollX, double scrollY, CallbackInfoReturnable<Boolean> cir)
    {
        Identifier tab = BuiltInRegistries.CREATIVE_MODE_TAB.getKey(selectedTab);
        List<Section<?>> indexSections = IndexPanel.getIndexSections(tab);
        if (!IndexPanel.active(indexSections)) return;

        if (IndexPanel.mouseScrolled((CreativeModeInventoryScreen) (Object) this, indexSections, mouseX, mouseY, scrollY))
        {
            cir.setReturnValue(true);
        }
    }
}
