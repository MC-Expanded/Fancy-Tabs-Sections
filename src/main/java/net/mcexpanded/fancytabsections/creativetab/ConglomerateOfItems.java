package net.mcexpanded.fancytabsections.creativetab;

import com.mojang.logging.LogUtils;
import net.mcexpanded.fancytabsections.FTSInternal;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.minecraftforge.registries.RegistryObject;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

/**
 * Stores several objects which represent ItemStacks in some way
 *
 * @since 2.0
 */
public class ConglomerateOfItems
{
    public final List<Object> conglomerate = new ArrayList<>();
    private volatile List<ItemStack> stacks = new ArrayList<>();
    private volatile List<ItemStack> displayStacks = new ArrayList<>();
    private volatile List<Object> resolved = new ArrayList<>();

    public static ConglomerateOfItems create()
    {
        return new ConglomerateOfItems();
    }

    /**
     * @return All the items, including the ones inside an ExpandableSlot
     *
     * @since 4.0
     */
    public List<ItemStack> getStacks()
    {
        return stacks;
    }

    /**
     * @return The items currently visible, where an ExpandableSlot only shows its items if expanded
     *
     * @since 7.0
     */
    public List<ItemStack> getDisplayStacks()
    {
        return displayStacks;
    }

    /**
     * @return The ExpandableSlot which the given ItemStack instance is the icon or an expanded entry of, or null
     *
     * @since 7.0
     */
    public ExpandableSlot getExpandableSlot(ItemStack stack)
    {
        for (Object o : resolved)
            if (o instanceof ExpandableSlot slot)
                if (slot.isIcon(stack) || slot.isExpandedEntry(stack))
                    return slot;
        return null;
    }

    /**
     * @since 4.0
     */
    public void resolveStacks(RegistryAccess registryAccess)
    {
        List<Object> resolved = new ArrayList<>();

        for (Object o : conglomerate)
        {
            //skips items which fail to load
            try
            {
                resolve(o, registryAccess, resolved);
            }
            catch (Exception e)
            {
                LogUtils.getLogger().error("Skipped an item of a creative tab section which failed to load", e);
            }
        }

        //all items, including the ones inside expandable slots
        List<ItemStack> stacks = new ArrayList<>();
        for (Object o : resolved)
        {
            if (o instanceof ExpandableSlot slot)
                stacks.addAll(slot.items.getStacks());
            if (o instanceof ItemStack stack)
                stacks.add(stack);
        }

        this.resolved = resolved;
        this.stacks = stacks;
        updateDisplayStacks();
    }

    private static void resolve(Object o, RegistryAccess registryAccess, List<Object> resolved)
    {
        if (o instanceof ExpandableSlot slot)
        {
            slot.resolveStacks(registryAccess);
            resolved.add(slot);
            return;
        }

        if (o instanceof ItemStack i)
        {
            resolved.add(i);
            return;
        }

        if (o instanceof Item i)
        {
            resolved.add(i.getDefaultInstance());
            return;
        }

        if (o instanceof RegistryObject<?> i)
        {
            if (i.get() instanceof Item item)
                resolved.add(item.getDefaultInstance());
            return;
        }

        if (o instanceof ItemLike i)
        {
            resolved.add(i.asItem().getDefaultInstance());
            return;
        }

//        if (o instanceof DeferredRegister.Items i)
//        {
//            resolved.addAll(i.getEntries().stream().map(
//                    holder -> holder.getDelegate().value().getDefaultInstance()).toList());
//        }

        if (o instanceof Supplier<?> supplier)
        {
            if (supplier.get() instanceof ItemStack is)
            {
                resolved.add(is);
            }
        }

        if (o instanceof List<?> list)
        {
            if (list.stream().allMatch(ItemStack.class::isInstance))
            {
                @SuppressWarnings("unchecked")
                List<ItemStack> itemStacks = (List<ItemStack>) list;
                resolved.addAll(itemStacks);
            }
        }

        if (o instanceof RegistryDependentEntry entry)
        {
            resolved.addAll(entry.add(registryAccess));
        }
    }

    /**
     * Updates the visible items, must be called after an ExpandableSlot is expanded or closed
     *
     * @since 7.0
     */
    public void updateDisplayStacks()
    {
        List<ItemStack> displayStacks = new ArrayList<>();
        for (Object o : resolved)
        {
            if (o instanceof ExpandableSlot slot)
                displayStacks.addAll(slot.getDisplayStacks());
            if (o instanceof ItemStack stack)
                displayStacks.add(stack);
        }
        //items from disabled experiments
        displayStacks.removeIf(o -> !o.isItemEnabled(FTSInternal.enabledFeatures));
        this.displayStacks = displayStacks;
    }

    /**
     * Add an Item to the conglomerate.
     * The item is later resolved into an ItemStack using {@link Item#getDefaultInstance()}}
     *
     * @since 2.0
     */
    public ConglomerateOfItems add(Item item)
    {
        conglomerate.add(item);
        return this;
    }

    /**
     * Add an ItemStack to the conglomerate.
     * The ItemStack is not resolved and is directly passed.
     *
     * @since 2.0
     */
    public ConglomerateOfItems add(ItemStack stack)
    {
        conglomerate.add(stack);
        return this;
    }

    /**
     * Add a {@link RegistryObject} to the conglomerate.
     * You may call this even before registration happens.
     * The RegistryObject is later resolved into an ItemStack using {@link RegistryObject#get()}
     *
     * @since 2.0
     */
    public ConglomerateOfItems add(RegistryObject<Item> registryObjectOfItem)
    {
        conglomerate.add(registryObjectOfItem);
        return this;
    }

    /**
     * Add a {@link ItemLike} to the conglomerate.
     * The ItemLike is later resolved into an ItemStack using {@link ItemLike#asItem()} and {@link Item#getDefaultInstance()}
     *
     * @since 2.0
     */
    public ConglomerateOfItems add(ItemLike itemLike)
    {
        conglomerate.add(itemLike);
        return this;
    }

//    /**
//     * Add a {@link DeferredRegister.Items} to the conglomerate.
//     * The DeferredRegister is later resolved, adding every entry as an Itemstack using {@link Item#getDefaultInstance()}
//     *
//     * @since 2.0
//     */
//    public ConglomerateOfItems add(DeferredRegister.Items deferredRegister)
//    {
//        conglomerate.add(deferredRegister);
//        return this;
//    }

    /**
     * Add a Supplier of ItemStack to the conglomerate.
     * The Supplier is later resolved, adding the ItemStack
     *
     * @since 2.0
     */
    public ConglomerateOfItems add(Supplier<ItemStack> itemStackSupplier)
    {
        conglomerate.add(itemStackSupplier);
        return this;
    }

    /**
     * Add a List of ItemStacks to the conglomerate.
     * @since 4.0
     */
    public ConglomerateOfItems add(List<ItemStack> listofStacks)
    {
        conglomerate.add(listofStacks);
        return this;
    }

    /**
     * Add a RegistryDependentEntry to the conglomerate.
     * This entry has {@link RegistryAccess}
     * The entry is later resolved, adding all the ItemStacks returned
     *
     * @since 4.0
     */
    public ConglomerateOfItems add(RegistryDependentEntry entry)
    {
        conglomerate.add(entry);
        return this;
    }

    /**
     * Add all the items of an item tag to the conglomerate.
     * If the tag doesn't exist or has no items, none are added
     *
     * @since 7.0
     */
    public ConglomerateOfItems addItemTag(TagKey<Item> tag)
    {
        return add((registry) ->
                registry.lookup(Registries.ITEM)
                        .map(lookup -> lookup.get(tag)
                                .map(named -> named.stream()
                                        .map(holder -> holder.value().getDefaultInstance()).toList()
                                ).orElse(List.of()))
                        .orElseGet(List::of));
    }

    /**
     * Add an ExpandableSlot to the conglomerate.
     * Shown as a single slot, which expands into all of its items when clicked
     *
     * @since 7.0
     */
    public ConglomerateOfItems add(ExpandableSlot slot)
    {
        conglomerate.add(slot);
        return this;
    }

    /**
     * @since 4.0
     */
    public interface RegistryDependentEntry
    {
        List<ItemStack> add(RegistryAccess registryAccess);
    }
}
