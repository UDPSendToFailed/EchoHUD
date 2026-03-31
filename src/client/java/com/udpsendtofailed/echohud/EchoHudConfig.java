package com.udpsendtofailed.echohud;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public final class EchoHudConfig {

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path CONFIG_PATH =
            FabricLoader.getInstance().getConfigDir().resolve("echohud.json");

    // HUD
    public static boolean enabled = true;
    public static boolean showRing = true;
    public static AnchorMode anchorMode = AnchorMode.RING;
    public static float ringRadius = 65f;
    public static float hudOpacity = 0.85f;
    public static int indicatorLifetimeTicks = 40;
    public static int maxIndicators = 20;

    // Indicator visuals
    public static IndicatorStyle indicatorStyle = IndicatorStyle.ARROW;
    public static float indicatorSize = 1.0f;
    public static float glowIntensity = 0.5f;
    public static boolean pulseAnimation = true;
    public static int trailLength = 3;

    // Sound filtering
    public static float minSoundDistance = 1.5f;
    public static float maxSoundDistance = 32f;

    // Category toggles
    public static boolean showHostile = true;
    public static boolean showPassive = true;
    public static boolean showPlayers = true;
    public static boolean showBlocks = true;
    public static boolean showWeather = true;
    public static boolean showAmbient = false;

    // Colors (RGB, no alpha — stored as 0xRRGGBB)
    public static int colorHostile   = 0xFF4444;
    public static int colorPlayer    = 0x44DDFF;
    public static int colorPassive   = 0x00FFBB;
    public static int colorBlock     = 0xAAAAAA;
    public static int colorWeather   = 0x6699CC;
    public static int colorAmbient   = 0x88AA88;
    public static int colorExplosion = 0xFF8844;

    private EchoHudConfig() {}

    public static void load() {
        if (!Files.exists(CONFIG_PATH)) {
            save();
            return;
        }
        try {
            String json = Files.readString(CONFIG_PATH);
            ConfigData data = GSON.fromJson(json, ConfigData.class);
            if (data != null) {
                data.apply();
            }
        } catch (IOException e) {
            save();
        }
    }

    public static void save() {
        try {
            Files.createDirectories(CONFIG_PATH.getParent());
            Files.writeString(CONFIG_PATH, GSON.toJson(new ConfigData()));
        } catch (IOException ignored) {
        }
    }

    static boolean shouldShow(SoundType type) {
        return switch (type) {
            case HOSTILE -> showHostile;
            case PASSIVE -> showPassive;
            case PLAYER -> showPlayers;
            case BLOCK -> showBlocks;
            case WEATHER -> showWeather;
            case AMBIENT -> showAmbient;
            case EXPLOSION -> true;
        };
    }

    @SuppressWarnings("unused")
    private static class ConfigData {
        boolean enabled = EchoHudConfig.enabled;
        boolean showRing = EchoHudConfig.showRing;
        AnchorMode anchorMode = EchoHudConfig.anchorMode;
        float ringRadius = EchoHudConfig.ringRadius;
        float hudOpacity = EchoHudConfig.hudOpacity;
        int indicatorLifetimeTicks = EchoHudConfig.indicatorLifetimeTicks;
        int maxIndicators = EchoHudConfig.maxIndicators;
        IndicatorStyle indicatorStyle = EchoHudConfig.indicatorStyle;
        float indicatorSize = EchoHudConfig.indicatorSize;
        float glowIntensity = EchoHudConfig.glowIntensity;
        boolean pulseAnimation = EchoHudConfig.pulseAnimation;
        int trailLength = EchoHudConfig.trailLength;
        float minSoundDistance = EchoHudConfig.minSoundDistance;
        float maxSoundDistance = EchoHudConfig.maxSoundDistance;
        boolean showHostile = EchoHudConfig.showHostile;
        boolean showPassive = EchoHudConfig.showPassive;
        boolean showPlayers = EchoHudConfig.showPlayers;
        boolean showBlocks = EchoHudConfig.showBlocks;
        boolean showWeather = EchoHudConfig.showWeather;
        boolean showAmbient = EchoHudConfig.showAmbient;
        int colorHostile = EchoHudConfig.colorHostile;
        int colorPlayer = EchoHudConfig.colorPlayer;
        int colorPassive = EchoHudConfig.colorPassive;
        int colorBlock = EchoHudConfig.colorBlock;
        int colorWeather = EchoHudConfig.colorWeather;
        int colorAmbient = EchoHudConfig.colorAmbient;
        int colorExplosion = EchoHudConfig.colorExplosion;

        void apply() {
            EchoHudConfig.enabled = this.enabled;
            EchoHudConfig.showRing = this.showRing;
            EchoHudConfig.anchorMode = this.anchorMode != null ? this.anchorMode : AnchorMode.RING;
            EchoHudConfig.ringRadius = this.ringRadius;
            EchoHudConfig.hudOpacity = this.hudOpacity;
            EchoHudConfig.indicatorLifetimeTicks = this.indicatorLifetimeTicks;
            EchoHudConfig.maxIndicators = this.maxIndicators;
            EchoHudConfig.indicatorStyle = this.indicatorStyle != null ? this.indicatorStyle : IndicatorStyle.ARROW;
            EchoHudConfig.indicatorSize = this.indicatorSize;
            EchoHudConfig.glowIntensity = this.glowIntensity;
            EchoHudConfig.pulseAnimation = this.pulseAnimation;
            EchoHudConfig.trailLength = this.trailLength;
            EchoHudConfig.minSoundDistance = this.minSoundDistance;
            EchoHudConfig.maxSoundDistance = this.maxSoundDistance;
            EchoHudConfig.showHostile = this.showHostile;
            EchoHudConfig.showPassive = this.showPassive;
            EchoHudConfig.showPlayers = this.showPlayers;
            EchoHudConfig.showBlocks = this.showBlocks;
            EchoHudConfig.showWeather = this.showWeather;
            EchoHudConfig.showAmbient = this.showAmbient;
            EchoHudConfig.colorHostile = this.colorHostile;
            EchoHudConfig.colorPlayer = this.colorPlayer;
            EchoHudConfig.colorPassive = this.colorPassive;
            EchoHudConfig.colorBlock = this.colorBlock;
            EchoHudConfig.colorWeather = this.colorWeather;
            EchoHudConfig.colorAmbient = this.colorAmbient;
            EchoHudConfig.colorExplosion = this.colorExplosion;
        }
    }
}
