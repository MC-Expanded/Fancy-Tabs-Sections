package net.mcexpanded.fancytabsections;

import net.mcexpanded.fancytabsections.Section.Section;
import net.minecraft.resources.ResourceLocation;

import java.util.List;

/**
 * Holds all the settings related to an entire CreativeModeTab.
 * Apply them with {@link FancyTabSections#setTabSettings}
 *
 * @since 7.0
 */
public class TabSettings
{
    public boolean showIndex = true;
    public ResourceLocation indexTexture = ResourceLocation.fromNamespaceAndPath(FancyTabSections.MOD_ID, "index_panel");
    public int indexHighlightColor = 0x60FFFFFF;
    public int indexOutlineColor = 0xFFFFFFFF;
    public ResourceLocation texture = null;
    public ResourceLocation backgroundTexture = null;
    public ResourceLocation scrollbarTexture = null;
    public Integer titleColor = null;
    public boolean showTitle = true;
    public boolean alignedRight = false;
    public boolean keepOriginalItems = false;
    public Section<?> originalSection = null;
    public boolean showOtherSection = true;
    public Section<?> otherSection = null;
    public List<ResourceLocation> tabsBefore = List.of();
    public List<ResourceLocation> tabsAfter = List.of();

    /**
     * Whether the Section Index, and the button to expand it, are shown on this tab
     *
     * @since 7.0
     */
    public TabSettings setShowIndex(boolean showIndex)
    {
        this.showIndex = showIndex;
        return this;
    }

    /**
     * Sets a custom texture for the button of this tab.
     * Requires 4 sprites of 26x32, placed at [namespace]:textures/gui/sprites/
     * [path]_top_selected.png, [path]_top_unselected.png, [path]_bottom_selected.png and [path]_bottom_unselected.png
     *
     * @param texture The ResourceLocation of the sprites, without the suffixes
     *
     * @since 7.0
     */
    public TabSettings setTexture(ResourceLocation texture)
    {
        this.texture = texture;
        return this;
    }

    /**
     * Sets custom textures for the Section Index of this tab.
     * Requires 7 textures, placed in the folder [namespace]:textures/gui/[path]/
     * slot_border.png, slot_border_top.png, slot_border_bottom.png (24x24), scroll_up.png, scroll_down.png (24x8),
     * toggle_collapsed.png and toggle_expanded.png (8x8)
     *
     * @param indexTexture The ResourceLocation of the folder
     *
     * @since 7.0
     */
    public TabSettings setIndexTexture(ResourceLocation indexTexture)
    {
        this.indexTexture = indexTexture;
        return this;
    }

    /**
     * Sets the color drawn over the slot of the current section, on the Section Index - ARGB.
     * Should be partially transparent, so the slot is still visible
     *
     * @since 7.0
     */
    public TabSettings setIndexHighlightColor(int indexHighlightColor)
    {
        this.indexHighlightColor = indexHighlightColor;
        return this;
    }

    /**
     * Sets the color of the outline around the hovered slot, on the Section Index - ARGB
     *
     * @since 7.0
     */
    public TabSettings setIndexOutlineColor(int indexOutlineColor)
    {
        this.indexOutlineColor = indexOutlineColor;
        return this;
    }

    /**
     * Sets the background texture of this tab, a 256x256 image
     *
     * @param backgroundTexture The full path of the texture, such as [namespace]:textures/gui/my_background.png
     *
     * @since 7.0
     */
    public TabSettings setBackgroundTexture(ResourceLocation backgroundTexture)
    {
        this.backgroundTexture = backgroundTexture;
        return this;
    }

    /**
     * Sets the texture of the scrollbar of this tab.
     * Requires a sprite of 12x15, placed at [namespace]:textures/gui/sprites/[path].png
     *
     * @since 7.0
     */
    public TabSettings setScrollbarTexture(ResourceLocation scrollbarTexture)
    {
        this.scrollbarTexture = scrollbarTexture;
        return this;
    }

    /**
     * Sets the color of the title of this tab - ARGB
     *
     * @since 7.0
     */
    public TabSettings setTitleColor(int titleColor)
    {
        this.titleColor = titleColor;
        return this;
    }

    /**
     * Whether the title of this tab is shown
     *
     * @since 7.0
     */
    public TabSettings setShowTitle(boolean showTitle)
    {
        this.showTitle = showTitle;
        return this;
    }

    /**
     * Whether the button of this tab is on the right side
     *
     * @since 7.0
     */
    public TabSettings setAlignedRight(boolean alignedRight)
    {
        this.alignedRight = alignedRight;
        return this;
    }

    /**
     * Whether the items the tab already had are kept, in a new section at the top.
     * Useful when adding sections to vanilla tabs
     *
     * @since 7.0
     */
    public TabSettings setKeepOriginalItems(boolean keepOriginalItems)
    {
        this.keepOriginalItems = keepOriginalItems;
        return this;
    }

    /**
     * Sets a custom section to hold the original items of the tab. Any items already in the section are removed.
     * Only used with {@link #setKeepOriginalItems}
     *
     * @since 7.0
     */
    public TabSettings setOriginalSection(Section<?> originalSection)
    {
        this.originalSection = originalSection;
        return this;
    }

    /**
     * Whether items added by other mods with BuildCreativeModeTabContentsEvent are shown, in a new section at the bottom
     *
     * @since 7.0
     */
    public TabSettings setShowOtherSection(boolean showOtherSection)
    {
        this.showOtherSection = showOtherSection;
        return this;
    }

    /**
     * Sets a custom section to hold the items added by other mods. Any items already in the section are removed
     *
     * @since 7.0
     */
    public TabSettings setOtherSection(Section<?> otherSection)
    {
        this.otherSection = otherSection;
        return this;
    }

    /**
     * Sets which tabs appear before this one.
     * Only works on tabs registered with {@link FancyTabSections#registerCreativeModeTab}
     *
     * @since 7.0
     */
    public TabSettings setTabsBefore(ResourceLocation... tabsBefore)
    {
        this.tabsBefore = List.of(tabsBefore);
        return this;
    }

    /**
     * Sets which tabs appear after this one.
     * Only works on tabs registered with {@link FancyTabSections#registerCreativeModeTab}
     *
     * @since 7.0
     */
    public TabSettings setTabsAfter(ResourceLocation... tabsAfter)
    {
        this.tabsAfter = List.of(tabsAfter);
        return this;
    }
}
