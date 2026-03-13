package com.udpsendtofailed.echohud;

public enum SoundType {
    HOSTILE(0xFFFF4444),
    PLAYER(0xFF44DDFF),
    PASSIVE(0xFF00FFBB),
    BLOCK(0xFFAAAAAA),
    WEATHER(0xFF6699CC),
    AMBIENT(0xFF88AA88),
    EXPLOSION(0xFFFF8844);

    public final int defaultColor;

    SoundType(int defaultColor) {
        this.defaultColor = defaultColor;
    }

    /** Returns the user-configured color (RGB, no alpha) or falls back to default. */
    public int getColor() {
        return switch (this) {
            case HOSTILE   -> EchoHudConfig.colorHostile;
            case PLAYER    -> EchoHudConfig.colorPlayer;
            case PASSIVE   -> EchoHudConfig.colorPassive;
            case BLOCK     -> EchoHudConfig.colorBlock;
            case WEATHER   -> EchoHudConfig.colorWeather;
            case AMBIENT   -> EchoHudConfig.colorAmbient;
            case EXPLOSION -> EchoHudConfig.colorExplosion;
        };
    }
}
