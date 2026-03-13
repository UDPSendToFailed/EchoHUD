package com.udpsendtofailed.echohud;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.sound.SoundInstance;
import net.minecraft.sound.SoundCategory;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public final class SoundTracker {

    private static final List<SoundIndicator> indicators = new ArrayList<>();

    private SoundTracker() {}

    public static void onSoundPlayed(SoundInstance sound) {
        try {
            if (!EchoHudConfig.enabled) return;

            MinecraftClient client = MinecraftClient.getInstance();
            if (client.player == null || client.world == null) return;

            SoundCategory category = sound.getCategory();
            if (!SoundIconMapper.shouldTrack(category)) return;

            // Skip non-positional sounds
            if (sound.getAttenuationType() == SoundInstance.AttenuationType.NONE) return;

            double sx = sound.getX();
            double sy = sound.getY();
            double sz = sound.getZ();
            double px = client.player.getX();
            double py = client.player.getY();
            double pz = client.player.getZ();

            float distance = (float) Math.sqrt(
                    (sx - px) * (sx - px) + (sy - py) * (sy - py) + (sz - pz) * (sz - pz));

            // Filter by distance
            if (distance < EchoHudConfig.minSoundDistance) return;
            if (distance > EchoHudConfig.maxSoundDistance) return;

            SoundIconMapper.SoundInfo info = SoundIconMapper.resolve(sound.getId(), category);

            // Filter by config toggles
            if (!EchoHudConfig.shouldShow(info.type())) return;

            // Sound may not be resolved yet at HEAD of SoundManager.play(),
            // so getVolume() can NPE if the internal Sound object is null
            float volume;
            try {
                volume = sound.getVolume();
            } catch (NullPointerException e) {
                volume = 1.0f;
            }

            synchronized (indicators) {
                // Deduplicate: refresh existing indicator if same type near same position
                for (SoundIndicator existing : indicators) {
                    if (existing.type == info.type() && existing.age < 10) {
                        double dx = existing.x - sx;
                        double dy = existing.y - sy;
                        double dz = existing.z - sz;
                        if (dx * dx + dy * dy + dz * dz < 4.0) {
                            existing.age = 0;
                            return;
                        }
                    }
                }

                // Enforce max count by removing oldest
                if (indicators.size() >= EchoHudConfig.maxIndicators) {
                    int oldestIdx = 0;
                    int oldestAge = 0;
                    for (int i = 0; i < indicators.size(); i++) {
                        if (indicators.get(i).age > oldestAge) {
                            oldestAge = indicators.get(i).age;
                            oldestIdx = i;
                        }
                    }
                    indicators.remove(oldestIdx);
                }

                indicators.add(new SoundIndicator(
                        sx, sy, sz, info.type(), info.label(), volume, distance));
            }
        } catch (Exception e) {
            // Never crash the game due to our HUD mod
        }
    }

    public static void tick() {
        synchronized (indicators) {
            Iterator<SoundIndicator> it = indicators.iterator();
            while (it.hasNext()) {
                SoundIndicator ind = it.next();
                ind.age++;
                if (ind.isExpired()) {
                    it.remove();
                }
            }
        }
    }

    public static List<SoundIndicator> getIndicators() {
        synchronized (indicators) {
            return new ArrayList<>(indicators);
        }
    }

    public static void clear() {
        synchronized (indicators) {
            indicators.clear();
        }
    }
}
