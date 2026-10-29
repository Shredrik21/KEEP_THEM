package com.example.keepthem.frontend.activity_contacts;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BlurMaskFilter;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.drawable.Drawable;
import android.util.LruCache;

import androidx.annotation.ColorInt;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import com.example.keepthem.R;
import com.example.keepthem.backend.contact.domain.ConnectionStatus;
import com.example.keepthem.frontend.helpers.ConnectionStatusColorHelper;
import com.example.keepthem.frontend.helpers.StatusTheme;

/**
 * Card of a contact row in the status colour (spec "Свечение закрытых"): HOT has a 45% border, an
 * 8% warm sheen from the left and a 22dp halo; WARM 35%, 6%, 18dp; CHILLY only a 35% border; COLD
 * sits on a surface darker than the others. The card is inset inside the drawable's bounds; the
 * blurred halo is drawn once per colour and size into an ALPHA_8 mask, reused by every row, and
 * painted by {@link HaloDecoration} under the list rather than in {@link #draw}.
 */
final class GlowCardDrawable extends Drawable {
    private static final float RADIUS_DP = 18f;
    private static final float BORDER_DP = 1f;
    private static final float HALO_SPREAD_DP = -10f;
    private static final float HALO_ALPHA = 0.8f;
    private static final float SHEEN_END = 0.6f;
    private static final int HALO_CACHE_SIZE = 6;
    private static final int ALPHA_MAX = 255;

    private static final LruCache<String, Bitmap> HALO_CACHE = new LruCache<>(HALO_CACHE_SIZE);

    private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint sheen = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint border = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint halo = new Paint(Paint.FILTER_BITMAP_FLAG);
    private final RectF card = new RectF();
    private final float density;
    private final float insetX;
    private final float insetY;
    private final Look look;
    @ColorInt private final int ring;
    @Nullable private Bitmap haloMask;

    GlowCardDrawable(Context context, ConnectionStatus status, float insetX, float insetY) {
        density = context.getResources().getDisplayMetrics().density;
        this.insetX = insetX;
        this.insetY = insetY;
        look = Look.of(status);
        ring = ContextCompat.getColor(context, ConnectionStatusColorHelper.of(status));
        fill.setColor(
                ContextCompat.getColor(
                        context,
                        status == ConnectionStatus.COLD
                                ? R.color.surface_cold
                                : R.color.surface_low));
        border.setStyle(Paint.Style.STROKE);
        border.setStrokeWidth(BORDER_DP * density);
        border.setColor(
                status == ConnectionStatus.COLD
                        ? ContextCompat.getColor(context, R.color.tab_divider)
                        : StatusTheme.withAlpha(ring, look.borderAlpha));
        halo.setColor(StatusTheme.withAlpha(ring, HALO_ALPHA));
    }

    @Override
    protected void onBoundsChange(@NonNull Rect bounds) {
        card.set(
                bounds.left + insetX,
                bounds.top + insetY,
                bounds.right - insetX,
                bounds.bottom - insetY);
        if (look.sheenAlpha > 0f) {
            sheen.setShader(
                    new LinearGradient(
                            card.left,
                            0f,
                            card.left + card.width() * SHEEN_END,
                            0f,
                            StatusTheme.withAlpha(ring, look.sheenAlpha),
                            StatusTheme.withAlpha(ring, 0f),
                            Shader.TileMode.CLAMP));
        }
        haloMask = look.haloDp > 0f ? haloMask(card.width(), card.height()) : null;
    }

    /**
     * The halo, in the drawable's coordinates. {@link HaloDecoration} calls it under all rows, so a
     * halo is neither cut by its row's bounds nor laid over the next card (bug 29.10 #2).
     */
    void drawHalo(@NonNull Canvas canvas, float alpha) {
        if (haloMask == null) return;
        halo.setAlpha(Math.round(HALO_ALPHA * alpha * ALPHA_MAX));
        canvas.drawBitmap(
                haloMask,
                card.centerX() - haloMask.getWidth() / 2f,
                card.centerY() - haloMask.getHeight() / 2f,
                halo);
    }

    @Override
    public void draw(@NonNull Canvas canvas) {
        float radius = RADIUS_DP * density;
        canvas.drawRoundRect(card, radius, radius, fill);
        if (look.sheenAlpha > 0f) canvas.drawRoundRect(card, radius, radius, sheen);
        float half = border.getStrokeWidth() / 2f;
        card.inset(half, half);
        canvas.drawRoundRect(card, radius - half, radius - half, border);
        card.inset(-half, -half);
    }

    /** Card shrunk by the spread and blurred by the halo radius, like CSS "0 0 22px -10px". */
    private Bitmap haloMask(float width, float height) {
        float blur = look.haloDp * density;
        float spread = HALO_SPREAD_DP * density;
        String key = Math.round(width) + "x" + Math.round(height) + "|" + blur;
        Bitmap cached = HALO_CACHE.get(key);
        if (cached != null) return cached;
        int pad = (int) Math.ceil(2 * blur);
        Bitmap mask =
                Bitmap.createBitmap(
                        Math.round(width) + 2 * pad,
                        Math.round(height) + 2 * pad,
                        Bitmap.Config.ALPHA_8);
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setMaskFilter(new BlurMaskFilter(blur, BlurMaskFilter.Blur.NORMAL));
        RectF shape = new RectF(pad, pad, pad + width, pad + height);
        shape.inset(-spread, -spread);
        float radius = Math.max(0f, RADIUS_DP * density + spread);
        new Canvas(mask).drawRoundRect(shape, radius, radius, paint);
        HALO_CACHE.put(key, mask);
        return mask;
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

    /** Border, sheen and halo of one status. */
    private static final class Look {
        static final Look HOT = new Look(0.45f, 0.08f, 22f);
        static final Look WARM = new Look(0.35f, 0.06f, 18f);
        static final Look CHILLY = new Look(0.35f, 0f, 0f);
        static final Look COLD = new Look(1f, 0f, 0f);

        final float borderAlpha;
        final float sheenAlpha;
        final float haloDp;

        Look(float borderAlpha, float sheenAlpha, float haloDp) {
            this.borderAlpha = borderAlpha;
            this.sheenAlpha = sheenAlpha;
            this.haloDp = haloDp;
        }

        static Look of(ConnectionStatus status) {
            switch (status) {
                case HOT:
                    return HOT;
                case WARM:
                    return WARM;
                case CHILLY:
                    return CHILLY;
                default:
                    return COLD;
            }
        }
    }
}
