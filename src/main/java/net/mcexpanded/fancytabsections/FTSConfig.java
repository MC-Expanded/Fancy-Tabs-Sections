package net.mcexpanded.fancytabsections;

import net.neoforged.neoforge.common.ModConfigSpec;

import java.util.List;

public class FTSConfig
{
    private static final ModConfigSpec.Builder BUILDER_CLIENT = new ModConfigSpec.Builder();

    //minigame & overlays positioning
    public static final ModConfigSpec.BooleanValue INDEX_EXPANDED = BUILDER_CLIENT
            .translation("fancytabsections.configuration.index_expanded")
            .define("index_expanded", true);

    //sections collapsed by the player
    public static final ModConfigSpec.ConfigValue<List<? extends String>> COLLAPSED_SECTIONS = BUILDER_CLIENT
            .translation("fancytabsections.configuration.collapsed_sections")
            .defineListAllowEmpty("collapsed_sections", List.of(), () -> "", o -> o instanceof String);

    //sections collapsed by default, but expanded by the player
    public static final ModConfigSpec.ConfigValue<List<? extends String>> EXPANDED_SECTIONS = BUILDER_CLIENT
            .translation("fancytabsections.configuration.expanded_sections")
            .defineListAllowEmpty("expanded_sections", List.of(), () -> "", o -> o instanceof String);

    static final ModConfigSpec SPEC = BUILDER_CLIENT.build();
}
