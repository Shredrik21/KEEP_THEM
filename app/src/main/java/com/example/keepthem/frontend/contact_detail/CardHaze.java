package com.example.keepthem.frontend.contact_detail;

import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.RadialGradient;
import android.graphics.Shader;
import android.graphics.drawable.Drawable;

import androidx.annotation.ColorInt;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.graphics.ColorUtils;

/**
 * Background of the W contact card: the screen colour with a 3% status tint and a radial haze of
 * the status colour centred on the ring (canvas: ellipse 300×260 at the ring, fading out at 70%).
 * Colours change on every frame while the card flows from one status to another.
 */
final class CardHaze extends Drawable {
    private static final float RADIUS_X_DP = 300f;
    private static final float RADIUS_Y_DP = 260f;
    private static final float FADE_END = 0.7f;
    private static final int RGB_MASK = 0x00FFFFFF;

    private final Paint haze = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Matrix squash = new Matrix();
    private final float density;
    @ColorInt private final int base;
    @ColorInt private int background;
    @ColorInt private int hazeColor;
    private float centerX;
    private float centerY;

    CardHaze(float density, @ColorInt int base) {
        this.density = density;
        this.base = base;
        background = base;
    }

    /** Status colours of {@link com.example.keepthem.frontend.helpers.StatusTheme}. */
    void setColors(@ColorInt int tint, @ColorInt int hazeColor) {
        background = ColorUtils.compositeColors(tint, base);
        if (this.hazeColor != hazeColor) {
            this.hazeColor = hazeColor;
            updateShader();
        }
        invalidateSelf();
    }

    /** Centre of the ring in this drawable's coordinates. */
    void setCenter(float x, float y) {
        if (x == centerX && y == centerY) return;
        centerX = x;
        centerY = y;
        updateShader();
        invalidateSelf();
    }

    private void updateShader() {
        RadialGradient gradient =
                new RadialGradient(
                        centerX,
                        centerY,
                        RADIUS_X_DP * density,
                        new int[] {hazeColor, hazeColor & RGB_MASK},
                        new float[] {0f, FADE_END},
                        Shader.TileMode.CLAMP);
        squash.setScale(1f, RADIUS_Y_DP / RADIUS_X_DP, centerX, centerY);
        gradient.setLocalMatrix(squash);
        haze.setShader(gradient);
    }

    @Override
    public void draw(@NonNull Canvas canvas) {
        canvas.drawColor(background);
        canvas.drawRect(getBounds(), haze);
    }

    @Override
    public void setAlpha(int alpha) {
        haze.setAlpha(alpha);
    }

    @Override
    public void setColorFilter(@Nullable ColorFilter colorFilter) {
        haze.setColorFilter(colorFilter);
    }

    @Override
    public int getOpacity() {
        return PixelFormat.OPAQUE;
    }
}
