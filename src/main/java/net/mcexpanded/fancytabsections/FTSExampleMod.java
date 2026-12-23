package net.mcexpanded.fancytabsections;

import net.mcexpanded.fancytabsections.Section.Section;
import net.mcexpanded.fancytabsections.Section.SectionAnimatedTextured;
import net.mcexpanded.fancytabsections.Section.SectionColored;
import net.mcexpanded.fancytabsections.Section.SectionTextured;
import net.mcexpanded.fancytabsections.creativetab.ConglomerateOfItems;
import net.mcexpanded.fancytabsections.creativetab.ExpandableSlot;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.BlockItemTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.loading.FMLLoader;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.jetbrains.annotations.ApiStatus;

import java.awt.Color;
import java.util.List;

/**
 * @since 1.0
 */
@ApiStatus.Internal
public class FTSExampleMod
{
    /**
     * Helper method for creation of Identifiers under the fancytabsections namespace
     *
     * @return A Identifier in the format fancytabsections:[path]
     */
    public static Identifier rl(String path)
    {
        return Identifier.fromNamespaceAndPath(FancyTabSections.MOD_ID, path);
    }

    /**
     * Example of an implementation of FancyTabSections
     */
    public FTSExampleMod(IEventBus modEventBus)
    {
        //prevents example mod from running in non-dev environment
        if (FMLLoader.getCurrent().isProduction()) return;

        //register a CreativeModeTab, either using FancyTabSection's helper, or doing our own setup as usual
        FancyTabSections.registerCreativeModeTab(modEventBus, rl("fancy_things"), Items.DIAMOND);
        //register a second CreativeModeTab
        FancyTabSections.registerCreativeModeTab(modEventBus, rl("dirty_tools"), Items.STONE_AXE);

        //set the settings of an entire CreativeModeTab
        FancyTabSections.setTabSettings(rl("fancy_things"),
                new TabSettings()
                        //custom texture for the button of the tab
                        //sprites must be placed at [namespace]:textures/gui/sprites/[path]_top_selected.png, _top_unselected, _bottom_selected and _bottom_unselected
                        .setTexture(rl("creative_tab/fancy_things"))
        );

        FancyTabSections.setTabSettings(rl("dirty_tools"),
                new TabSettings()
                        //hides the section index
                        .setShowIndex(false)
                        //color of the title of the tab - ARGB
                        .setTitleColor(0xFF7A5230)
                        //this tab always appears after "fancy_things"
                        .setTabsBefore(rl("fancy_things"))
        );

        //adds a section to a vanilla tab
        FancyTabSections.setTabSettings(Identifier.withDefaultNamespace("combat"),
                new TabSettings()
                        //keeps the vanilla items in a section at the top
                        .setKeepOriginalItems(true)
        );
        FancyTabSections.addSection(Identifier.withDefaultNamespace("combat"),
                new SectionColored(rl("more_combat"))
                        .add(FTSExampleModItems.MISSINGNO)
        );

        //items added with the event are shown in the "Other" section at the bottom
        modEventBus.addListener(BuildCreativeModeTabContentsEvent.class, event ->
        {
            if (event.getTabKey().identifier().equals(rl("dirty_tools")))
                event.accept(Items.STICK);
        });

        //register our custom items
        FTSExampleModItems.register(modEventBus);

        //this adds a solid coloured section to the CreativeModeTab registered under the ID "fancytabsections:dirty_tools"
        FancyTabSections.addSection(rl("dirty_tools"),
                //identifier of the section
                new SectionColored(rl("very_dirty_tools"))
                        //title to display in the "empty row" (banner) of the section
                        //by default the title will use the translation key `section.[namespace].[path]`, just as shown here
                        .setTitle(Component.translatable("section.fancytabsections.very_dirty_tools"))
                        //background color of the "empty row" - ARGB
                        .setBannerColor(0xFF1a1a2e)
                        //text color - ARGB
                        .setTextColor(0xFFBBAA66)
                        //text shadow
                        .setTextShadow(true)

                        //adds an item
                        .add(Items.BRUSH)
                        //adds a modded item, using the DeferredItem<Item>
                        .add(FTSExampleModItems.MISSINGNO)
                        //adds an ItemStack
                        .add(() ->
                        {
                            ItemStack exampleItemStack = Items.STONE_AXE.getDefaultInstance();
                            exampleItemStack.setDamageValue(20);
                            return exampleItemStack;
                        })
                        //adds a registry dependent item
                        .add((registry) ->
                        {
                            //in this example we use the registry to access the minecraft:pickaxes tag, and all items from it!
                            return registry.lookup(Registries.ITEM)
                                    .map(lookup -> lookup.get(ItemTags.PICKAXES)
                                            .map(named -> named.stream()
                                                    .map(holder -> holder.value().getDefaultInstance()).toList()
                                            ).orElse(List.of()))
                                    .orElseGet(List::of);
                        })
        );

        //this adds a second section to our dirty_tools CreativeModeTab, this time using a texture for the banner
        FancyTabSections.addSection(rl("dirty_tools"),
                //when using the default texture location, it must be placed at [namespace]:textures/gui/fancy_tab_section/[path].png
                new SectionTextured(rl("decently_dirty_tools"))
                        .setTextColor(0xFFFFFFFF)
                        .setTextOutline(0xFF555500)
                        .add(Items.IRON_SWORD)
                        .add(Items.STONE_SHOVEL)
                        .add(Items.STONE_HOE)
        );

        //a section with a banner that scrolls away with its items
        FancyTabSections.addSection(rl("dirty_tools"),
                new SectionColored(rl("not_sticky"))
                        .setSticky(false)
                        //sets the title from a String instead of a Component
                        .setTitle("Not Sticky")
                        .setBannerColor(0xff4a6b3a)

                        .addItemTag(ItemTags.AXES)
                        .addItemTag(ItemTags.SHOVELS)
                        .addItemTag(ItemTags.HOES)
        );

        //a section with a custom border, smaller banner and moved title
        FancyTabSections.addSection(rl("dirty_tools"),
                new SectionColored(rl("bordered"))
                        .setBannerColor(0xff3b2a1a)
                        //must be set after the banner color
                        .setBannerBorderColor(0xffffaa00)
                        //shrinks the banner by 4 pixels on the left and right, and 2 on the top and bottom
                        .setOffsetX(4)
                        .setOffsetY(2)
                        .setTitleOffset(20, 5)
                        .setCollapsible(false)

                        //exactly one full row of items
                        .add(Items.WOODEN_SWORD)
                        .add(Items.WOODEN_SHOVEL)
                        .add(Items.WOODEN_PICKAXE)
                        .add(Items.WOODEN_AXE)
                        .add(Items.WOODEN_HOE)
                        .add(Items.FLINT_AND_STEEL)
                        .add(Items.SHEARS)
                        .add(Items.FISHING_ROD)
                        .add(Items.BUCKET)
        );

        //a section which uses the texture of another section
        FancyTabSections.addSection(rl("dirty_tools"),
                new SectionTextured(rl("shared_texture"))
                        //placed at [namespace]:textures/gui/fancy_tab_section/[path].png
                        .setTexture(rl("dirt"))
                        //size and offset of the texture
                        .setHorizontalSize(160)
                        .setVerticalSize(16)
                        .setTextureOffset(1, 1)
                        //starts collapsed, until the player expands it
                        .setCollapsedByDefault(true)

                        //adds blocks
                        .add(Blocks.DIRT)
                        .add(Blocks.MUD)
                        .add(Blocks.CLAY)
        );

        //a section with the full path of the texture, and a title which moves
        FancyTabSections.addSection(rl("dirty_tools"),
                new SectionTextured(rl("raw_texture"))
                        .setTextureRaw(rl("textures/gui/fancy_tab_section/pretty_things.png"))
                        .setOnRenderConsumer((section) ->
                        {
                            //moves the title left and right
                            section.setTitleOffset(35 + (int) (Math.sin(System.currentTimeMillis() / 500d) * 20), 5);
                        })

                        //adds every item of a DeferredRegister
                        .add(FTSExampleModItems.ITEMS)
        );

        //an animated section, created with all the settings at once
        FancyTabSections.addSection(rl("dirty_tools"),
                SectionAnimatedTextured.of(
                                rl("fast_animation"),
                                Component.translatable("section.fancytabsections.fast_animation"),
                                18,
                                50,
                                0xFFFFFFFF,
                                true,
                                true,
                                //all the items of the section
                                ConglomerateOfItems.create()
                                        .add(Items.GOLDEN_SHOVEL)
                                        .add(Items.GOLDEN_PICKAXE)
                                        .add(() -> new ItemStack(Items.GOLD_NUGGET, 32))
                        )
                        .setTexture(rl("shiny_things"))
        );

        //a section which runs code every time it renders
        SectionColored clock = new SectionColored(rl("clock"));
        clock.setBannerColor(0xff2a4a6b)
                .setOnRender(() -> clock.setTitle("Seconds: " + System.currentTimeMillis() / 1000 % 60))
                .add(Items.CLOCK);
        FancyTabSections.addSection(rl("dirty_tools"), clock);

        //a section with our own implementation
        FancyTabSections.addSection(rl("dirty_tools"),
                new ExampleCustomSection(rl("custom"))
                        .add(Items.CRAFTING_TABLE)
                        .add(Items.ANVIL)
        );

        //a section added right after another one
        FancyTabSections.addSectionAfter(rl("dirty_tools"), rl("very_dirty_tools"),
                new SectionColored(rl("added_after"))
                        .add(Items.ARROW)
        );

        //a section with slots which expand into several items when clicked
        FancyTabSections.addSection(rl("dirty_tools"),
                new SectionColored(rl("expandable"))
                        .add(Items.STICK)
                        //shows the first item, and uses its name as the title
                        .add(new ExpandableSlot(
                                ConglomerateOfItems.create()
                                        .add(Items.COPPER_SWORD)
                                        .add(Items.COPPER_SHOVEL)
                                        .add(Items.COPPER_PICKAXE)
                                        .add(Items.COPPER_AXE)
                                        .add(Items.COPPER_HOE)))
                        //custom icon and title, with all items from the minecraft:wool tag
                        .add(new ExpandableSlot(
                                ConglomerateOfItems.create()
                                        .add((registry) -> registry.lookupOrThrow(Registries.ITEM)
                                                .get(ItemTags.WOOL)
                                                .map(named -> named.stream()
                                                        .map(holder -> holder.value().getDefaultInstance()).toList())
                                                .orElse(List.of())))
                                .setIcon(Items.SHEARS::getDefaultInstance)
                                .setTitle(Component.translatable("gui.fancytabsections.expandable_slot.wool")))
                        .add(Items.STRING)
        );

        //deprecated sections, only here to test backwards compatibility
        FancyTabSections.addSection(rl("dirty_tools"),
                new net.mcexpanded.fancytabsections.creativetab.SectionColored(
                        rl("deprecated_colored"),
                        Component.translatable("section.fancytabsections.deprecated_colored"),
                        0xff6b2a2a,
                        0xFFFFFFFF,
                        List.of(Items.STONE_SWORD, Items.STONE_PICKAXE))
        );
        FancyTabSections.addSection(rl("dirty_tools"),
                new net.mcexpanded.fancytabsections.creativetab.SectionTextured(
                        rl("deprecated_textured"),
                        Component.translatable("section.fancytabsections.deprecated_textured"),
                        rl("textures/gui/fancy_tab_section/decently_dirty_tools.png"),
                        0xFFFFFFFF,
                        List.of(Items.IRON_SHOVEL, Items.IRON_HOE))
        );

        //Add an animated banner section to our second creative mode tab "fancy_things"
        FancyTabSections.addSection(rl("fancy_things"),
                //when using the default texture location, it must be placed at [namespace]:textures/gui/fancy_tab_section/[path].png
                new SectionAnimatedTextured(rl("shiny_things"))
                        //defines how many frames our animation file has
                        .setFrames(18)
                        //defines the time each frame will stay on the screen for, in MS
                        .setFrameTimeInMS(200)
                        .setCollapsible(false)

                        //if the title should be rendered (you should still provide a title as it's used in the section index
                        .setRenderTitle(false)

                        //adds an item
                        .add(Items.ENCHANTED_GOLDEN_APPLE)
                        //adds a list of ItemStacks
                        .add((registry) ->
                        {
                            ItemStack is1 = Items.GOLD_BLOCK.getDefaultInstance();
                            ItemStack is2 = Items.GOLD_INGOT.getDefaultInstance();
                            ItemStack is3 = Items.GOLD_NUGGET.getDefaultInstance();
                            ItemStack is4 = Items.GOLDEN_CARROT.getDefaultInstance();
                            ItemStack is5 = Items.GOLDEN_APPLE.getDefaultInstance();

                            List<ItemStack> list = List.of(is1, is2, is3, is4, is5);

                            list.forEach(is -> is.enchant(registry.holderOrThrow(Enchantments.UNBREAKING), 3));

                            return list;
                        })
        );

        // This adds a new section to "fancy_things" consisting of a (hopefully) populated item tag, and one without any items
        FancyTabSections.addSection(rl("fancy_things"),
                new SectionTextured(rl("pretty_things"))
                        //makes the title centered on the banner
                        .setCentered(true)

                        //makes the banner not stick to the top when scrolling
                        //.setSticky(false)

                        //defines the texture size to be 160x16
                        //.setHorizontalSize(160)
                        //.setVerticalSize(16)
                        //offset by 1 pixel right and down, so it's centered on the banner still
                        //.setTextureOffset(1, 1)

                        //adds all items of this TagKey<Item>
                        .addItemTag(BlockItemTags.FLOWERS.item())
                        //if tag has no items, none are added
                        .addItemTag(TagKey.create(Registries.ITEM, rl("unavailable_item_tag")))
        );

        // This adds a forth section to "fancy_things"
        FancyTabSections.addSection(rl("fancy_things"),
                new SectionColored(rl("hotbar"))
                        .setTextColor(0xFFFF0000)
                        .setTextShadow(false)
                        .setTextOutline(0xFFFFFFFF)
                        .setBannerColor(0xffbf6a6a)
                        //makes the banner color appear "inside the row" rather than on top. Some people prefer this look
                        .setTextureInsideRow()

                        //add correct hotbar order
                        .add(Items.NETHERITE_SWORD)
                        .add(Items.NETHERITE_PICKAXE)
                        .add(Items.NETHERITE_SHOVEL)
                        .add(Items.NETHERITE_AXE)
                        .add(Items.AIR)
                        .add(Items.AIR)
                        .add(Items.AIR)
                        .add(() ->
                        {
                            ItemStack beef = Items.COBBLESTONE.getDefaultInstance();
                            beef.setCount(53);
                            return beef;
                        })
                        .add(() ->
                        {
                            ItemStack beef = Items.COOKED_BEEF.getDefaultInstance();
                            beef.setCount(27);
                            return beef;
                        })
        );

        //yet another section
        FancyTabSections.addSection(rl("fancy_things"),
                new SectionTextured(rl("dirt"))
                        //makes the texture appear "inside the row" rather than on top. Some people prefer this look
                        .setTextureInsideRow()

                        .add(Items.GRASS_BLOCK)
                        .add(Items.PODZOL)
                        .add(Items.MYCELIUM)
                        .add(Items.DIRT_PATH)
                        .add(Items.AIR)
                        .add(Items.DIRT)
                        .add(Items.COARSE_DIRT)
                        .add(Items.FARMLAND)
                        .add(Items.ROOTED_DIRT)
        );

        //and one more to test the scrolling
        FancyTabSections.addSection(rl("fancy_things"),
                new SectionColored(rl("stone"))
                        .setBannerColor(0xff845858)

                        .setCentered(true)
                        .setTextColor(0xffffffff)
                        .setTextOutline(0xff000000)
                        .setTextShadow(true)

                        .add(Items.STONE)
                        .add(Items.DEEPSLATE)
                        .add(Items.DRIPSTONE_BLOCK)
                        .add(Items.BLACKSTONE)
                        .add(Items.COBBLESTONE)
        );

        //one more...
        FancyTabSections.addSection(rl("fancy_things"),
                new SectionColored(rl("colors"))
                        .setOnRenderConsumer((section) ->
                        {
                            //sets the banner color to an RGB value based on the system time
                            section.setBannerColor(Color.HSBtoRGB((System.currentTimeMillis() % 5000L) / 5000f, 1f, 1f));
                        })

                        .setBannerColor(0xffbbddaa)
                        .setCentered(true)

                        .setTitle(Component.empty()
                                .append(Component.literal("C").withColor(0xFFff0000))
                                .append(Component.literal("O").withColor(0xFFffff00))
                                .append(Component.literal("L").withColor(0xFF00ff00))
                                .append(Component.literal("O").withColor(0xFF00ffff))
                                .append(Component.literal("R").withColor(0xFF0000ff))
                                .append(Component.literal("!").withColor(0xFFff00ff))
                        )
                        .setTextShadow(false)

                        .addItemTag(ItemTags.WOOL)
                        .addItemTag(ItemTags.WOOL_CARPETS)
                        .addItemTag(ItemTags.BANNERS)
                        .addItemTag(ItemTags.TERRACOTTA)
                        .addItemTag(ItemTags.CAULDRON_CAN_REMOVE_DYE)
        );

        // Yet another section to "fancy_things" consisting of a bunch of tags
        FancyTabSections.addSection(rl("fancy_things"),
                new SectionColored(rl("secret_things"))
                        //hides this section from the section index
                        .setShowInIndex(false)

                        .setTextOutline(0xff456456)
                        .addItemTag(ItemTags.LOGS)
                        .addItemTag(ItemTags.PLANKS)
                        .addItemTag(ItemTags.LEAVES)
                        .addItemTag(ItemTags.WOODEN_SLABS)
                        .addItemTag(ItemTags.WOODEN_STAIRS)
                        .addItemTag(ItemTags.WOODEN_FENCES)
                        .addItemTag(ItemTags.FENCE_GATES)
                        .addItemTag(ItemTags.WOODEN_DOORS)
                        .addItemTag(ItemTags.WOODEN_TRAPDOORS)
                        .addItemTag(ItemTags.WOODEN_PRESSURE_PLATES)
                        .addItemTag(ItemTags.WOODEN_BUTTONS)
        );

        //A section with no items
        FancyTabSections.addSection(rl("fancy_things"),
                new SectionColored(rl("empty"))
                        .setDisplayItem((registryAccess) ->
                        {
                            ItemStack barrier = Items.BARRIER.getDefaultInstance();

                            barrier.enchant(registryAccess.lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.MENDING), 1);
                            return barrier;
                        })
        );
    }

    /**
     * Example of our own Section, with only the required methods
     */
    public static class ExampleCustomSection implements Section<ExampleCustomSection>
    {
        Identifier id;
        ConglomerateOfItems items = ConglomerateOfItems.create();

        public ExampleCustomSection(Identifier id)
        {
            this.id = id;
        }

        @Override
        public Identifier id()
        {
            return id;
        }

        @Override
        public ConglomerateOfItems items()
        {
            return items;
        }

        @Override
        public void render(GuiGraphicsExtractor guiGraphics, Font font, int topLeftX, int topLeftY)
        {
            //left half
            guiGraphics.fill(topLeftX, topLeftY, topLeftX + 81, topLeftY + 18, 0xff553377);
            //right half
            guiGraphics.fill(topLeftX + 81, topLeftY, topLeftX + 162, topLeftY + 18, 0xff335577);
            //title
            guiGraphics.text(font, title(), topLeftX + 5, topLeftY + 5, 0xFFFFFFFF, true);
        }
    }

    /**
     * Example ModItems class
     */
    public interface FTSExampleModItems
    {
        DeferredRegister.Items ITEMS = DeferredRegister.createItems(FancyTabSections.MOD_ID);

        DeferredItem<Item> MISSINGNO = ITEMS.registerItem("missingno", Item::new);
        DeferredItem<Item> UNKNOWN = ITEMS.registerItem("unknown", Item::new);

        static void register(IEventBus eventBus)
        {
            ITEMS.register(eventBus);
        }
    }
}
