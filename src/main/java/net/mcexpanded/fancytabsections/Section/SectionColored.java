package net.mcexpanded.fancytabsections.Section;

import net.mcexpanded.fancytabsections.creativetab.ConglomerateOfItems;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.ApiStatus;

/**
 * @since 4.0
 */
public class SectionColored extends AbstractSectionWithTitle<SectionColored>
{
    int horizontalSize = 162;
    int verticalSize = 18;
    int offsetX = 0;
    int offsetY = 0;
    ConglomerateOfItems items = ConglomerateOfItems.create();
    public int bannerColor = 0xFF45BB77;
    public int bannerBorderColor = brighten(bannerColor, 0.2f);

    public SectionColored create(ResourceLocation id)
    {
        return new SectionColored(id);
    }

    public SectionColored(ResourceLocation id)
    {
        super(id);
    }

    public SectionColored(ResourceLocation id,
                          Component title,
                          int bannerColor,
                          int textColor,
                          int textOutline,
                          boolean textShadow,
                          boolean collapsible,
                          int horizontalSize,
                          int verticalSize,
                          ConglomerateOfItems items)
    {
        super(id);
        this.title = title;
        this.bannerColor = bannerColor;
        this.textColor = textColor;
        this.textOutline = textOutline;
        this.textShadow = textShadow;
        this.collapsible = collapsible;
        //sizes in any order, the biggest is the width
        this.verticalSize = Math.min(horizontalSize, verticalSize);
        this.horizontalSize = Math.max(horizontalSize, verticalSize);
        this.items = items;
    }

    /**
     * @since 1.0
     */
    public SectionColored(
            ResourceLocation id,
            Component title,
            int bannerColor,
            int textColor,
            boolean textShadow,
            boolean collapsible,
            ConglomerateOfItems items)
    {
        this(id, title, bannerColor, textColor, 0x00000000, textShadow, collapsible, 162, 18, items);
    }

    /**
     * @since 1.0
     */
    public SectionColored(ResourceLocation id, Component title, int bannerColor, int textColor, ConglomerateOfItems items)
    {
        this(id, title, bannerColor, textColor, true, true, items);
    }

    @ApiStatus.Internal
    private static int brighten(int argb, float amount)
    {
        int a = (argb >> 24) & 0xFF;
        int r = (argb >> 16) & 0xFF;
        int g = (argb >> 8) & 0xFF;
        int b = argb & 0xFF;
        r = (int) (r + (255 - r) * amount);
        g = (int) (g + (255 - g) * amount);
        b = (int) (b + (255 - b) * amount);
        return (a << 24) | (r << 16) | (g << 8) | b;
    }

    @Override
    @ApiStatus.Internal
    public void render(GuiGraphics guiGraphics, Font font, int topLeftX, int topLeftY)
    {
        int left = topLeftX + offsetX;
        int top = topLeftY + offsetY;
        int right = topLeftX + Math.min(offsetX + horizontalSize, 162 - offsetX);
        int bottom = topLeftY + Math.min(offsetY + verticalSize, 18 - offsetY);

        //render border
        guiGraphics.fill(left, top, right, bottom, bannerBorderColor);

        //render flat color background
        guiGraphics.fill(left + 1, top + 1, right - 1, bottom - 1, bannerColor);

        super.render(guiGraphics, font, topLeftX, topLeftY);
    }

    @Override
    public ResourceLocation id()
    {
        return id;
    }

    @Override
    public ConglomerateOfItems items()
    {
        return items;
    }

    public SectionColored setCollapsible(boolean collapsible)
    {
        this.collapsible = collapsible;
        return this;
    }

    public SectionColored setBannerColor(int bannerColor)
    {
        this.bannerColor = bannerColor;
        this.bannerBorderColor = brighten(bannerColor, 0.2f);
        return this;
    }

    public SectionColored setVerticalSize(int verticalSize)
    {
        this.verticalSize = verticalSize;
        return this;
    }

    public SectionColored setHorizontalSize(int horizontalSize)
    {
        this.horizontalSize = horizontalSize;
        return this;
    }

    public SectionColored setItems(ConglomerateOfItems items)
    {
        this.items = items;
        return this;
    }

    /**
     * @since 5.0
     */
    public SectionColored setBannerBorderColor(int bannerBorderColor)
    {
        this.bannerBorderColor = bannerBorderColor;
        return this;
    }

    /**
     * @since 5.0
     */
    public SectionColored setOffsetX(int offsetX)
    {
        this.offsetX = offsetX;
        return this;
    }

    /**
     * @since 5.0
     */
    public SectionColored setOffsetY(int offsety)
    {
        this.offsetY = offsety;
        return this;
    }

    /**
     * @since 5.0
     */
    public SectionColored setTextureInsideRow()
    {
        horizontalSize = 160;
        verticalSize = 16;
        offsetX = 1;
        offsetY = 1;
        return this;
    }
}