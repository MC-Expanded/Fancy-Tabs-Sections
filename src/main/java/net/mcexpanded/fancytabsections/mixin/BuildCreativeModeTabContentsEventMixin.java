package net.mcexpanded.fancytabsections.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.mcexpanded.fancytabsections.FancyTabSections;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(BuildCreativeModeTabContentsEvent.class)
public abstract class BuildCreativeModeTabContentsEventMixin
{
    @WrapMethod(method = "insertAfter")
    private void fts$insertAfter(ItemStack existingEntry, ItemStack newEntry, CreativeModeTab.TabVisibility visibility, Operation<Void> original)
    {
        if (fts$isMissing(existingEntry, visibility))
            ((BuildCreativeModeTabContentsEvent) (Object) this).accept(newEntry, visibility);
        else
            original.call(existingEntry, newEntry, visibility);
    }

    @WrapMethod(method = "insertBefore")
    private void fts$insertBefore(ItemStack existingEntry, ItemStack newEntry, CreativeModeTab.TabVisibility visibility, Operation<Void> original)
    {
        if (fts$isMissing(existingEntry, visibility))
            ((BuildCreativeModeTabContentsEvent) (Object) this).accept(newEntry, visibility);
        else
            original.call(existingEntry, newEntry, visibility);
    }

    @Unique
    private boolean fts$isMissing(ItemStack existingEntry, CreativeModeTab.TabVisibility visibility)
    {
        BuildCreativeModeTabContentsEvent self = (BuildCreativeModeTabContentsEvent) (Object) this;

        //only run for tabs registered in FTS
        if (!FancyTabSections.REGISTERED_TABS.containsKey(BuiltInRegistries.CREATIVE_MODE_TAB.getKey(self.getTab()))) return false;

        if (visibility != CreativeModeTab.TabVisibility.SEARCH_TAB_ONLY && !self.getParentEntries().contains(existingEntry)) return true;
        return visibility != CreativeModeTab.TabVisibility.PARENT_TAB_ONLY && !self.getSearchEntries().contains(existingEntry);
    }
}
