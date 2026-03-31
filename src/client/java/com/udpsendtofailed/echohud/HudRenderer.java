package com.udpsendtofailed.echohud;

import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.DeltaTracker;
import net.minecraft.world.phys.Vec3;

import java.util.List;

public final class HudRenderer {

    private static final int RING_SEGMENTS = 64;
    private static final int RING_DOT_COLOR = 0x18FFFFFF;

    private HudRenderer() {}

    public static void render(GuiGraphicsExtractor context, DeltaTracker tickCounter) {
        if (!EchoHudConfig.enabled) return;

        Minecraft client = Minecraft.getInstance();
        if (client.player == null || client.options.hideGui) return;

        List<SoundIndicator> indicators = SoundTracker.getIndicators();
        if (indicators.isEmpty()) return;

        float centerX = context.guiWidth() / 2f;
        float centerY = context.guiHeight() / 2f;
        float ringRadius = EchoHudConfig.ringRadius;

        // Camera is already fully interpolated to the current partial tick —
        // both position and yaw match exactly what the player sees on screen.
        Camera camera = client.gameRenderer.getMainCamera();
        Vec3 camPos = camera.position();
        float cameraYaw = camera.yaw();

        if (EchoHudConfig.showRing) {
            drawRing(context, centerX, centerY, ringRadius);
        }

        for (SoundIndicator indicator : indicators) {
            renderIndicator(context, indicator, camPos, centerX, centerY, ringRadius, cameraYaw);
        }
    }

    private static void drawRing(GuiGraphicsExtractor ctx, float cx, float cy, float radius) {
        for (int i = 0; i < RING_SEGMENTS; i++) {
            if (i % 2 != 0) continue;
            float angle = (float) (2 * Math.PI * i / RING_SEGMENTS);
            int x = (int) (cx + Math.sin(angle) * radius);
            int y = (int) (cy - Math.cos(angle) * radius);
            ctx.fill(x, y, x + 1, y + 1, RING_DOT_COLOR);
        }
    }

    private static void renderIndicator(GuiGraphicsExtractor ctx, SoundIndicator ind,
                                         Vec3 camPos, float cx, float cy,
                                         float radius, float cameraYaw) {
        // Use interpolated camera position for smooth movement between ticks
        double dx = ind.x - camPos.x;
        double dz = ind.z - camPos.z;

        // World angle in Minecraft yaw convention (0=South/+Z, increases clockwise)
        float worldAngle = (float) Math.atan2(-dx, dz);
        // Subtract interpolated camera yaw for screen-relative direction
        float relAngle = worldAngle - (float) Math.toRadians(cameraYaw);

        float opacity = ind.getOpacity() * EchoHudConfig.hudOpacity;
        if (opacity < 0.02f) return;

        int baseColor = ind.type.getColor();
        int r = (baseColor >> 16) & 0xFF;
        int g = (baseColor >> 8) & 0xFF;
        int b = baseColor & 0xFF;
        int alpha = (int) (opacity * 255);
        int rgb = (r << 16) | (g << 8) | b;

        float distFactor = 1f - Math.min(ind.distance / EchoHudConfig.maxSoundDistance, 1f);
        float baseScale = 0.8f + distFactor * 0.4f;

        // Pulse: pop-in with overshoot on spawn
        float pulse = 1f;
        if (EchoHudConfig.pulseAnimation) {
            float p = ind.getProgress();
            if (p < 0.15f) {
                float t = p / 0.15f;
                pulse = t < 0.5f
                        ? (t / 0.5f) * 1.3f
                        : 1.3f - (t - 0.5f) / 0.5f * 0.3f;
            }
        }

        float scale = baseScale * pulse * EchoHudConfig.indicatorSize;
        float sinA = (float) Math.sin(relAngle);
        float cosA = (float) Math.cos(relAngle);

        // Compute effective radius: ring mode uses config value, edge mode projects to screen border
        float effectiveRadius;
        if (EchoHudConfig.anchorMode == AnchorMode.EDGE) {
            float padding = 15f + EchoHudConfig.indicatorSize * 8f;
            float halfW = Math.max(1f, cx - padding);
            float halfH = Math.max(1f, cy - padding);
            float absSin = Math.abs(sinA);
            float absCos = Math.abs(cosA);
            if (absSin < 0.001f) {
                effectiveRadius = halfH / Math.max(absCos, 0.001f);
            } else if (absCos < 0.001f) {
                effectiveRadius = halfW / Math.max(absSin, 0.001f);
            } else {
                effectiveRadius = Math.min(halfW / absSin, halfH / absCos);
            }
        } else {
            effectiveRadius = radius;
        }

        // Trail (inward towards center)
        if (EchoHudConfig.trailLength > 0) {
            drawTrail(ctx, cx, cy, effectiveRadius, sinA, cosA, alpha, rgb, scale);
        }

        // Glow layers
        if (EchoHudConfig.glowIntensity > 0) {
            drawGlow(ctx, cx, cy, effectiveRadius, sinA, cosA, alpha, rgb, scale);
        }

        // Main indicator shape
        switch (EchoHudConfig.indicatorStyle) {
            case ARROW   -> drawArrow(ctx, cx, cy, effectiveRadius, sinA, cosA, alpha, rgb, scale);
            case CHEVRON -> drawChevron(ctx, cx, cy, effectiveRadius, sinA, cosA, alpha, rgb, scale);
            case DIAMOND -> drawDiamond(ctx, cx, cy, effectiveRadius, sinA, cosA, alpha, rgb, scale);
            case DOT     -> drawDot(ctx, cx, cy, effectiveRadius, sinA, cosA, alpha, rgb, scale);
            case ARC     -> drawArc(ctx, cx, cy, effectiveRadius, relAngle, alpha, rgb, scale);
        }
    }

    // ===== Drawing Primitives =====

    /**
     * Fill a square at a position relative to the ring, using local tangent/outward coords.
     * tangent: offset along the ring (positive = clockwise)
     * outward: offset from ring surface (positive = away from center)
     */
    private static void fillAt(GuiGraphicsExtractor ctx, float cx, float cy,
                               float sinA, float cosA, float ringR,
                               float tang, float outw, int size, int color) {
        if (((color >> 24) & 0xFF) < 2 || size < 1) return;
        float x = cx + tang * cosA + (ringR + outw) * sinA;
        float y = cy + tang * sinA - (ringR + outw) * cosA;
        int px = Math.round(x);
        int py = Math.round(y);
        int h = size / 2;
        ctx.fill(px - h, py - h, px - h + size, py - h + size, color);
    }

    private static int rgba(int alpha, int rgb) {
        return (Math.max(0, Math.min(255, alpha)) << 24) | (rgb & 0xFFFFFF);
    }

    private static int brighten(int rgb, int amt) {
        return (Math.min(((rgb >> 16) & 0xFF) + amt, 255) << 16)
             | (Math.min(((rgb >> 8) & 0xFF) + amt, 255) << 8)
             | Math.min((rgb & 0xFF) + amt, 255);
    }

    // ===== Trail: fading dots inward from the ring =====

    private static void drawTrail(GuiGraphicsExtractor ctx, float cx, float cy, float radius,
                                   float sinA, float cosA, int alpha, int rgb, float scale) {
        int length = EchoHudConfig.trailLength;
        for (int i = 1; i <= length; i++) {
            float fade = 1f - (float) i / (length + 1);
            int a = (int) (alpha * fade * 0.3f);
            if (a < 3) continue;
            float inward = -3.5f * i * scale;
            int sz = Math.max(1, Math.round(1.5f * scale * fade));
            fillAt(ctx, cx, cy, sinA, cosA, radius, 0, inward, sz, rgba(a, rgb));
        }
    }

    // ===== Glow: layered soft halo behind the indicator =====

    private static void drawGlow(GuiGraphicsExtractor ctx, float cx, float cy, float radius,
                                  float sinA, float cosA, int alpha, int rgb, float scale) {
        float intensity = EchoHudConfig.glowIntensity;
        // Outer halo
        int a1 = (int) (alpha * intensity * 0.08f);
        if (a1 >= 2) {
            fillAt(ctx, cx, cy, sinA, cosA, radius, 0, 0,
                   Math.max(7, Math.round(16 * scale)), rgba(a1, rgb));
        }
        // Middle glow
        int a2 = (int) (alpha * intensity * 0.15f);
        if (a2 >= 2) {
            fillAt(ctx, cx, cy, sinA, cosA, radius, 0, 0,
                   Math.max(5, Math.round(10 * scale)), rgba(a2, rgb));
        }
        // Inner glow
        int a3 = (int) (alpha * intensity * 0.25f);
        if (a3 >= 2) {
            fillAt(ctx, cx, cy, sinA, cosA, radius, 0, 0,
                   Math.max(3, Math.round(6 * scale)), rgba(a3, rgb));
        }
    }

    // ===== ARROW: Filled triangle arrowhead pointing outward =====

    private static void drawArrow(GuiGraphicsExtractor ctx, float cx, float cy, float radius,
                                   float sinA, float cosA, int alpha, int rgb, float scale) {
        int color = rgba(alpha, rgb);
        int bright = rgba(Math.min(alpha + 50, 255), brighten(rgb, 80));
        float s = scale;
        int px = Math.max(1, Math.round(1.5f * s));

        // Triangle profile: {outward from ring, half-width in tangent direction}
        float[][] rows = {
            {5.5f * s, 0},
            {4.5f * s, 0.8f * s},
            {3.5f * s, 1.6f * s},
            {2.5f * s, 2.2f * s},   // shoulder (widest)
            {1.5f * s, 1.6f * s},
            {0.5f * s, 1.0f * s},
            {-0.5f * s, 0.6f * s},
            {-1.5f * s, 0.3f * s},
        };

        for (float[] row : rows) {
            float outw = row[0];
            float hw = row[1];
            if (hw < 0.5f) {
                fillAt(ctx, cx, cy, sinA, cosA, radius, 0, outw, px, color);
            } else {
                int n = Math.max(3, (int) (hw * 2 / px) + 1);
                for (int j = 0; j < n; j++) {
                    float t = ((float) j / (n - 1)) * 2 - 1;
                    float edgeFade = 1f - 0.25f * Math.abs(t);
                    fillAt(ctx, cx, cy, sinA, cosA, radius, t * hw, outw, px,
                           rgba((int) (alpha * edgeFade), rgb));
                }
            }
        }

        // Bright tip
        fillAt(ctx, cx, cy, sinA, cosA, radius, 0, 6f * s, Math.max(1, Math.round(s)), bright);
        // Bright center spine
        fillAt(ctx, cx, cy, sinA, cosA, radius, 0, 4.5f * s, Math.max(1, Math.round(s)), bright);
        fillAt(ctx, cx, cy, sinA, cosA, radius, 0, 3.5f * s, Math.max(1, Math.round(s)), bright);
        fillAt(ctx, cx, cy, sinA, cosA, radius, 0, 2.5f * s, Math.max(1, Math.round(s)), bright);
    }

    // ===== CHEVRON: V-shape with two arms meeting at an outward apex =====

    private static void drawChevron(GuiGraphicsExtractor ctx, float cx, float cy, float radius,
                                     float sinA, float cosA, int alpha, int rgb, float scale) {
        int color = rgba(alpha, rgb);
        int bright = rgba(Math.min(alpha + 50, 255), brighten(rgb, 80));
        float s = scale;
        int px = Math.max(1, Math.round(1.5f * s));

        int steps = Math.max(5, Math.round(7 * s));
        float apexOutw = 5 * s;
        float armLen = 6 * s;
        float spread = 3.5f * s;

        for (int i = 0; i <= steps; i++) {
            float t = (float) i / steps;
            float outw = apexOutw - t * armLen;
            float tang = t * spread;
            float edgeFade = 1f - t * 0.4f;
            int a = (int) (alpha * edgeFade);
            fillAt(ctx, cx, cy, sinA, cosA, radius, -tang, outw, px, rgba(a, rgb));
            fillAt(ctx, cx, cy, sinA, cosA, radius,  tang, outw, px, rgba(a, rgb));
        }

        // Bright apex
        fillAt(ctx, cx, cy, sinA, cosA, radius, 0, apexOutw + s, Math.max(1, Math.round(s)), bright);
        // Bright inner arm edges
        int brightSteps = steps / 2;
        for (int i = 0; i <= brightSteps; i++) {
            float t = (float) i / steps;
            float outw = apexOutw - t * armLen;
            float tang = t * spread;
            fillAt(ctx, cx, cy, sinA, cosA, radius, -tang, outw, Math.max(1, px - 1), bright);
            fillAt(ctx, cx, cy, sinA, cosA, radius,  tang, outw, Math.max(1, px - 1), bright);
        }
    }

    // ===== DIAMOND: Filled rhombus centered on ring =====

    private static void drawDiamond(GuiGraphicsExtractor ctx, float cx, float cy, float radius,
                                     float sinA, float cosA, int alpha, int rgb, float scale) {
        int color = rgba(alpha, rgb);
        int bright = rgba(Math.min(alpha + 50, 255), brighten(rgb, 80));
        float s = scale;
        int px = Math.max(1, Math.round(1.5f * s));

        float halfH = 4 * s;
        float halfW = 3 * s;
        int steps = Math.max(4, Math.round(halfH * 2));

        for (int i = 0; i <= steps; i++) {
            float t = ((float) i / steps) * 2 - 1;
            float outw = t * halfH;
            float hw = halfW * (1 - Math.abs(t));
            if (hw < 0.5f) {
                fillAt(ctx, cx, cy, sinA, cosA, radius, 0, outw, px, color);
            } else {
                int n = Math.max(1, (int) (hw * 2 / px) + 1);
                for (int j = 0; j < n; j++) {
                    float u = n == 1 ? 0 : ((float) j / (n - 1)) * 2 - 1;
                    fillAt(ctx, cx, cy, sinA, cosA, radius, u * hw, outw, px, color);
                }
            }
        }

        // Bright center
        fillAt(ctx, cx, cy, sinA, cosA, radius, 0, 0, Math.max(1, Math.round(2 * s)), bright);
        // Bright vertical axis highlights
        fillAt(ctx, cx, cy, sinA, cosA, radius, 0, halfH * 0.5f, Math.max(1, Math.round(s)), bright);
        fillAt(ctx, cx, cy, sinA, cosA, radius, 0, -halfH * 0.5f, Math.max(1, Math.round(s)), bright);
    }

    // ===== DOT: Soft circular dot with a small outward directional tick =====

    private static void drawDot(GuiGraphicsExtractor ctx, float cx, float cy, float radius,
                                 float sinA, float cosA, int alpha, int rgb, float scale) {
        int color = rgba(alpha, rgb);
        int bright = rgba(Math.min(alpha + 50, 255), brighten(rgb, 80));
        float s = scale;

        // Main dot
        fillAt(ctx, cx, cy, sinA, cosA, radius, 0, 0, Math.max(3, Math.round(5 * s)), color);
        // Bright center
        fillAt(ctx, cx, cy, sinA, cosA, radius, 0, 0, Math.max(1, Math.round(3 * s)), bright);
        // Outward directional tick
        fillAt(ctx, cx, cy, sinA, cosA, radius, 0, 5 * s,
               Math.max(1, Math.round(1.5f * s)), color);
        fillAt(ctx, cx, cy, sinA, cosA, radius, 0, 4 * s,
               Math.max(1, Math.round(s)), bright);
    }

    // ===== ARC: Tapered arc segment along the ring =====

    private static void drawArc(GuiGraphicsExtractor ctx, float cx, float cy, float radius,
                                 float relAngle, int alpha, int rgb, float scale) {
        float arcSpan = 0.28f;
        int steps = Math.max(5, Math.round(9 * scale));
        int bright = rgba(Math.min(alpha + 60, 255), brighten(rgb, 80));

        for (int i = 0; i < steps; i++) {
            float t = (float) i / (steps - 1) - 0.5f;
            float a = relAngle + t * arcSpan;
            float taper = 1f - Math.abs(t * 2);
            int sz = Math.max(1, Math.round(1 + taper * 3 * scale));
            int pixAlpha = (int) (alpha * (0.4f + 0.6f * taper));
            int px = Math.round(cx + (float) Math.sin(a) * radius);
            int py = Math.round(cy - (float) Math.cos(a) * radius);
            int h = sz / 2;
            ctx.fill(px - h, py - h, px - h + sz, py - h + sz, rgba(pixAlpha, rgb));
        }

        // Bright core
        float sinC = (float) Math.sin(relAngle);
        float cosC = (float) Math.cos(relAngle);
        int bsz = Math.max(1, Math.round(2 * scale));
        int bx = Math.round(cx + sinC * radius);
        int by = Math.round(cy - cosC * radius);
        int bh = bsz / 2;
        ctx.fill(bx - bh, by - bh, bx - bh + bsz, by - bh + bsz, bright);

        // Outward directional tick
        float tickR = radius + 6 * scale;
        int tx = Math.round(cx + sinC * tickR);
        int ty = Math.round(cy - cosC * tickR);
        int tsz = Math.max(1, Math.round(1.5f * scale));
        int th = tsz / 2;
        ctx.fill(tx - th, ty - th, tx - th + tsz, ty - th + tsz, rgba(alpha, rgb));
    }
}
