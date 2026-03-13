package com.udpsendtofailed.echohud;

public class SoundIndicator {

    public final double x;
    public final double y;
    public final double z;
    public final SoundType type;
    public final String label;
    public final float volume;
    public final float distance;
    public final int maxAge;
    public int age;

    public SoundIndicator(double x, double y, double z, SoundType type,
                          String label, float volume, float distance) {
        this.x = x;
        this.y = y;
        this.z = z;
        this.type = type;
        this.label = label;
        this.volume = volume;
        this.distance = distance;
        this.maxAge = EchoHudConfig.indicatorLifetimeTicks;
        this.age = 0;
    }

    public float getProgress() {
        return (float) age / maxAge;
    }

    public float getOpacity() {
        float progress = getProgress();
        // Quick fade in over first 10%, hold, then fade out over last 40%
        float fade;
        if (progress < 0.1f) {
            fade = progress / 0.1f;
        } else if (progress > 0.6f) {
            fade = (1f - progress) / 0.4f;
        } else {
            fade = 1f;
        }
        // Closer sounds are more visible
        float distFactor = 1f - Math.min(distance / EchoHudConfig.maxSoundDistance, 1f);
        distFactor = Math.max(distFactor, 0.25f);
        return fade * distFactor * Math.min(volume, 1f);
    }

    public boolean isExpired() {
        return age >= maxAge;
    }
}
