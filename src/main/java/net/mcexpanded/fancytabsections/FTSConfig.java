package net.mcexpanded.fancytabsections;

import net.minecraftforge.common.ForgeConfigSpec;

import java.util.List;

public class FTSConfig
{
    private static final ForgeConfigSpec.Builder BUILDER_CLIENT = new ForgeConfigSpec.Builder();

    //minigame & overlays positioning
    public static final ForgeConfigSpec.BooleanValue INDEX_EXPANDED = BUILDER_CLIENT
            .translation("fancytabsections.configuration.index_expanded")
            .define("index_expanded", true);

    //sections collapsed by the player
    public static final ForgeConfigSpec.ConfigValue<List<? extends String>> COLLAPSED_SECTIONS = BUILDER_CLIENT
            .translation("fancytabsections.configuration.collapsed_sections")
            .defineListAllowEmpty("collapsed_sections", List.of(), o -> o instanceof String);

    //sections collapsed by default, but expanded by the player
    public static final ForgeConfigSpec.ConfigValue<List<? extends String>> EXPANDED_SECTIONS = BUILDER_CLIENT
            .translation("fancytabsections.configuration.expanded_sections")
            .defineListAllowEmpty("expanded_sections", List.of(), o -> o instanceof String);

    static final ForgeConfigSpec SPEC = BUILDER_CLIENT.build();
}
