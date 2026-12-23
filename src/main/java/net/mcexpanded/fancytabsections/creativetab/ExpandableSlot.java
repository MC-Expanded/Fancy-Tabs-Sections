package net.mcexpanded.fancytabsections.creativetab;

import net.minecraft.core.RegistryAccess;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

/**
 * A single slot which expands into all the items of a {@link ConglomerateOfItems} when clicked.
 * If there is only one item, it is shown as a normal slot
 *
 * @since 7.0
 */
public class ExpandableSlot
{
    public final ConglomerateOfItems items;
    public boolean expanded = false;
    Component title = null;
    Supplier<ItemStack> iconSupplier = null;
    volatile ItemStack icon = ItemStack.EMPTY;
    volatile List<ItemStack> entries = List.of();

    public ExpandableSlot(ConglomerateOfItems items)
    {
        this.items = items;
    }

    /**
     * Sets the title shown on the tooltip. By default, the name of the icon is used
     *
     * @since 7.0
     */
    public ExpandableSlot setTitle(Component title)
    {
        this.title = title;
        return this;
    }

    /**
     * Sets the item shown on the slot. By default, the first item is used
     *
     * @since 7.0
     */
    public ExpandableSlot setIcon(Supplier<ItemStack> icon)
    {
        this.iconSupplier = icon;
        return this;
    }

    /**
     * @since 7.0
     */
    public Component title()
    {
        return title == null ? icon.getHoverName() : title;
    }

    /**
     * @return How many items this slot expands into
     *
     * @since 7.0
     */
    public int count()
    {
        return entries.size();
    }

    /**
     * @return Whether the given ItemStack is the one shown on the slot. Only the exact same instance matches
     *
     * @since 7.0
     */
    public boolean isIcon(ItemStack stack)
    {
        return stack == icon;
    }

    /**
     * @return Whether the given ItemStack is visible because this slot is expanded. Only the exact same instance matches
     *
     * @since 7.0
     */
    public boolean isExpandedEntry(ItemStack stack)
    {
        if (!expanded) return false;
        if (entries.size() < 2) return false;
        return entries.stream().anyMatch(o -> o == stack);
    }

    /**
     * @return The icon, followed by all the items if expanded
     *
     * @since 7.0
     */
    public List<ItemStack> getDisplayStacks()
    {
        List<ItemStack> entries = this.entries;
        if (entries.size() < 2) return entries;

        List<ItemStack> stacks = new ArrayList<>();
        stacks.add(icon);
        if (expanded)
            stacks.addAll(entries);
        return stacks;
    }

    /**
     * @since 7.0
     */
    public void resolveStacks(RegistryAccess registryAccess)
    {
        items.resolveStacks(registryAccess);

        //copies, only used by this slot
        List<ItemStack> entries = new ArrayList<>();
        for (ItemStack stack : items.getStacks())
            if (!stack.isEmpty())
                entries.add(stack.copy());

        ItemStack icon = null;
        if (iconSupplier != null)
            icon = iconSupplier.get();
        //first item if there is no icon
        if ((icon == null || icon.isEmpty()) && !entries.isEmpty())
            icon = entries.getFirst();
        if (icon == null)
            icon = ItemStack.EMPTY;

        this.icon = icon.copy();
        this.entries = entries;
    }
}
