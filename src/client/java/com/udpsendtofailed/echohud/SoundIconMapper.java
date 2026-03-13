package com.udpsendtofailed.echohud;

import net.minecraft.sound.SoundCategory;
import net.minecraft.util.Identifier;

public final class SoundIconMapper {

    public record SoundInfo(SoundType type, String label) {}

    private SoundIconMapper() {}

    public static SoundInfo resolve(Identifier soundId, SoundCategory category) {
        String path = soundId.getPath();

        SoundType type = fromCategory(category);
        String label = extractLabel(path, category);

        // Override type for specific high-priority sounds
        if (path.contains("explode") || path.contains("explosion")) {
            return new SoundInfo(SoundType.EXPLOSION, "TNT");
        }
        if (path.contains("lightning")) {
            return new SoundInfo(SoundType.WEATHER, "Lightning");
        }

        return new SoundInfo(type, label);
    }

    public static boolean shouldTrack(SoundCategory category) {
        return switch (category) {
            case MASTER, MUSIC, RECORDS, VOICE -> false;
            default -> true;
        };
    }

    private static SoundType fromCategory(SoundCategory category) {
        return switch (category) {
            case HOSTILE -> SoundType.HOSTILE;
            case PLAYERS -> SoundType.PLAYER;
            case NEUTRAL -> SoundType.PASSIVE;
            case BLOCKS -> SoundType.BLOCK;
            case WEATHER -> SoundType.WEATHER;
            case AMBIENT -> SoundType.AMBIENT;
            default -> SoundType.AMBIENT;
        };
    }

    private static String extractLabel(String path, SoundCategory category) {
        // Parse entity name from paths like "entity.zombie.ambient"
        if (path.startsWith("entity.")) {
            String[] parts = path.split("\\.");
            if (parts.length >= 2) {
                return capitalize(parts[1].replace("_", " "));
            }
        }
        // Parse block name from paths like "block.stone.break"
        if (path.startsWith("block.")) {
            String[] parts = path.split("\\.");
            if (parts.length >= 2) {
                return capitalize(parts[1].replace("_", " "));
            }
        }
        return switch (category) {
            case HOSTILE -> "Hostile";
            case PLAYERS -> "Player";
            case NEUTRAL -> "Mob";
            case BLOCKS -> "Block";
            case WEATHER -> "Weather";
            default -> "Sound";
        };
    }

    private static String capitalize(String s) {
        if (s.isEmpty()) return s;
        return Character.toUpperCase(s.charAt(0)) + s.substring(1);
    }
}
