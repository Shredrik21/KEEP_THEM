package com.example.keepthem.frontend.helpers;

import com.example.keepthem.backend.contact.domain.ConnectionStatus;

/**
 * Pure geometry of {@link StatusRingView} (redesign W): how much of the ring is drawn, how thick it
 * is and how it glows. A closed ring (HOT/WARM) is full; an open one (CHILLY/COLD) loses arc as
 * silence grows: {@code max(0.15, 1 - daysSilent / (2 * limit))}, and COLD is capped at 0.35.
 */
public final class RingArc {
    static final float MIN_OPEN = 0.15f;
    static final float MAX_COLD = 0.35f;
    private static final float SILENCE_SPAN = 2f;

    /** Stroke by ring size (spec): 44dp → 4dp, 60dp → 5dp, 128dp → 3.5dp. */
    private static final float LARGE_RING_DP = 100f;

    private static final float MEDIUM_RING_DP = 56f;
    private static final float LARGE_STROKE_DP = 3.5f;
    private static final float MEDIUM_STROKE_DP = 5f;
    private static final float SMALL_STROKE_DP = 4f;
    private static final float SMALL_RING_DP = 44f;
    private static final float MIN_STROKE_DP = 2.5f;

    public static final Glow NONE = new Glow(0f, 0f);

    private RingArc() {}

    /** Share of the circle the arc covers, 0.15..1. */
    public static float fraction(ConnectionStatus status, long daysSilent, int limitDays) {
        if (isClosed(status)) return 1f;
        if (limitDays <= 0) return MIN_OPEN;
        float open = 1f - Math.max(0L, daysSilent) / (SILENCE_SPAN * limitDays);
        float share = Math.max(MIN_OPEN, Math.min(1f, open));
        return status == ConnectionStatus.COLD ? Math.min(MAX_COLD, share) : share;
    }

    /** HOT and WARM: the ring is closed; CHILLY and COLD are "open" and call for a talk. */
    public static boolean isClosed(ConnectionStatus status) {
        return status == ConnectionStatus.HOT || status == ConnectionStatus.WARM;
    }

    /** Ring stroke in dp for a ring of {@code sizeDp}. */
    public static float strokeDp(float sizeDp) {
        if (sizeDp >= LARGE_RING_DP) return LARGE_STROKE_DP;
        if (sizeDp >= MEDIUM_RING_DP) return MEDIUM_STROKE_DP;
        return Math.max(MIN_STROKE_DP, SMALL_STROKE_DP * sizeDp / SMALL_RING_DP);
    }

    /** Glow around the ring; {@link #NONE} for open rings. */
    public static Glow glow(ConnectionStatus status, long daysSilent) {
        switch (status) {
            case HOT:
                return daysSilent <= 0 ? Glow.HOT_TODAY : Glow.HOT;
            case WARM:
                return Glow.WARM;
            default:
                return NONE;
        }
    }

    /** Glow radius in dp and opacity 0..1. */
    public static final class Glow {
        static final Glow HOT_TODAY = new Glow(7f, 1f);
        static final Glow HOT = new Glow(4f, 0.7f);
        static final Glow WARM = new Glow(3f, 0.55f);

        public final float radiusDp;
        public final float alpha;

        Glow(float radiusDp, float alpha) {
            this.radiusDp = radiusDp;
            this.alpha = alpha;
        }

        public boolean isVisible() {
            return radiusDp > 0f && alpha > 0f;
        }
    }
}
