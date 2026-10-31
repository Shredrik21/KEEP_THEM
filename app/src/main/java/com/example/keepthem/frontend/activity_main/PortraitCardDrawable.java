package com.example.keepthem.frontend.activity_main;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Outline;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.RadialGradient;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.drawable.Drawable;

import androidx.annotation.ColorInt;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import com.example.keepthem.R;
import com.example.keepthem.backend.contact.domain.ConnectionStatus;
import com.example.keepthem.frontend.helpers.ConnectionStatusColorHelper;
import com.example.keepthem.frontend.helpers.StatusTheme;

/**
 * Background of Home's portrait card (spec motion-home-contacts, item 2, toned down by the
 * developer 2026-10-31): surface_card_large, radius 28dp, the neutral 1dp border_strong of the
 * other cards, and a faint light of the person's status colour (6%) only around the ring.
 */
final class PortraitCardDrawable extends Drawable {
    private static final float RADIUS_DP = 28f;
    private static final float BORDER_DP = 1f;
    private static final float GLOW_ALPHA = 0.06f;

    /** Centre of the 88dp ring in the card: 18dp padding + half the ring. */
    private static final float RING_CENTRE_DP = 62f;

    private static final float GLOW_RADIUS_DP = 84f;
    private static final int RGB_MASK = 0x00FFFFFF;

    private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint glow = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint border = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF card = new RectF();
    private final float density;
    private final float radius;
    private final float borderWidth;
    @ColorInt private final int glowColor;

    PortraitCardDrawable(Context context, ConnectionStatus status) {
        density = context.getResources().getDisplayMetrics().density;
        radius = RADIUS_DP * density;
        borderWidth = BORDER_DP * density;
        int ring = ContextCompat.getColor(context, ConnectionStatusColorHelper.of(status));
        glowColor = StatusTheme.withAlpha(ring, GLOW_ALPHA);
        fill.setColor(ContextCompat.getColor(context, R.color.surface_card_large));
        border.setStyle(Paint.Style.STROKE);
        border.setStrokeWidth(borderWidth);
        border.setColor(ContextCompat.getColor(context, R.color.border_strong));
    }

    @Override
    protected void onBoundsChange(@NonNull Rect bounds) {
        card.set(bounds);
        float centre = RING_CENTRE_DP * density;
        glow.setShader(
                new RadialGradient(
                        bounds.left + centre,
                        bounds.top + centre,
                        GLOW_RADIUS_DP * density,
                        new int[] {glowColor, glowColor & RGB_MASK},
                        null,
                        Shader.TileMode.CLAMP));
    }

    @Override
    public void draw(@NonNull Canvas canvas) {
        canvas.drawRoundRect(card, radius, radius, fill);
        canvas.drawRoundRect(card, radius, radius, glow);
        float half = borderWidth / 2f;
        card.inset(half, half);
        canvas.drawRoundRect(card, radius - half, radius - half, border);
        card.inset(-half, -half);
    }

    @Override
    public void getOutline(@NonNull Outline outline) {
        outline.setRoundRect(getBounds(), radius);
    }

    @Override
    public void setAlpha(int alpha) {
        fill.setAlpha(alpha);
        invalidateSelf();
    }

    @Override
    public void setColorFilter(@Nullable ColorFilter colorFilter) {
        fill.setColorFilter(colorFilter);
        invalidateSelf();
    }

    @Override
    public int getOpacity() {
        return PixelFormat.TRANSLUCENT;
    }
}
