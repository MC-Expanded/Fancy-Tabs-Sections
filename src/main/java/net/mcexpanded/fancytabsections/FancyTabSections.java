package net.mcexpanded.fancytabsections;

import net.mcexpanded.fancytabsections.Section.Section;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.registries.RegistryObject;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

public class FancyTabSections
{
    public static final String MOD_ID = "fancytabsections";
    public static final Map<ResourceLocation, List<Section<?>>> REGISTERED_TABS = Collections.synchronizedMap(new HashMap<>());
    public static final Map<ResourceLocation, TabSettings> TAB_SETTINGS = Collections.synchronizedMap(new HashMap<>());

    /**
     * An example of an implementation can be found on FTSExampleMod.
     * Check the wiki or directly contact me on discord for any questions that the wiki could not answer.
     */
    public FancyTabSections()
    {
    }

    /**
     * Adds a new Section to the given CreativeModeTab Identifier
     *
     * @since 4.0
     */
    public static void addSection(ResourceLocation tab, Section section)
    {
        synchronized (REGISTERED_TABS)
        {
            REGISTERED_TABS.computeIfAbsent(tab, k -> new ArrayList<>()).add(section);
        }
    }

    /**
     * Adds a new Section to the given CreativeModeTab ResourceLocation, right before the target section.
     * If the target section is not found, it is added at the end
     *
     * @param target The ResourceLocation of the section to add it before
     *
     * @since 7.0
     */
    public static void addSectionBefore(ResourceLocation tab, ResourceLocation target, Section<?> section)
    {
        synchronized (REGISTERED_TABS)
        {
            List<Section<?>> sections = REGISTERED_TABS.computeIfAbsent(tab, k -> new ArrayList<>());
            int index = sections.size();
            for (int i = 0; i < sections.size(); i++)
                if (sections.get(i).id().equals(target))
                    index = i;
            sections.add(index, section);
        }
    }

    /**
     * Adds a new Section to the given CreativeModeTab ResourceLocation, right after the target section.
     * If the target section is not found, it is added at the end
     *
     * @param target The ResourceLocation of the section to add it after
     *
     * @since 7.0
     */
    public static void addSectionAfter(ResourceLocation tab, ResourceLocation target, Section<?> section)
    {
        synchronized (REGISTERED_TABS)
        {
            List<Section<?>> sections = REGISTERED_TABS.computeIfAbsent(tab, k -> new ArrayList<>());
            int index = sections.size();
            for (int i = 0; i < sections.size(); i++)
                if (sections.get(i).id().equals(target))
                    index = i + 1;
            sections.add(index, section);
        }
    }

    /**
     * @return The list of sections registered, or an empty list if none are found for the requested CreativeModeTab
     * @since 4.0
     */
    public static List<Section<?>> getSections(CreativeModeTab tab)
    {
        ResourceLocation rl = BuiltInRegistries.CREATIVE_MODE_TAB.getKey(tab);

        return FancyTabSections.REGISTERED_TABS.getOrDefault(rl, new ArrayList<>());
    }

    /**
     * Registers a CreativeModeTab for with the given ResourceLocation.
     * The title of the CreativeModeTab will be set as `itemGroup.[namespace].[path]`
     *
     * @param resourceLocation The ResourceLocation for the Tab
     * @param displayItem The ItemStack to be displayed on the "icon" of the tab
     *
     * @since 5.0
     */
    public static Supplier<CreativeModeTab> registerCreativeModeTab(IEventBus eventBus, ResourceLocation resourceLocation, Supplier<ItemStack> displayItem)
    {
        return FTSInternal.registerTab(eventBus, resourceLocation, displayItem);
    }

    /**
     * Registers a CreativeModeTab for with the given ResourceLocation.
     * The title of the CreativeModeTab will be set as `itemGroup.[namespace].[path]`
     *
     * @param resourceLocation The ResourceLocation for the Tab
     * @param displayItem The Item to be displayed on the "icon" of the tab
     *
     * @since 5.0
     */
    public static Supplier<CreativeModeTab> registerCreativeModeTab(IEventBus eventBus, ResourceLocation resourceLocation, Item displayItem)
    {
        return FTSInternal.registerTab(eventBus, resourceLocation, displayItem::getDefaultInstance);
    }

    /**
     * Registers a CreativeModeTab for with the given ResourceLocation.
     * The title of the CreativeModeTab will be set as `itemGroup.[namespace].[path]`
     *
     * @param resourceLocation The ResourceLocation for the Tab
     * @param displayItem The Item to be displayed on the "icon" of the tab
     *
     * @since 5.0
     */
    public static Supplier<CreativeModeTab> registerCreativeModeTab(IEventBus eventBus, ResourceLocation resourceLocation, RegistryObject<Item> displayItem)
    {
        return FTSInternal.registerTab(eventBus, resourceLocation, () -> displayItem.get().getDefaultInstance());
    }

    /**
     * Sets the TabSettings of the given CreativeModeTab ResourceLocation
     *
     * @since 7.0
     */
    public static void setTabSettings(ResourceLocation tab, TabSettings settings)
    {
        TAB_SETTINGS.put(tab, settings);
    }

    /**
     * @return The TabSettings of the given CreativeModeTab ResourceLocation, or the default settings if none were set
     * @since 7.0
     */
    public static TabSettings getTabSettings(ResourceLocation tab)
    {
        return TAB_SETTINGS.getOrDefault(tab, new TabSettings());
    }

    /**
     * Reloads the items of every section in the given tab, and updates the search.
     * Only needed when the items change while in a world, as they are already reloaded on world join and /reload.
     * Does nothing on the server, or if not in a world
     *
     * @since 7.0
     */
    public static void refreshTab(ResourceLocation tab)
    {
        if (FMLEnvironment.dist.isClient())
            FTSInternal.Client.refreshTab(tab);
    }

    /**
     * @return A registered section, or null if none were found
     * @since 4.0
     */
    public static Section<?> getSection(ResourceLocation id)
    {
        synchronized (REGISTERED_TABS)
        {
            for (List<Section<?>> entry : REGISTERED_TABS.values())
                if (entry != null)
                    for (Section<?> section : entry)
                        if (section.id().equals(id))
                            return section;
        }
        return null;
    }


















    /**
     * Kept for backwards compatibility, use the new {@link Section} method instead
     *
     * @since 1.0
     * @deprecated
     */
    @Deprecated(forRemoval = true)
    public static void addSection(ResourceLocation tab, net.mcexpanded.fancytabsections.creativetab.Section section)
    {
        synchronized (REGISTERED_TABS)
        {
            REGISTERED_TABS.computeIfAbsent(tab, k -> new ArrayList<>()).add((Section<?>) section);
        }
    }

    /**
     * Kept for backwards compatibility
     *
     * @since 1.0
     * @deprecated
     */
    @Deprecated(forRemoval = true)
    public static final Map<ResourceLocation, List<net.mcexpanded.fancytabsections.creativetab.Section>> SECTIONS_MAP = new HashMap();
    /**
     * Kept for backwards compatibility
     *
     * @since 1.0
     * @deprecated
     */
    @Deprecated(forRemoval = true)
    public static final Map<ResourceLocation, List<ItemStack>> ITEMS_MAP = new HashMap();
}
