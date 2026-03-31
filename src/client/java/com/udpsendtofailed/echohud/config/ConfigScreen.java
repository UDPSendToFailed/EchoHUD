package com.udpsendtofailed.echohud.config;

import com.udpsendtofailed.echohud.AnchorMode;
import com.udpsendtofailed.echohud.EchoHudConfig;
import com.udpsendtofailed.echohud.IndicatorStyle;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.*;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;

public final class ConfigScreen extends Screen {

    private static final int ROW_WIDTH = 310;

    private final Screen parent;
    private final HeaderAndFooterLayout layout = new HeaderAndFooterLayout(this);
    private ConfigList list;

    private ConfigScreen(Screen parent) {
        super(Component.translatable("echohud.config.title"));
        this.parent = parent;
    }

    public static Screen create(Screen parent) {
        return new ConfigScreen(parent);
    }

    @Override
    protected void init() {
        layout.addTitleHeader(title, font);

        list = new ConfigList(minecraft, width, layout);
        addEntries();
        layout.addToContents(list);

        LinearLayout footer = LinearLayout.horizontal().spacing(8);
        footer.addChild(Button.builder(Component.translatable("gui.done"), btn -> {
            EchoHudConfig.save();
            onClose();
        }).width(150).build());
        footer.addChild(Button.builder(Component.translatable("gui.cancel"), btn -> {
            EchoHudConfig.load();
            onClose();
        }).width(150).build());
        layout.addToFooter(footer);

        layout.arrangeElements();
        list.updateSize(width, layout);
        layout.visitWidgets(this::addRenderableWidget);
    }

    @Override
    protected void repositionElements() {
        layout.arrangeElements();
        list.updateSize(width, layout);
    }

    @Override
    public void onClose() {
        minecraft.setScreen(parent);
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor gfx, int mouseX, int mouseY, float delta) {
        extractBlurredBackground(gfx);
    }

    // ─── Entry creation ─────────────────────────────────────────

    private void addEntries() {
        // ── General ──
        list.addEntry(new SectionEntry(Component.translatable("echohud.config.sub.general")));
        list.addEntry(boolEntry("echohud.config.enabled",
                () -> EchoHudConfig.enabled, v -> EchoHudConfig.enabled = v));
        list.addEntry(boolEntry("echohud.config.showRing",
                () -> EchoHudConfig.showRing, v -> EchoHudConfig.showRing = v));
        list.addEntry(enumEntry("echohud.config.anchorMode", AnchorMode.values(),
                a -> Component.translatable("echohud.config.anchor." + a.name().toLowerCase()),
                () -> EchoHudConfig.anchorMode, v -> EchoHudConfig.anchorMode = v));
        list.addEntry(floatSlider("echohud.config.ringRadius",
                20f, 200f, () -> EchoHudConfig.ringRadius, v -> EchoHudConfig.ringRadius = v));
        list.addEntry(floatSlider("echohud.config.hudOpacity",
                0f, 1f, () -> EchoHudConfig.hudOpacity, v -> EchoHudConfig.hudOpacity = v));
        list.addEntry(intSlider("echohud.config.lifetime",
                5, 200, () -> EchoHudConfig.indicatorLifetimeTicks, v -> EchoHudConfig.indicatorLifetimeTicks = v));
        list.addEntry(intSlider("echohud.config.maxIndicators",
                1, 50, () -> EchoHudConfig.maxIndicators, v -> EchoHudConfig.maxIndicators = v));

        // ── Style ──
        list.addEntry(new SectionEntry(Component.translatable("echohud.config.sub.style")));
        list.addEntry(enumEntry("echohud.config.indicatorStyle", IndicatorStyle.values(),
                s -> Component.translatable("echohud.config.style." + s.name().toLowerCase()),
                () -> EchoHudConfig.indicatorStyle, v -> EchoHudConfig.indicatorStyle = v));
        list.addEntry(floatSlider("echohud.config.indicatorSize",
                0.2f, 3f, () -> EchoHudConfig.indicatorSize, v -> EchoHudConfig.indicatorSize = v));

        // ── Effects ──
        list.addEntry(new SectionEntry(Component.translatable("echohud.config.sub.effects")));
        list.addEntry(floatSlider("echohud.config.glowIntensity",
                0f, 1f, () -> EchoHudConfig.glowIntensity, v -> EchoHudConfig.glowIntensity = v));
        list.addEntry(boolEntry("echohud.config.pulseAnimation",
                () -> EchoHudConfig.pulseAnimation, v -> EchoHudConfig.pulseAnimation = v));
        list.addEntry(intSlider("echohud.config.trailLength",
                0, 10, () -> EchoHudConfig.trailLength, v -> EchoHudConfig.trailLength = v));

        // ── Detection Range ──
        list.addEntry(new SectionEntry(Component.translatable("echohud.config.sub.range")));
        list.addEntry(floatSlider("echohud.config.minDistance",
                0f, 32f, () -> EchoHudConfig.minSoundDistance, v -> EchoHudConfig.minSoundDistance = v));
        list.addEntry(floatSlider("echohud.config.maxDistance",
                1f, 128f, () -> EchoHudConfig.maxSoundDistance, v -> EchoHudConfig.maxSoundDistance = v));

        // ── Sound Categories ──
        list.addEntry(new SectionEntry(Component.translatable("echohud.config.sub.categories")));
        list.addEntry(boolEntry("echohud.config.showHostile",
                () -> EchoHudConfig.showHostile, v -> EchoHudConfig.showHostile = v));
        list.addEntry(boolEntry("echohud.config.showPassive",
                () -> EchoHudConfig.showPassive, v -> EchoHudConfig.showPassive = v));
        list.addEntry(boolEntry("echohud.config.showPlayers",
                () -> EchoHudConfig.showPlayers, v -> EchoHudConfig.showPlayers = v));
        list.addEntry(boolEntry("echohud.config.showBlocks",
                () -> EchoHudConfig.showBlocks, v -> EchoHudConfig.showBlocks = v));
        list.addEntry(boolEntry("echohud.config.showWeather",
                () -> EchoHudConfig.showWeather, v -> EchoHudConfig.showWeather = v));
        list.addEntry(boolEntry("echohud.config.showAmbient",
                () -> EchoHudConfig.showAmbient, v -> EchoHudConfig.showAmbient = v));

        // ── Colors ──
        list.addEntry(new SectionEntry(Component.translatable("echohud.config.cat.colors")));
        list.addEntry(colorEntry("echohud.config.colorHostile",
                () -> EchoHudConfig.colorHostile, v -> EchoHudConfig.colorHostile = v));
        list.addEntry(colorEntry("echohud.config.colorPlayer",
                () -> EchoHudConfig.colorPlayer, v -> EchoHudConfig.colorPlayer = v));
        list.addEntry(colorEntry("echohud.config.colorPassive",
                () -> EchoHudConfig.colorPassive, v -> EchoHudConfig.colorPassive = v));
        list.addEntry(colorEntry("echohud.config.colorBlock",
                () -> EchoHudConfig.colorBlock, v -> EchoHudConfig.colorBlock = v));
        list.addEntry(colorEntry("echohud.config.colorWeather",
                () -> EchoHudConfig.colorWeather, v -> EchoHudConfig.colorWeather = v));
        list.addEntry(colorEntry("echohud.config.colorAmbient",
                () -> EchoHudConfig.colorAmbient, v -> EchoHudConfig.colorAmbient = v));
        list.addEntry(colorEntry("echohud.config.colorExplosion",
                () -> EchoHudConfig.colorExplosion, v -> EchoHudConfig.colorExplosion = v));
    }

    // ─── Entry factory helpers ──────────────────────────────────

    private WidgetEntry boolEntry(String key, Supplier<Boolean> getter, Consumer<Boolean> setter) {
        Component label = Component.translatable(key);
        CycleButton<Boolean> btn = CycleButton.onOffBuilder(getter.get())
                .create(0, 0, ROW_WIDTH, 20, label, (b, val) -> setter.accept(val));
        btn.setTooltip(Tooltip.create(Component.translatable(key + ".tooltip")));
        return new WidgetEntry(btn);
    }

    private WidgetEntry floatSlider(String key, float min, float max,
                                    Supplier<Float> getter, Consumer<Float> setter) {
        Component label = Component.translatable(key);
        double normalized = (getter.get() - min) / (max - min);
        AbstractSliderButton slider = new AbstractSliderButton(0, 0, ROW_WIDTH, 20, Component.empty(), normalized) {
            { updateMessage(); }

            @Override
            protected void updateMessage() {
                float actual = (float) (min + value * (max - min));
                setMessage(label.copy().append(": " + String.format("%.2f", actual)));
            }

            @Override
            protected void applyValue() {
                setter.accept((float) (min + value * (max - min)));
            }
        };
        slider.setTooltip(Tooltip.create(Component.translatable(key + ".tooltip")));
        return new WidgetEntry(slider);
    }

    private WidgetEntry intSlider(String key, int min, int max,
                                  Supplier<Integer> getter, Consumer<Integer> setter) {
        Component label = Component.translatable(key);
        double normalized = (double) (getter.get() - min) / (max - min);
        AbstractSliderButton slider = new AbstractSliderButton(0, 0, ROW_WIDTH, 20, Component.empty(), normalized) {
            { updateMessage(); }

            @Override
            protected void updateMessage() {
                int actual = (int) Math.round(min + value * (max - min));
                setMessage(label.copy().append(": " + actual));
            }

            @Override
            protected void applyValue() {
                setter.accept((int) Math.round(min + value * (max - min)));
            }
        };
        slider.setTooltip(Tooltip.create(Component.translatable(key + ".tooltip")));
        return new WidgetEntry(slider);
    }

    private <T extends Enum<T>> WidgetEntry enumEntry(String key, T[] values,
                                                       java.util.function.Function<T, Component> nameMapper,
                                                       Supplier<T> getter, Consumer<T> setter) {
        Component label = Component.translatable(key);
        CycleButton<T> btn = CycleButton.<T>builder(nameMapper, getter)
                .withValues(values)
                .create(0, 0, ROW_WIDTH, 20, label, (b, val) -> setter.accept(val));
        btn.setTooltip(Tooltip.create(Component.translatable(key + ".tooltip")));
        return new WidgetEntry(btn);
    }

    private ColorButtonEntry colorEntry(String key, Supplier<Integer> getter, Consumer<Integer> setter) {
        return new ColorButtonEntry(Component.translatable(key),
                Tooltip.create(Component.translatable(key + ".tooltip")),
                getter, setter, this);
    }

    // ─── Scrollable list ────────────────────────────────────────

    private static class ConfigList extends ContainerObjectSelectionList<ConfigEntry> {

        public ConfigList(Minecraft mc, int width, HeaderAndFooterLayout layout) {
            super(mc, width, layout.getContentHeight(), layout.getHeaderHeight(), 25);
        }

        @Override
        public int getRowWidth() {
            return ROW_WIDTH;
        }

        public int addEntry(ConfigEntry entry) {
            return super.addEntry(entry);
        }
    }

    // ─── List entries ───────────────────────────────────────────

    private abstract static class ConfigEntry extends ContainerObjectSelectionList.Entry<ConfigEntry> {
    }

    /** Section header — gold text with drop shadow and divider lines. */
    private static class SectionEntry extends ConfigEntry {
        private final Component text;

        SectionEntry(Component text) {
            this.text = text;
        }

        @Override
        public void extractContent(GuiGraphicsExtractor gfx, int mouseX, int mouseY, boolean hovered, float delta) {
            Font font = Minecraft.getInstance().font;
            int centerX = getContentXMiddle();
            int textY = getContentYMiddle() - font.lineHeight / 2;
            int textWidth = font.width(text);
            int lineColor = 0xFF555555;

            // Divider lines on either side of the text
            int lineY = getContentYMiddle();
            int gap = 6;
            int lineLeft = getContentX();
            int lineRight = getContentX() + getContentWidth();
            int textLeft = centerX - textWidth / 2;
            int textRight = centerX + textWidth / 2;

            if (textLeft - gap > lineLeft) {
                gfx.fill(lineLeft, lineY, textLeft - gap, lineY + 1, lineColor);
            }
            if (textRight + gap < lineRight) {
                gfx.fill(textRight + gap, lineY, lineRight, lineY + 1, lineColor);
            }

            // Text with drop shadow
            gfx.text(font, text, centerX - textWidth / 2, textY, 0xFFAA00, true);
        }

        @Override
        public List<? extends net.minecraft.client.gui.components.events.GuiEventListener> children() {
            return List.of();
        }

        @Override
        public List<? extends net.minecraft.client.gui.narration.NarratableEntry> narratables() {
            return List.of();
        }
    }

    /** Single full-width widget entry. */
    private static class WidgetEntry extends ConfigEntry {
        private final AbstractWidget widget;

        WidgetEntry(AbstractWidget widget) {
            this.widget = widget;
        }

        @Override
        public void extractContent(GuiGraphicsExtractor gfx, int mouseX, int mouseY, boolean hovered, float delta) {
            widget.setX(getContentX());
            widget.setY(getContentY());
            widget.setWidth(getContentWidth());
            widget.extractRenderState(gfx, mouseX, mouseY, delta);
        }

        @Override
        public List<? extends net.minecraft.client.gui.components.events.GuiEventListener> children() {
            return List.of(widget);
        }

        @Override
        public List<? extends net.minecraft.client.gui.narration.NarratableEntry> narratables() {
            return List.of(widget);
        }
    }

    /** Color button with a preview swatch — opens a color picker screen. */
    private static class ColorButtonEntry extends ConfigEntry {
        private final Component label;
        private final Button button;
        private final Supplier<Integer> getter;

        ColorButtonEntry(Component label, Tooltip tooltip, Supplier<Integer> getter,
                         Consumer<Integer> setter, ConfigScreen screen) {
            this.label = label;
            this.getter = getter;

            this.button = Button.builder(buildLabel(label, getter.get()), btn ->
                    screen.minecraft.setScreen(new ColorPickerScreen(screen, label, getter.get(), color -> {
                        setter.accept(color);
                        btn.setMessage(buildLabel(label, color));
                    }))
            ).bounds(0, 0, ROW_WIDTH, 20).tooltip(tooltip).build();
        }

        private static Component buildLabel(Component name, int color) {
            return name.copy().append(": #" + String.format("%06X", color & 0xFFFFFF));
        }

        @Override
        public void extractContent(GuiGraphicsExtractor gfx, int mouseX, int mouseY, boolean hovered, float delta) {
            button.setX(getContentX());
            button.setY(getContentY());
            button.setWidth(getContentWidth());
            button.extractRenderState(gfx, mouseX, mouseY, delta);

            // Draw color swatch on the right side of the button
            int swatchSize = 14;
            int swatchX = getContentX() + getContentWidth() - swatchSize - 4;
            int swatchY = getContentY() + (20 - swatchSize) / 2;
            int color = getter.get();
            gfx.fill(swatchX - 1, swatchY - 1, swatchX + swatchSize + 1, swatchY + swatchSize + 1, 0xFF000000);
            gfx.fill(swatchX, swatchY, swatchX + swatchSize, swatchY + swatchSize, 0xFF000000 | color);
        }

        @Override
        public List<? extends net.minecraft.client.gui.components.events.GuiEventListener> children() {
            return List.of(button);
        }

        @Override
        public List<? extends net.minecraft.client.gui.narration.NarratableEntry> narratables() {
            return List.of(button);
        }
    }
}
