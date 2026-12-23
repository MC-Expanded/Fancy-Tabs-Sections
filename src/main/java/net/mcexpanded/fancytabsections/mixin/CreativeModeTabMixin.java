package net.mcexpanded.fancytabsections.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.mcexpanded.fancytabsections.FTSInternal;
import net.mcexpanded.fancytabsections.FancyTabSections;
import net.mcexpanded.fancytabsections.TabSettings;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackLinkedSet;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import java.util.Set;

@Mixin(CreativeModeTab.class)
public class CreativeModeTabMixin
{
    @Unique
    private Set<ItemStack> fts$originalItems = ItemStackLinkedSet.createTypeAndComponentsSet();

    @WrapMethod(method = "buildContents")
    private void fts$buildContents(CreativeModeTab.ItemDisplayParameters parameters, Operation<Void> original)
    {
        CreativeModeTab self = (CreativeModeTab) (Object) this;

        ResourceLocation rl = BuiltInRegistries.CREATIVE_MODE_TAB.getKey(self);

        if (!FancyTabSections.REGISTERED_TABS.containsKey(rl))
        {
            original.call(parameters);
            return;
        }

        //one thread at a time
        synchronized (this)
        {
            FTSInternal.enabledFeatures = parameters.enabledFeatures();
            fts$originalItems.clear();
            original.call(parameters);
            FTSInternal.updateExtraSections(rl, self, fts$originalItems);
            FTSInternal.applyItems(self);
        }
    }

    @ModifyArg(
            method = "buildContents",
            at = @At(value = "INVOKE",
                    target = "Lnet/neoforged/neoforge/event/EventHooks;onCreativeModeTabBuildContents(Lnet/minecraft/world/item/CreativeModeTab;Lnet/minecraft/resources/ResourceKey;Lnet/minecraft/world/item/CreativeModeTab$DisplayItemsGenerator;Lnet/minecraft/world/item/CreativeModeTab$ItemDisplayParameters;Lnet/minecraft/world/item/CreativeModeTab$Output;)V"),
            index = 2)
    private CreativeModeTab.DisplayItemsGenerator fts$changeGenerator(CreativeModeTab.DisplayItemsGenerator generator)
    {
        ResourceLocation rl = BuiltInRegistries.CREATIVE_MODE_TAB.getKey((CreativeModeTab) (Object) this);
        if (!FancyTabSections.REGISTERED_TABS.containsKey(rl)) return generator;

        //no original items, only the ones added by the event
        if (!FancyTabSections.getTabSettings(rl).keepOriginalItems) return (parameters, output) -> {};

        return (parameters, output) -> generator.accept(parameters, (stack, visibility) ->
        {
            fts$originalItems.add(stack);
            output.accept(stack, visibility);
        });
    }

    @ModifyReturnValue(method = "getBackgroundTexture", at = @At("RETURN"))
    private ResourceLocation fts$getBackgroundTexture(ResourceLocation original)
    {
        TabSettings settings = fts$getSettings();
        return settings.backgroundTexture == null ? original : settings.backgroundTexture;
    }

    @ModifyReturnValue(method = "getScrollerSprite", at = @At("RETURN"))
    private ResourceLocation fts$getScrollerSprite(ResourceLocation original)
    {
        TabSettings settings = fts$getSettings();
        return settings.scrollbarTexture == null ? original : settings.scrollbarTexture;
    }

    @ModifyReturnValue(method = "getLabelColor", at = @At("RETURN"))
    private int fts$getLabelColor(int original)
    {
        TabSettings settings = fts$getSettings();
        return settings.titleColor == null ? original : settings.titleColor;
    }

    @ModifyReturnValue(method = "showTitle", at = @At("RETURN"))
    private boolean fts$showTitle(boolean original)
    {
        return original && fts$getSettings().showTitle;
    }

    @ModifyReturnValue(method = "isAlignedRight", at = @At("RETURN"))
    private boolean fts$isAlignedRight(boolean original)
    {
        return original || fts$getSettings().alignedRight;
    }

    @Unique
    private TabSettings fts$getSettings()
    {
        return FancyTabSections.getTabSettings(BuiltInRegistries.CREATIVE_MODE_TAB.getKey((CreativeModeTab) (Object) this));
    }
}
