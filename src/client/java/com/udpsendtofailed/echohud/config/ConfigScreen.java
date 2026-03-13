package com.udpsendtofailed.echohud.config;

import com.udpsendtofailed.echohud.EchoHudConfig;
import com.udpsendtofailed.echohud.IndicatorStyle;
import me.shedaniel.clothconfig2.api.ConfigBuilder;
import me.shedaniel.clothconfig2.api.ConfigCategory;
import me.shedaniel.clothconfig2.api.ConfigEntryBuilder;
import me.shedaniel.clothconfig2.impl.builders.SubCategoryBuilder;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public final class ConfigScreen {

    private ConfigScreen() {}

    public static Screen create(Screen parent) {
        ConfigBuilder builder = ConfigBuilder.create()
                .setParentScreen(parent)
                .setTitle(Text.translatable("echohud.config.title"))
                .setDoesConfirmSave(false)
                .setTransparentBackground(true);

        ConfigEntryBuilder e = builder.entryBuilder();

        // ═══════════════ HUD ═══════════════
        ConfigCategory hud = builder.getOrCreateCategory(
                Text.translatable("echohud.config.cat.hud"));

        // — General —
        SubCategoryBuilder general = e.startSubCategory(
                Text.translatable("echohud.config.sub.general"));

        general.add(e.startBooleanToggle(
                        Text.translatable("echohud.config.enabled"), EchoHudConfig.enabled)
                .setDefaultValue(true)
                .setTooltip(Text.translatable("echohud.config.enabled.tooltip"))
                .setSaveConsumer(v -> EchoHudConfig.enabled = v)
                .build());

        general.add(e.startFloatField(
                        Text.translatable("echohud.config.ringRadius"), EchoHudConfig.ringRadius)
                .setDefaultValue(65f)
                .setMin(30f).setMax(200f)
                .setTooltip(Text.translatable("echohud.config.ringRadius.tooltip"))
                .setSaveConsumer(v -> EchoHudConfig.ringRadius = v)
                .build());

        general.add(e.startFloatField(
                        Text.translatable("echohud.config.hudOpacity"), EchoHudConfig.hudOpacity)
                .setDefaultValue(0.85f)
                .setMin(0.1f).setMax(1f)
                .setTooltip(Text.translatable("echohud.config.hudOpacity.tooltip"))
                .setSaveConsumer(v -> EchoHudConfig.hudOpacity = v)
                .build());

        general.add(e.startIntSlider(
                        Text.translatable("echohud.config.lifetime"),
                        EchoHudConfig.indicatorLifetimeTicks, 10, 100)
                .setDefaultValue(40)
                .setTooltip(Text.translatable("echohud.config.lifetime.tooltip"))
                .setSaveConsumer(v -> EchoHudConfig.indicatorLifetimeTicks = v)
                .build());

        general.add(e.startIntSlider(
                        Text.translatable("echohud.config.maxIndicators"),
                        EchoHudConfig.maxIndicators, 4, 40)
                .setDefaultValue(20)
                .setTooltip(Text.translatable("echohud.config.maxIndicators.tooltip"))
                .setSaveConsumer(v -> EchoHudConfig.maxIndicators = v)
                .build());

        hud.addEntry(general.setExpanded(true).build());

        // — Indicator Style —
        SubCategoryBuilder style = e.startSubCategory(
                Text.translatable("echohud.config.sub.style"));

        style.add(e.startEnumSelector(
                        Text.translatable("echohud.config.indicatorStyle"),
                        IndicatorStyle.class,
                        EchoHudConfig.indicatorStyle)
                .setDefaultValue(IndicatorStyle.ARROW)
                .setTooltip(Text.translatable("echohud.config.indicatorStyle.tooltip"))
                .setEnumNameProvider(v -> Text.translatable("echohud.config.style." + v.name().toLowerCase()))
                .setSaveConsumer(v -> EchoHudConfig.indicatorStyle = v)
                .build());

        style.add(e.startFloatField(
                        Text.translatable("echohud.config.indicatorSize"), EchoHudConfig.indicatorSize)
                .setDefaultValue(1.0f)
                .setMin(0.5f).setMax(3.0f)
                .setTooltip(Text.translatable("echohud.config.indicatorSize.tooltip"))
                .setSaveConsumer(v -> EchoHudConfig.indicatorSize = v)
                .build());

        hud.addEntry(style.setExpanded(true).build());

        // — Effects —
        SubCategoryBuilder effects = e.startSubCategory(
                Text.translatable("echohud.config.sub.effects"));

        effects.add(e.startFloatField(
                        Text.translatable("echohud.config.glowIntensity"), EchoHudConfig.glowIntensity)
                .setDefaultValue(0.5f)
                .setMin(0f).setMax(1f)
                .setTooltip(Text.translatable("echohud.config.glowIntensity.tooltip"))
                .setSaveConsumer(v -> EchoHudConfig.glowIntensity = v)
                .build());

        effects.add(e.startBooleanToggle(
                        Text.translatable("echohud.config.pulseAnimation"), EchoHudConfig.pulseAnimation)
                .setDefaultValue(true)
                .setTooltip(Text.translatable("echohud.config.pulseAnimation.tooltip"))
                .setSaveConsumer(v -> EchoHudConfig.pulseAnimation = v)
                .build());

        effects.add(e.startIntSlider(
                        Text.translatable("echohud.config.trailLength"),
                        EchoHudConfig.trailLength, 0, 8)
                .setDefaultValue(3)
                .setTooltip(Text.translatable("echohud.config.trailLength.tooltip"))
                .setSaveConsumer(v -> EchoHudConfig.trailLength = v)
                .build());

        hud.addEntry(effects.setExpanded(true).build());

        // ═══════════════ Sound Filters ═══════════════
        ConfigCategory filters = builder.getOrCreateCategory(
                Text.translatable("echohud.config.cat.filters"));

        // — Range —
        SubCategoryBuilder range = e.startSubCategory(
                Text.translatable("echohud.config.sub.range"));

        range.add(e.startFloatField(
                        Text.translatable("echohud.config.minDistance"), EchoHudConfig.minSoundDistance)
                .setDefaultValue(1.5f)
                .setMin(0f).setMax(10f)
                .setTooltip(Text.translatable("echohud.config.minDistance.tooltip"))
                .setSaveConsumer(v -> EchoHudConfig.minSoundDistance = v)
                .build());

        range.add(e.startFloatField(
                        Text.translatable("echohud.config.maxDistance"), EchoHudConfig.maxSoundDistance)
                .setDefaultValue(32f)
                .setMin(8f).setMax(64f)
                .setTooltip(Text.translatable("echohud.config.maxDistance.tooltip"))
                .setSaveConsumer(v -> EchoHudConfig.maxSoundDistance = v)
                .build());

        filters.addEntry(range.setExpanded(true).build());

        // — Categories —
        SubCategoryBuilder categories = e.startSubCategory(
                Text.translatable("echohud.config.sub.categories"));

        categories.add(e.startBooleanToggle(
                        Text.translatable("echohud.config.showHostile"), EchoHudConfig.showHostile)
                .setDefaultValue(true)
                .setSaveConsumer(v -> EchoHudConfig.showHostile = v)
                .build());

        categories.add(e.startBooleanToggle(
                        Text.translatable("echohud.config.showPassive"), EchoHudConfig.showPassive)
                .setDefaultValue(true)
                .setSaveConsumer(v -> EchoHudConfig.showPassive = v)
                .build());

        categories.add(e.startBooleanToggle(
                        Text.translatable("echohud.config.showPlayers"), EchoHudConfig.showPlayers)
                .setDefaultValue(true)
                .setSaveConsumer(v -> EchoHudConfig.showPlayers = v)
                .build());

        categories.add(e.startBooleanToggle(
                        Text.translatable("echohud.config.showBlocks"), EchoHudConfig.showBlocks)
                .setDefaultValue(true)
                .setSaveConsumer(v -> EchoHudConfig.showBlocks = v)
                .build());

        categories.add(e.startBooleanToggle(
                        Text.translatable("echohud.config.showWeather"), EchoHudConfig.showWeather)
                .setDefaultValue(true)
                .setSaveConsumer(v -> EchoHudConfig.showWeather = v)
                .build());

        categories.add(e.startBooleanToggle(
                        Text.translatable("echohud.config.showAmbient"), EchoHudConfig.showAmbient)
                .setDefaultValue(false)
                .setSaveConsumer(v -> EchoHudConfig.showAmbient = v)
                .build());

        filters.addEntry(categories.setExpanded(true).build());

        // ═══════════════ Colors ═══════════════
        ConfigCategory colors = builder.getOrCreateCategory(
                Text.translatable("echohud.config.cat.colors"));

        colors.addEntry(e.startColorField(
                        Text.translatable("echohud.config.colorHostile"), EchoHudConfig.colorHostile)
                .setDefaultValue(0xFF4444)
                .setTooltip(Text.translatable("echohud.config.colorHostile.tooltip"))
                .setSaveConsumer(v -> EchoHudConfig.colorHostile = v)
                .build());

        colors.addEntry(e.startColorField(
                        Text.translatable("echohud.config.colorPlayer"), EchoHudConfig.colorPlayer)
                .setDefaultValue(0x44DDFF)
                .setTooltip(Text.translatable("echohud.config.colorPlayer.tooltip"))
                .setSaveConsumer(v -> EchoHudConfig.colorPlayer = v)
                .build());

        colors.addEntry(e.startColorField(
                        Text.translatable("echohud.config.colorPassive"), EchoHudConfig.colorPassive)
                .setDefaultValue(0xFFDD44)
                .setTooltip(Text.translatable("echohud.config.colorPassive.tooltip"))
                .setSaveConsumer(v -> EchoHudConfig.colorPassive = v)
                .build());

        colors.addEntry(e.startColorField(
                        Text.translatable("echohud.config.colorBlock"), EchoHudConfig.colorBlock)
                .setDefaultValue(0xAAAAAA)
                .setTooltip(Text.translatable("echohud.config.colorBlock.tooltip"))
                .setSaveConsumer(v -> EchoHudConfig.colorBlock = v)
                .build());

        colors.addEntry(e.startColorField(
                        Text.translatable("echohud.config.colorWeather"), EchoHudConfig.colorWeather)
                .setDefaultValue(0x6699CC)
                .setTooltip(Text.translatable("echohud.config.colorWeather.tooltip"))
                .setSaveConsumer(v -> EchoHudConfig.colorWeather = v)
                .build());

        colors.addEntry(e.startColorField(
                        Text.translatable("echohud.config.colorAmbient"), EchoHudConfig.colorAmbient)
                .setDefaultValue(0x88AA88)
                .setTooltip(Text.translatable("echohud.config.colorAmbient.tooltip"))
                .setSaveConsumer(v -> EchoHudConfig.colorAmbient = v)
                .build());

        colors.addEntry(e.startColorField(
                        Text.translatable("echohud.config.colorExplosion"), EchoHudConfig.colorExplosion)
                .setDefaultValue(0xFF8844)
                .setTooltip(Text.translatable("echohud.config.colorExplosion.tooltip"))
                .setSaveConsumer(v -> EchoHudConfig.colorExplosion = v)
                .build());

        builder.setSavingRunnable(EchoHudConfig::save);
        return builder.build();
    }
}
