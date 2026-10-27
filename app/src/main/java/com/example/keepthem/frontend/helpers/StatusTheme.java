package com.example.keepthem.frontend.helpers;

import android.content.Context;

import androidx.annotation.ColorInt;
import androidx.core.content.ContextCompat;

import com.example.keepthem.backend.contact.domain.ConnectionStatus;

/**
 * A whole screen in the colour of a status (redesign W, contact card): every tint is built from the
 * one status RGB of {@link ConnectionStatusColorHelper}, so the screen can flow from one status to
 * another. Alphas are the spec's starting values; the Designer tunes them on AMOLED.
 */
public final class StatusTheme {
    static final float HAZE_ALPHA = 0.16f;
    static final float TINT_ALPHA = 0.03f;
    static final float TILE_ALPHA = 0.05f;
    static final float BORDER_ALPHA = 0.28f;
    static final float PILL_ALPHA = 0.13f;

    private static final int RGB_MASK = 0x00FFFFFF;
    private static final int ALPHA_SHIFT = 24;
    private static final int ALPHA_MAX = 255;

    /** Ring, dot and progress: the status colour itself. */
    @ColorInt public final int ring;

    /** Text, icons and links on dark: the light variant of the status colour. */
    @ColorInt public final int text;

    /** Centre of the radial haze behind the ring (fades to transparent). */
    @ColorInt public final int haze;

    /** Tint laid over the screen background. */
    @ColorInt public final int tint;

    /** Background of channel tiles and cards. */
    @ColorInt public final int tile;

    /** Borders of tiles and cards. */
    @ColorInt public final int border;

    /** Background of the status pill. */
    @ColorInt public final int pill;

    private StatusTheme(@ColorInt int ring, @ColorInt int text) {
        this.ring = ring;
        this.text = text;
        haze = withAlpha(ring, HAZE_ALPHA);
        tint = withAlpha(ring, TINT_ALPHA);
        tile = withAlpha(ring, TILE_ALPHA);
        border = withAlpha(ring, BORDER_ALPHA);
        pill = withAlpha(ring, PILL_ALPHA);
    }

    public static StatusTheme of(Context context, ConnectionStatus status) {
        return from(
                ContextCompat.getColor(context, ConnectionStatusColorHelper.of(status)),
                ContextCompat.getColor(context, ConnectionStatusColorHelper.textOf(status)));
    }

    /** Theme from raw colours; also used while a screen flows between two statuses. */
    public static StatusTheme from(@ColorInt int ring, @ColorInt int text) {
        return new StatusTheme(ring, text);
    }

    /** The colour's RGB with the given opacity 0..1 (its own alpha is replaced). */
    @ColorInt
    public static int withAlpha(@ColorInt int color, float alpha) {
        int a = Math.round(Math.max(0f, Math.min(1f, alpha)) * ALPHA_MAX);
        return (a << ALPHA_SHIFT) | (color & RGB_MASK);
    }
}
