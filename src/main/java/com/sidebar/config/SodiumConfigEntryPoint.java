package com.sidebar.config;

import com.sidebar.SidebarMod;
import net.caffeinemc.mods.sodium.api.config.ConfigEntryPoint;
import net.caffeinemc.mods.sodium.api.config.structure.ConfigBuilder;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

/**
 * Registers Scoreboard Scale options in Options > Video Settings via Reese's Sodium Options / Sodium Config API.
 */
public final class SodiumConfigEntryPoint implements ConfigEntryPoint {
    @Override
    public void registerConfigLate(ConfigBuilder builder) {
        builder.registerOwnModOptions()
                .setName("Scoreboard Scale")
                .setIcon(Identifier.fromNamespaceAndPath(SidebarMod.MOD_ID, "icon.png"))
                .addPage(builder.createOptionPage()
                        .setName(Component.translatable("scoreboard-scale.options.page"))
                        .addOptionGroup(builder.createOptionGroup()
                                .addOption(builder.createIntegerOption(optionId("scale"))
                                        .setName(Component.translatable("scoreboard-scale.options.scale.name"))
                                        .setTooltip(Component.translatable("scoreboard-scale.options.scale.tooltip"))
                                        .setRange(SidebarConfig.MIN_SCALE, SidebarConfig.MAX_SCALE, 1)
                                        .setValueFormatter(value -> Component.literal(value + "%"))
                                        .setDefaultValue(SidebarConfig.DEFAULT_SCALE)
                                        .setBinding(SidebarConfig::setScalePercent, SidebarConfig::scalePercent)
                                        .setStorageHandler(SidebarConfig::save))
                                .addOption(builder.createBooleanOption(optionId("hide_score_numbers"))
                                        .setName(Component.translatable("scoreboard-scale.options.hide_score_numbers.name"))
                                        .setTooltip(Component.translatable("scoreboard-scale.options.hide_score_numbers.tooltip"))
                                        .setDefaultValue(SidebarConfig.DEFAULT_HIDE_SCORE_NUMBERS)
                                        .setBinding(SidebarConfig::setHideScoreNumbers, SidebarConfig::hideScoreNumbers)
                                        .setStorageHandler(SidebarConfig::save))));
    }

    private static Identifier optionId(String path) {
        return Identifier.fromNamespaceAndPath(SidebarMod.MOD_ID, path);
    }
}
