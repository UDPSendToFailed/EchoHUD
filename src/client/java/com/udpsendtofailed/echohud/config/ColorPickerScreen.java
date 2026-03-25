package com.udpsendtofailed.echohud.config;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.function.Consumer;

/**
 * Full-screen RGB color picker with R/G/B sliders, hex input, and a large preview swatch.
 */
public class ColorPickerScreen extends Screen {

    private static final int SLIDER_WIDTH = 200;
    private static final int SWATCH_SIZE = 40;

    private final Screen parent;
    private final Consumer<Integer> onDone;
    private final int initialColor;

    private int red, green, blue;
    private ChannelSlider redSlider, greenSlider, blueSlider;
    private EditBox hexInput;
    private boolean updatingFromSlider;
    private boolean updatingFromHex;

    private final HeaderAndFooterLayout layout = new HeaderAndFooterLayout(this);

    public ColorPickerScreen(Screen parent, Component colorName, int initialColor, Consumer<Integer> onDone) {
        super(Component.translatable("echohud.config.color.title").append(" - ").append(colorName));
        this.parent = parent;
        this.onDone = onDone;
        this.initialColor = initialColor;
        this.red = (initialColor >> 16) & 0xFF;
        this.green = (initialColor >> 8) & 0xFF;
        this.blue = initialColor & 0xFF;
    }

    @Override
    protected void init() {
        layout.addTitleHeader(title, font);

        // Center content vertically in the available space
        int contentTop = layout.getHeaderHeight();
        int contentBottom = height - layout.getFooterHeight();
        int totalContentH = 3 * 24 + 8 + 20 + 8 + SWATCH_SIZE; // sliders + gap + hex + gap + swatch
        int startY = contentTop + (contentBottom - contentTop - totalContentH) / 2;

        int centerX = width / 2;
        int sliderX = centerX - SLIDER_WIDTH / 2;

        // ── R / G / B sliders ──
        int y = startY;
        redSlider = makeChannelSlider(sliderX, y, "R", red, val -> { red = val; onSliderChanged(); });
        y += 24;
        greenSlider = makeChannelSlider(sliderX, y, "G", green, val -> { green = val; onSliderChanged(); });
        y += 24;
        blueSlider = makeChannelSlider(sliderX, y, "B", blue, val -> { blue = val; onSliderChanged(); });
        y += 32;

        addRenderableWidget(redSlider);
        addRenderableWidget(greenSlider);
        addRenderableWidget(blueSlider);

        // ── Hex input with # label ──
        int hexWidth = 80;
        hexInput = new EditBox(font, centerX - hexWidth / 2 + 5, y, hexWidth, 20, Component.literal("Hex"));
        hexInput.setMaxLength(6);
        hexInput.setValue(currentHex());
        hexInput.setResponder(this::onHexChanged);
        addRenderableWidget(hexInput);

        // ── Footer: Save / Reset / Cancel ──
        LinearLayout footer = LinearLayout.horizontal().spacing(8);
        footer.addChild(Button.builder(Component.translatable("gui.done"), btn -> {
            onDone.accept(currentColor());
            minecraft.setScreen(parent);
        }).width(96).build());
        footer.addChild(Button.builder(Component.literal("Reset"), btn -> {
            red = (initialColor >> 16) & 0xFF;
            green = (initialColor >> 8) & 0xFF;
            blue = initialColor & 0xFF;
            updatingFromHex = true;
            redSlider.setChannel(red);
            greenSlider.setChannel(green);
            blueSlider.setChannel(blue);
            updatingFromHex = false;
            updatingFromSlider = true;
            hexInput.setValue(currentHex());
            updatingFromSlider = false;
        }).width(96).build());
        footer.addChild(Button.builder(Component.translatable("gui.cancel"), btn ->
                minecraft.setScreen(parent)
        ).width(96).build());
        layout.addToFooter(footer);

        layout.arrangeElements();
        layout.visitWidgets(this::addRenderableWidget);
    }

    @Override
    protected void repositionElements() {
        layout.arrangeElements();
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor gfx, int mouseX, int mouseY, float delta) {
        extractBlurredBackground(gfx);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor gfx, int mouseX, int mouseY, float delta) {
        super.extractRenderState(gfx, mouseX, mouseY, delta);

        Font f = font;

        // Draw # prefix before hex input
        gfx.text(f, "#", hexInput.getX() - 10, hexInput.getY() + 6, 0xAAAAAA, true);

        // Draw color preview swatch below hex input
        int swatchX = width / 2 - SWATCH_SIZE / 2;
        int swatchY = hexInput.getY() + 28;

        // Border
        gfx.fill(swatchX - 2, swatchY - 2,
                swatchX + SWATCH_SIZE + 2, swatchY + SWATCH_SIZE + 2, 0xFF000000);
        gfx.fill(swatchX - 1, swatchY - 1,
                swatchX + SWATCH_SIZE + 1, swatchY + SWATCH_SIZE + 1, 0xFF404040);
        // Color fill
        gfx.fill(swatchX, swatchY,
                swatchX + SWATCH_SIZE, swatchY + SWATCH_SIZE, 0xFF000000 | currentColor());

        // Hex label below swatch
        String hexLabel = "#" + currentHex();
        int labelW = f.width(hexLabel);
        gfx.text(f, hexLabel, width / 2 - labelW / 2, swatchY + SWATCH_SIZE + 4, 0xCCCCCC, true);
    }

    @Override
    public void onClose() {
        minecraft.setScreen(parent);
    }

    // ─── Helpers ────────────────────────────────────────────────

    private ChannelSlider makeChannelSlider(int x, int y, String channel,
                                                    int initial, Consumer<Integer> setter) {
        return new ChannelSlider(x, y, SLIDER_WIDTH, 20, channel, initial, setter);
    }

    private void onSliderChanged() {
        if (updatingFromHex) return;
        updatingFromSlider = true;
        hexInput.setValue(currentHex());
        updatingFromSlider = false;
    }

    private void onHexChanged(String text) {
        if (updatingFromSlider) return;
        try {
            int parsed = Integer.parseUnsignedInt(text, 16);
            red = (parsed >> 16) & 0xFF;
            green = (parsed >> 8) & 0xFF;
            blue = parsed & 0xFF;
            hexInput.setTextColor(0xE0E0E0);

            updatingFromHex = true;
            redSlider.setChannel(red);
            greenSlider.setChannel(green);
            blueSlider.setChannel(blue);
            updatingFromHex = false;
        } catch (NumberFormatException e) {
            hexInput.setTextColor(0xFF5555);
        }
    }

    private int currentColor() {
        return (red << 16) | (green << 8) | blue;
    }

    private String currentHex() {
        return String.format("%06X", currentColor());
    }

    /** Slider for a single color channel (0–255) with a public setter. */
    private static class ChannelSlider extends AbstractSliderButton {
        private final String channel;
        private final Consumer<Integer> setter;

        ChannelSlider(int x, int y, int w, int h, String channel, int initial, Consumer<Integer> setter) {
            super(x, y, w, h, Component.empty(), initial / 255.0);
            this.channel = channel;
            this.setter = setter;
            updateMessage();
        }

        @Override
        protected void updateMessage() {
            int val = (int) Math.round(value * 255);
            setMessage(Component.literal(channel + ": " + val));
        }

        @Override
        protected void applyValue() {
            setter.accept((int) Math.round(value * 255));
        }

        /** Update slider position from an external value (0–255). */
        void setChannel(int val) {
            value = val / 255.0;
            updateMessage();
        }
    }
}
