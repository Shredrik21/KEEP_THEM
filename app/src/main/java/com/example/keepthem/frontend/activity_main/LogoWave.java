package com.example.keepthem.frontend.activity_main;

/**
 * Pure maths of the "Победная" logo wave ({@link WaveLogoView}): how high a letter is at a moment
 * of its hop, when the wave reaches a letter, and which colour of the status scale a letter takes.
 */
final class LogoWave {
    /** Delay between neighbouring letters, ms. */
    static final long STAGGER_MS = 45L;

    /** One letter's hop from take-off to rest, ms. */
    static final long HOP_MS = 520L;

    /** A letter's colour change after the wave reaches it, ms. */
    static final long INK_MS = 260L;

    /** Each tap moves the colours one status along the scale. */
    static final float SHIFT_STEP = 1f / 3f;

    private LogoWave() {}

    /**
     * Height of a hop at {@code u} (0 take-off, 1 rest) as a share of the full height: up fast, a
     * small dip below the line when it lands, a little bounce, then still.
     */
    static float hop(float u) {
        if (u <= 0f || u >= 1f) return 0f;
        float fade = 1f - u;
        return (float) Math.sin(Math.PI * 2.5 * u) * fade * fade;
    }

    /** Moment the wave from letter {@code origin} reaches letter {@code index}, ms. */
    static long reachMs(int index, int origin) {
        return Math.abs(index - origin) * STAGGER_MS;
    }

    /** Length of a whole wave over {@code count} letters started at {@code origin}, ms. */
    static long durationMs(int count, int origin) {
        int far = Math.max(origin, count - 1 - origin);
        return far * STAGGER_MS + Math.max(HOP_MS, INK_MS);
    }

    /**
     * Colour of letter {@code index} of {@code count} when the scale is shifted by {@code shift}:
     * the scale runs over the word left to right and goes back and forth past its ends, so taps
     * roll HOT → COLD → HOT through the letters without a jump.
     */
    static int colorAt(int index, int count, float shift, int[] scale) {
        float at = (count <= 1 ? 0f : (float) index / (count - 1)) + shift;
        float bounced = Math.abs(at - 2f * (float) Math.floor(at / 2f + 0.5f));
        return scaleAt(scale, bounced);
    }

    static int scaleAt(int[] scale, float at) {
        int last = scale.length - 1;
        float scaled = Math.max(0f, Math.min(1f, at)) * last;
        int i = Math.min(last - 1, (int) scaled);
        return lerp(scale[i], scale[i + 1], scaled - i);
    }

    static int lerp(int from, int to, float t) {
        int a = channel(from, to, t, 24);
        int r = channel(from, to, t, 16);
        int g = channel(from, to, t, 8);
        int b = channel(from, to, t, 0);
        return (a << 24) | (r << 16) | (g << 8) | b;
    }

    private static int channel(int from, int to, float t, int shift) {
        int x = (from >>> shift) & 0xFF;
        int y = (to >>> shift) & 0xFF;
        return Math.round(x + (y - x) * t);
    }
}
