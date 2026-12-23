package net.mcexpanded.fancytabsections;

import com.mojang.logging.LogUtils;
import net.mcexpanded.fancytabsections.Section.Section;
import net.mcexpanded.fancytabsections.Section.SectionColored;
import net.mcexpanded.fancytabsections.Section.StickySection;
import net.mcexpanded.fancytabsections.creativetab.BannerRenderer;
import net.mcexpanded.fancytabsections.creativetab.ExpandableSlot;
import net.mcexpanded.fancytabsections.mixin.CreativeModeTabAccessor;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackLinkedSet;
import net.minecraft.world.item.Items;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.client.CreativeModeTabSearchRegistry;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.event.DefaultDataComponentsBoundEvent;
import net.neoforged.neoforge.event.TagsUpdatedEvent;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.jetbrains.annotations.ApiStatus;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;

/**
 * Methods in this class might change name or be removed. It is highly recommended you do not call them.
 * You should only interact with FancyTabSections by using {@link FancyTabSections}
 *
 * @since 4.0
 */
@EventBusSubscriber(modid = FancyTabSections.MOD_ID)
@ApiStatus.Internal
@Mod(FancyTabSections.MOD_ID)
public class FTSInternal
{

    public FTSInternal(IEventBus modEventBus, ModContainer modContainer)
    {
        new FTSExampleMod(modEventBus);
        modContainer.registerConfig(ModConfig.Type.CLIENT, FTSConfig.SPEC);
    }

    /**
     * Client-Only class to handle sounds, preventing crashes from third parties who might call unsafe methods directly.
     *
     * @since 4.0
     */
    @Mod(value = FancyTabSections.MOD_ID, dist = Dist.CLIENT)
    public static class Client
    {
        public Client(ModContainer modContainer)
        {
            modContainer.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
        }

        public static void playSound(boolean b)
        {
            if (b)
                Minecraft.getInstance().getSoundManager().play(
                        SimpleSoundInstance.forUI(BuiltInRegistries.SOUND_EVENT.wrapAsHolder(SoundEvents.BAMBOO_WOOD_BUTTON_CLICK_ON), 1f, 1F));
            else
                Minecraft.getInstance().getSoundManager().play(
                        SimpleSoundInstance.forUI(BuiltInRegistries.SOUND_EVENT.wrapAsHolder(SoundEvents.BAMBOO_WOOD_BUTTON_CLICK_OFF), 1f, 1F));
        }

        /**
         * Plays the sound of an ExpandableSlot being expanded or closed
         *
         * @since 7.0
         */
        public static void playExpandableSlotSound(boolean expanded)
        {
            if (expanded)
                Minecraft.getInstance().getSoundManager().play(
                        SimpleSoundInstance.forUI(BuiltInRegistries.SOUND_EVENT.wrapAsHolder(SoundEvents.CHERRY_WOOD_BUTTON_CLICK_ON), 1f, 1F));
            else
                Minecraft.getInstance().getSoundManager().play(
                        SimpleSoundInstance.forUI(BuiltInRegistries.SOUND_EVENT.wrapAsHolder(SoundEvents.CHERRY_WOOD_BUTTON_CLICK_OFF), 1f, 1F));
        }

        /**
         * Reloads the items of the given CreativeModeTab, and the search tabs
         *
         * @since 7.0
         */
        static void refreshTab(Identifier tab)
        {
            Minecraft minecraft = Minecraft.getInstance();
            //run on the client thread
            if (!minecraft.isSameThread())
            {
                minecraft.execute(() -> refreshTab(tab));
                return;
            }

            if (minecraft.player == null) return;

            List<Section<?>> sections = FancyTabSections.REGISTERED_TABS.get(tab);
            if (sections == null) return;

            CreativeModeTab creativeTab = BuiltInRegistries.CREATIVE_MODE_TAB.getValue(tab);
            if (creativeTab == null) return;

            ClientPacketListener connection = minecraft.player.connection;
            RegistryAccess registryAccess = connection.registryAccess();

            synchronized (FancyTabSections.REGISTERED_TABS)
            {
                for (Section<?> section : sections)
                    reloadSection(section, registryAccess);
            }

            CreativeModeTab.ItemDisplayParameters parameters = new CreativeModeTab.ItemDisplayParameters(
                    connection.enabledFeatures(),
                    minecraft.player.canUseGameMasterBlocks() && minecraft.options.operatorItemsTab().get(),
                    registryAccess);

            creativeTab.buildContents(parameters);

            //rebuild search tabs
            for (CreativeModeTab searchTab : CreativeModeTabs.allTabs())
            {
                if (searchTab.hasSearchBar())
                {
                    searchTab.buildContents(parameters);
                    List<ItemStack> stacks = List.copyOf(searchTab.getDisplayItems());
                    connection.searchTrees().updateCreativeTooltips(registryAccess, stacks, CreativeModeTabSearchRegistry.getNameSearchKey(searchTab));
                    connection.searchTrees().updateCreativeTags(stacks, CreativeModeTabSearchRegistry.getTagSearchKey(searchTab));
                }
            }

            BannerRenderer.CURRENT_TAB = null;
        }
    }

    /**
     * Retrieves the items stored in the sections and applies them to the given CreativeModeTab
     *
     * @since 4.0
     */
    public static void applyItems(CreativeModeTab tab)
    {
        List<ItemStack> stacksToDisplay = new ArrayList<>();
        Set<ItemStack> stacksToSearch = ItemStackLinkedSet.createTypeAndComponentsSet();

        List<Section<?>> sections = FancyTabSections.getSections(tab);

        //if tab doesn't contain any sections, end pipeline
        if (sections.isEmpty()) return;

        for (Section<?> section : sections)
        {
            //add empty row for banner
            for (int i = 0; i < 9; i++)
                stacksToDisplay.add(ItemStack.EMPTY);

            //search includes collapsed sections
            for (ItemStack stack : section.items().getStacks())
                if (!stack.isEmpty())
                    stacksToSearch.add(stack.copyWithCount(1));

            //if section is collapsed, don't add items
            if (isCollapsed(section))
                continue;

            section.items().updateDisplayStacks();
            stacksToDisplay.addAll(section.items().getDisplayStacks());

            //add empty stacks to fill the entire row before next banner
            int usedInLastRow = stacksToDisplay.size() % 9;
            if (usedInLastRow != 0)
                for (int i = 0; i < 9 - usedInLastRow; i++)
                    stacksToDisplay.add(ItemStack.EMPTY);
        }

        //add items only visible in the search
        stacksToSearch.addAll(SEARCH_ONLY_ITEMS.getOrDefault(BuiltInRegistries.CREATIVE_MODE_TAB.getKey(tab), Set.of()));

        //set display items
        ((CreativeModeTabAccessor) tab).setDisplayItems(stacksToDisplay);

        //set searchable items set
        ((CreativeModeTabAccessor) tab).setDisplayItemsSearchTab(stacksToSearch);
    }

    /**
     * The features enabled in the current world, items from disabled ones are hidden
     *
     * @since 7.0
     */
    public static volatile FeatureFlagSet enabledFeatures = FeatureFlags.REGISTRY.allFlags();

    static final Map<Identifier, Section<?>> ORIGINAL_SECTIONS = new ConcurrentHashMap<>();
    static final Map<Identifier, Section<?>> OTHER_SECTIONS = new ConcurrentHashMap<>();
    static final Map<Identifier, Set<ItemStack>> SEARCH_ONLY_ITEMS = new ConcurrentHashMap<>();

    /**
     * Updates the sections with the original items of the tab, and the items added by other mods.
     * Must be called right after vanilla builds the contents of the tab
     *
     * @since 7.0
     */
    public static void updateExtraSections(Identifier rl, CreativeModeTab tab, Set<ItemStack> originalItems)
    {
        TabSettings settings = FancyTabSections.getTabSettings(rl);

        Section<?> originalSection = settings.originalSection;
        if (originalSection == null)
            originalSection = ORIGINAL_SECTIONS.computeIfAbsent(rl, o -> new SectionColored(o.withSuffix("/original"))
                    .setTitle(tab.getDisplayName())
                    .setBannerColor(0xFF6B6B6B));

        Section<?> otherSection = settings.otherSection;
        if (otherSection == null)
            otherSection = OTHER_SECTIONS.computeIfAbsent(rl, o -> new SectionColored(o.withSuffix("/other"))
                    .setTitle(Component.translatable("section.fancytabsections.other"))
                    .setBannerColor(0xFF6B6B6B));

        synchronized (FancyTabSections.REGISTERED_TABS)
        {
            //edits a copy, the current list might be rendering
            List<Section<?>> sections = new ArrayList<>(FancyTabSections.REGISTERED_TABS.get(rl));
            sections.remove(originalSection);
            sections.remove(otherSection);

            //items already in a section
            Set<ItemStack> sectionItems = ItemStackLinkedSet.createTypeAndComponentsSet();
            for (Section<?> section : sections)
                sectionItems.addAll(section.items().getStacks());

            //everything up to the last original item is original, the rest was added at the end by other mods
            List<ItemStack> displayItems = new ArrayList<>(tab.getDisplayItems());
            int originalEnd = 0;
            for (int i = 0; i < displayItems.size(); i++)
                if (originalItems.contains(displayItems.get(i)))
                    originalEnd = i + 1;

            List<ItemStack> original = new ArrayList<>(displayItems.subList(0, originalEnd));
            List<ItemStack> other = new ArrayList<>();
            if (settings.showOtherSection)
                for (ItemStack stack : displayItems.subList(originalEnd, displayItems.size()))
                    if (!sectionItems.contains(stack))
                        other.add(stack);

            //items only visible in the search
            Set<ItemStack> searchOnly = ItemStackLinkedSet.createTypeAndComponentsSet();
            for (ItemStack stack : tab.getSearchTabDisplayItems())
                if (!tab.getDisplayItems().contains(stack))
                    if (settings.showOtherSection || originalItems.contains(stack))
                        searchOnly.add(stack);
            SEARCH_ONLY_ITEMS.put(rl, searchOnly);

            setItems(originalSection, original);
            setItems(otherSection, other);

            if (!original.isEmpty())
                sections.addFirst(originalSection);
            if (!other.isEmpty())
                sections.addLast(otherSection);
            FancyTabSections.REGISTERED_TABS.put(rl, sections);
        }
    }

    static void setItems(Section<?> section, List<ItemStack> stacks)
    {
        section.items().conglomerate.clear();
        section.items().add(stacks);
        section.items().resolveStacks(null);
    }

    /**
     * Triggered on world join, and /reload.
     * Used to store full RegistryAccess, considering ResourceListeners do not have tags bound
     *
     * @since 4.0
     */
    @SubscribeEvent
    public static void tagsUpdatedEvent(TagsUpdatedEvent event)
    {
        registryAccess = event.getRegistries();
        if(!hasDataComponentsBound) return;
        refreshAllItems(event.getRegistries());
        BannerRenderer.CURRENT_TAB = null;
    }

    static volatile RegistryAccess registryAccess;
    /**
     * Only present in 26.2+, as the order these events are triggered changes only on client.
     */
    static volatile boolean hasDataComponentsBound = false;

    /**
     * Used as a work-around for refreshing section items on world join, and /reload
     * @since 4.0
     */
    @SubscribeEvent
    public static void componentsBoundEvent(DefaultDataComponentsBoundEvent event)
    {
        hasDataComponentsBound = true;
        RegistryAccess access = registryAccess;
        if(access == null) return;
        refreshAllItems(access);
        BannerRenderer.CURRENT_TAB = null;
        registryAccess = null;
    }

    /**
     * Refreshed all ConglomerateOfItems in registered sections
     *
     * @since 4.0
     */
    public static void refreshAllItems(RegistryAccess registryAccess)
    {
        //for each registered tab
        FancyTabSections.REGISTERED_TABS.forEach((rl, sections) ->
        {
            //for each section in that tab
            for (Section<?> section : sections)
                reloadSection(section, registryAccess);
        });
    }

    static void reloadSection(Section<?> section, RegistryAccess registryAccess)
    {
        //resolve stacks from conglomerate
        section.items().resolveStacks(registryAccess);

        try
        {
            section.onReload(registryAccess);
        }
        catch (Exception e)
        {
            LogUtils.getLogger().error("Failed to reload creative tab section {}", section.id(), e);
        }
    }

    /**
     * @return The ExpandableSlot in the given tab which the ItemStack instance is the icon or an expanded entry of, or null
     *
     * @since 7.0
     */
    public static ExpandableSlot getExpandableSlot(Identifier tab, ItemStack stack)
    {
        if (stack.isEmpty()) return null;

        synchronized (FancyTabSections.REGISTERED_TABS)
        {
            for (Section<?> section : FancyTabSections.REGISTERED_TABS.getOrDefault(tab, List.of()))
            {
                ExpandableSlot slot = section.items().getExpandableSlot(stack);
                if (slot != null) return slot;
            }
        }
        return null;
    }

    /**
     * Replaces the tooltip of expandable slots
     *
     * @since 7.0
     */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void itemTooltipEvent(ItemTooltipEvent event)
    {
        ExpandableSlot slot = getExpandableSlot(BannerRenderer.CURRENT_TAB, event.getItemStack());
        if (slot == null) return;
        if (!slot.isIcon(event.getItemStack())) return;

        String key = slot.expanded ? "gui.fancytabsections.expandable_slot.close" : "gui.fancytabsections.expandable_slot.expand";
        event.getToolTip().clear();
        event.getToolTip().add(slot.title());
        event.getToolTip().add(Component.translatable(key, slot.count()).withStyle(ChatFormatting.GRAY));
    }

    /**
     * @return The row number of the requested section, or the current row if its banner is stuck to the top.
     * -1 if section was not found in any registered tab
     * @since 4.0
     */
    public static int getRowForSection(Section<?> section)
    {
        int firstRow = getFirstRowForSection(section);
        if (firstRow == -1) return -1;

        int contentRows = isCollapsed(section) ? 0 : (section.items().getDisplayStacks().size() + 8) / 9;

        int sectionEnd = firstRow + contentRows;

        if (
                section instanceof StickySection sticky
                && sticky.isSticky()
                && BannerRenderer.CURRENT_ROW >= firstRow
                && BannerRenderer.CURRENT_ROW <= sectionEnd
        )
            return BannerRenderer.CURRENT_ROW;

        return firstRow;
    }

    /**
     * @return The row number of the requested section, even if its banner is stuck to the top.
     * -1 if section was not found in any registered tab
     * @since 7.0
     */
    public static int getFirstRowForSection(Section<?> section)
    {
        //current tab first, the same section can be in several tabs
        List<Section<?>> currentTab = FancyTabSections.REGISTERED_TABS.getOrDefault(BannerRenderer.CURRENT_TAB, List.of());
        if (currentTab.contains(section))
            return getFirstRowInList(currentTab, section);

        //for each list of sections in registered tabs
        for (List<Section<?>> list : FancyTabSections.REGISTERED_TABS.values())
            if (list.contains(section))
                return getFirstRowInList(list, section);
        return -1;
    }

    static int getFirstRowInList(List<Section<?>> list, Section<?> section)
    {
        int currentRow = 0;
        for (Section<?> sectionBeingChecked : list)
        {
            // if sectionBeingChecked is the section requested
            if (sectionBeingChecked == section)
                return currentRow;

            // Banner row
            currentRow++;

            // Content rows
            if (!isCollapsed(sectionBeingChecked))
                currentRow += (sectionBeingChecked.items().getDisplayStacks().size() + 8) / 9;
        }
        return -1;
    }


    /**
     * Contains a set of all collapsed sections
     *
     * @since 4.0
     */
    public static final Set<Section<?>> COLLAPSED = ConcurrentHashMap.newKeySet();

    /**
     * Contains all sections which already had their saved collapsed state loaded
     */
    static final Set<Section<?>> LOADED = Collections.synchronizedSet(Collections.newSetFromMap(new IdentityHashMap<>()));

    /**
     * Sets the section to the state saved by the player, or to its default if there is none
     */
    static void loadCollapsed(Section<?> section)
    {
        if (!FTSConfig.SPEC.isLoaded()) return;
        if (!section.collapsible()) return;
        if (!LOADED.add(section)) return;

        String id = section.id().toString();

        if (section.collapsedByDefault() || FTSConfig.COLLAPSED_SECTIONS.get().contains(id))
            COLLAPSED.add(section);

        if (FTSConfig.EXPANDED_SECTIONS.get().contains(id))
            COLLAPSED.removeIf(o -> o.equals(section));
    }

    /**
     * Saves the collapsed state of the given sections to the client config
     *
     * @since 7.0
     */
    public static void saveCollapsed(List<Section<?>> sections)
    {
        if (!FTSConfig.SPEC.isLoaded()) return;

        List<String> collapsed = new ArrayList<>(FTSConfig.COLLAPSED_SECTIONS.get());
        List<String> expanded = new ArrayList<>(FTSConfig.EXPANDED_SECTIONS.get());

        for (Section<?> section : sections)
        {
            String id = section.id().toString();
            collapsed.removeIf(o -> o.equals(id));
            expanded.removeIf(o -> o.equals(id));

            //only sections changed from their default are saved
            if (isCollapsed(section) && !section.collapsedByDefault())
                collapsed.add(id);
            if (!isCollapsed(section) && section.collapsedByDefault())
                expanded.add(id);
        }

        FTSConfig.COLLAPSED_SECTIONS.set(collapsed);
        FTSConfig.EXPANDED_SECTIONS.set(expanded);
        FTSConfig.SPEC.save();
    }

    /**
     * @return Whether the requested section is collapsed or not
     * @since 4.0
     */
    public static boolean isCollapsed(Section<?> section)
    {
        loadCollapsed(section);
        return COLLAPSED.stream().anyMatch(o -> o.equals(section));
    }

    /**
     * Toggles the collapse requested section
     *
     * @since 4.0
     */
    public static void toggle(Section<?> section)
    {
        if (!FTSInternal.isCollapsed(section))
            collapse(section, true);
        else
            expand(section, true);
    }

    /**
     * Collapses the requested tab
     *
     * @since 4.0
     */
    public static void collapse(Section<?> section, boolean playSound)
    {
        loadCollapsed(section);
        FTSInternal.COLLAPSED.add(section);

        if (FMLEnvironment.getDist().isClient() && playSound)
            Client.playSound(!FTSInternal.isCollapsed(section));
    }

    /**
     * Expands the requested tab
     *
     * @since 4.0
     */
    public static void expand(Section<?> section, boolean playSound)
    {
        loadCollapsed(section);
        FTSInternal.COLLAPSED.removeIf(o -> o.equals(section));

        if (FMLEnvironment.getDist().isClient() && playSound)
            Client.playSound(!FTSInternal.isCollapsed(section));
    }

    /**
     * @return Whether the given row is the first row of a section, referred to as the banner
     * @since 4.0
     */
    public static boolean isBannerRow(Identifier tab, int row)
    {
        List<Section<?>> sections = FancyTabSections.REGISTERED_TABS.get(tab);
        if (sections == null) return false;

        for (Section<?> section : sections)
        {
            if (getRowForSection(section) == row) return true;
        }
        return false;
    }

    public static Supplier<CreativeModeTab> registerTab(IEventBus bus, Identifier rl, Supplier<ItemStack> sup)
    {
        DeferredRegister<CreativeModeTab> deferredRegister =
                DeferredRegister.create(BuiltInRegistries.CREATIVE_MODE_TAB, rl.getNamespace());

        Supplier<CreativeModeTab> tab = deferredRegister.register(rl.getPath(), () -> CreativeModeTab.builder()
                .withTabsBefore(FancyTabSections.getTabSettings(rl).tabsBefore.toArray(new Identifier[0]))
                .withTabsAfter(FancyTabSections.getTabSettings(rl).tabsAfter.toArray(new Identifier[0]))
                .icon(sup)
                .title(Component.translatable("itemGroup." + rl.getNamespace() + "." + rl.getPath()))
                .displayItems((_, output) -> output.accept(Items.BARRIER))
                .build());

        deferredRegister.register(bus);
        return tab;
    }
}

