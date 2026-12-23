package net.mcexpanded.fancytabsections;

import net.minecraft.resources.Identifier;

/**
 * Holds all the settings related to an entire CreativeModeTab.
 * Apply them with {@link FancyTabSections#setTabSettings}
 *
 * @since 7.0
 */
public class TabSettings
{
    public boolean showIndex = true;
    public Identifier texture = null;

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
     * @param texture The Identifier of the sprites, without the suffixes
     *
     * @since 7.0
     */
    public TabSettings setTexture(Identifier texture)
    {
        this.texture = texture;
        return this;
    }
}
