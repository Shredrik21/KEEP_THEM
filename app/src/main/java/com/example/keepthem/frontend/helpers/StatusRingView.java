package com.example.keepthem.frontend.helpers;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ArgbEvaluator;
import android.animation.ValueAnimator;
import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.Bitmap;
import android.graphics.BitmapShader;
import android.graphics.BlurMaskFilter;
import android.graphics.Canvas;
import android.graphics.DashPathEffect;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.util.AttributeSet;
import android.util.LruCache;
import android.view.View;
import android.view.animation.PathInterpolator;

import androidx.annotation.ColorInt;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.core.content.res.ResourcesCompat;

import com.example.keepthem.R;
import com.example.keepthem.backend.contact.domain.ConnectionStatus;

/**
 * Status ring of redesign W, used on every screen (spec "Кольцо статуса"). Like an Apple Watch ring
 * backwards in time: closed (HOT/WARM) is success and may glow; a gap opens only when it is time to
 * talk (CHILLY/COLD), and widens with silence ({@link RingArc}). Inside: the initial on a dark
 * disc, a photo, or the days of silence (contact card).
 *
 * <p>The glow needs room around the ring: the ring is inset by {@code app:glowRoom} (8dp by
 * default), so a 44dp ring lives in a 60dp view. The blurred glow is drawn once into a bitmap and
 * cached by colour and size, so list rows never blur in {@code onDraw}.
 */
public class StatusRingView extends View {
    public static final float DEFAULT_GLOW_ROOM_DP = 8f;

    private static final float PHOTO_GAP_DP = 2f;
    private static final float OPEN_PHOTO_ALPHA = 0.8f;
    private static final float INITIAL_SHARE = 0.42f;
    private static final float DAYS_SHARE = 0.33f;
    private static final float CAPTION_SHARE = 0.1f;
    private static final float START_ANGLE = -90f;
    private static final float FULL_CIRCLE = 360f;
    private static final float COLD_TRACK_ALPHA = 0.5f;

    /**
     * Cold track: round dots, one every 5.2 units per 100 units of circumference (2 dash + 3.2
     * gap). The dash is almost zero and the round cap makes it a dot of the track's width, so the
     * 128dp card ring shows dots like the 44dp list ring, not dashes.
     */
    private static final float DOT_STEP_SHARE = 0.052f;

    private static final float DOT_DASH_PX = 0.01f;
    private static final int NUMBER_WEIGHT = 600;
    private static final int DAYS_WEIGHT = 700;

    private static final long CLOSE_MS = 450L;
    private static final float GLOW_FLASH = 0.35f;
    private static final float GLOW_FLASH_GROWTH = 0.1f;
    private static final float SPARK_START = 0.6f;
    private static final float SPARK_TRAVEL_DP = 7f;
    private static final float SPARK_RADIUS_DP = 2f;
    private static final double SPARK_SPREAD = Math.toRadians(40);
    private static final int GLOW_CACHE_SIZE = 24;
    private static final int ALPHA_MAX = 255;

    /** Scale order the colour walks on closing: COLD → CHILLY → WARM → HOT. */
    private static final ConnectionStatus[] SCALE = {
        ConnectionStatus.COLD, ConnectionStatus.CHILLY, ConnectionStatus.WARM, ConnectionStatus.HOT
    };

    private static final LruCache<String, Bitmap> GLOW_CACHE = new LruCache<>(GLOW_CACHE_SIZE);

    private final Paint arcPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint trackPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint discPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint photoPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint glowPaint = new Paint(Paint.FILTER_BITMAP_FLAG);
    private final Paint sparkPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint captionPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final ArgbEvaluator argb = new ArgbEvaluator();
    private final RectF oval = new RectF();
    private final Matrix photoMatrix = new Matrix();
    private final float density;
    private final float glowRoom;
    private final Typeface daysTypeface;

    private ConnectionStatus status = ConnectionStatus.HOT;
    private long daysSilent;
    private int limitDays;
    private float fraction = 1f;
    private RingArc.Glow glow = RingArc.NONE;
    @ColorInt private int ringColor;
    private String initial = "";
    @Nullable private String name;
    @Nullable private Bitmap photo;
    private boolean showDays;
    @Nullable private ValueAnimator closing;

    /** 0..1 while closing; drives the glow flash and the sparks. */
    private float closeProgress = -1f;

    private float trackDashCircumference = -1f;

    public StatusRingView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        density = getResources().getDisplayMetrics().density;
        TypedArray a = context.obtainStyledAttributes(attrs, R.styleable.StatusRingView);
        glowRoom =
                a.getDimension(R.styleable.StatusRingView_glowRoom, DEFAULT_GLOW_ROOM_DP * density);
        showDays = a.getBoolean(R.styleable.StatusRingView_showDays, false);
        a.recycle();

        arcPaint.setStyle(Paint.Style.STROKE);
        arcPaint.setStrokeCap(Paint.Cap.ROUND);
        trackPaint.setStyle(Paint.Style.STROKE);
        discPaint.setColor(ContextCompat.getColor(context, R.color.surface_field));
        sparkPaint.setColor(ContextCompat.getColor(context, R.color.hot_orange_text));
        textPaint.setTypeface(numberTypeface(context));
        daysTypeface =
                Typeface.create(ResourcesCompat.getFont(context, R.font.exo2), DAYS_WEIGHT, true);
        textPaint.setColor(ContextCompat.getColor(context, R.color.primary_text));
        textPaint.setTextAlign(Paint.Align.CENTER);
        captionPaint.setColor(ContextCompat.getColor(context, R.color.secondary_text));
        captionPaint.setTextAlign(Paint.Align.CENTER);
        setStatus(ConnectionStatus.HOT, 0, 0);
    }

    /** Status, days without a talk and the contact's limit; the arc is computed by RingArc. */
    public void setStatus(ConnectionStatus status, long daysSilent, int limitDays) {
        cancelClosing();
        this.status = status;
        this.daysSilent = Math.max(0, daysSilent);
        this.limitDays = limitDays;
        fraction = RingArc.fraction(status, this.daysSilent, limitDays);
        glow = RingArc.glow(status, this.daysSilent);
        setRingColor(ContextCompat.getColor(getContext(), ConnectionStatusColorHelper.of(status)));
        updateDescription();
        invalidate();
    }

    /** Name of the contact: its first letter is drawn inside, the whole name is spoken. */
    public void setInitial(@Nullable String name) {
        this.name = name;
        String trimmed = name == null ? "" : name.trim();
        initial =
                trimmed.isEmpty()
                        ? "?"
                        : new String(Character.toChars(trimmed.codePointAt(0))).toUpperCase();
        updateDescription();
        invalidate();
    }

    /** Photo inside the ring (null = initial); an open ring dims it to 80%. */
    public void setPhoto(@Nullable Bitmap photo) {
        this.photo = photo;
        photoPaint.setShader(
                photo == null
                        ? null
                        : new BitmapShader(photo, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP));
        invalidate();
    }

    /** Contact card: the days of silence and their caption inside instead of the initial. */
    public void setShowDays(boolean showDays) {
        this.showDays = showDays;
        invalidate();
    }

    /**
     * After "Мы пообщались": the arc closes to 100% in 450 ms, its colour walks the scale to
     * hot_orange, two sparks fly from the joint and the glow flashes, then settles to HOT. With
     * system animations off the ring jumps to the end state.
     */
    public void animateClose() {
        cancelClosing();
        if (!ValueAnimator.areAnimatorsEnabled()) {
            setStatus(ConnectionStatus.HOT, 0, limitDays);
            return;
        }
        float fromFraction = fraction;
        int fromIndex = scaleIndex(status);
        ValueAnimator animator = ValueAnimator.ofFloat(0f, 1f);
        animator.setDuration(CLOSE_MS);
        animator.setInterpolator(new PathInterpolator(0.2f, 0.8f, 0.2f, 1f));
        animator.addUpdateListener(
                v -> {
                    float t = (float) v.getAnimatedValue();
                    closeProgress = t;
                    fraction = fromFraction + (1f - fromFraction) * t;
                    setRingColor(scaleColor(fromIndex, t));
                    invalidate();
                });
        animator.addListener(
                new AnimatorListenerAdapter() {
                    private boolean cancelled;

                    @Override
                    public void onAnimationCancel(Animator animation) {
                        cancelled = true;
                    }

                    @Override
                    public void onAnimationEnd(Animator animation) {
                        if (cancelled) return;
                        closing = null;
                        setStatus(ConnectionStatus.HOT, 0, limitDays);
                    }
                });
        closing = animator;
        animator.start();
    }

    @Override
    protected void onDetachedFromWindow() {
        cancelClosing();
        super.onDetachedFromWindow();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        float size = Math.min(getWidth(), getHeight()) - 2 * glowRoom;
        if (size <= 0f) return;
        float cx = getWidth() / 2f;
        float cy = getHeight() / 2f;
        float stroke = RingArc.strokeDp(size / density) * density;
        float radius = size / 2f - stroke / 2f;
        drawGlow(canvas, cx, cy, radius, stroke);
        oval.set(cx - radius, cy - radius, cx + radius, cy + radius);
        arcPaint.setStrokeWidth(stroke);
        if (status == ConnectionStatus.COLD && closeProgress < 0f) {
            drawColdTrack(canvas, radius, stroke);
        }
        if (fraction >= 1f) {
            canvas.drawCircle(cx, cy, radius, arcPaint);
        } else {
            canvas.drawArc(oval, START_ANGLE, FULL_CIRCLE * fraction, false, arcPaint);
        }
        float inner = radius - stroke / 2f - PHOTO_GAP_DP * density;
        drawInside(canvas, cx, cy, inner);
        drawSparks(canvas, cx, cy - radius);
    }

    private void drawGlow(Canvas canvas, float cx, float cy, float radius, float stroke) {
        RingArc.Glow shown = glow;
        float alpha = glow.alpha;
        float scale = 1f;
        int color = ringColor;
        if (closeProgress >= 0f) {
            // The flash: the HOT-today glow grows in, overshoots and settles.
            shown = RingArc.glow(ConnectionStatus.HOT, 0);
            float flash = (float) Math.sin(Math.PI * closeProgress);
            alpha = Math.min(1f, closeProgress + GLOW_FLASH * flash);
            scale = 1f + GLOW_FLASH_GROWTH * flash;
            color = ContextCompat.getColor(getContext(), R.color.hot_orange);
        }
        if (!shown.isVisible()) return;
        Bitmap bitmap = glowBitmap(color, radius, stroke, shown.radiusDp * density);
        glowPaint.setAlpha(Math.round(alpha * ALPHA_MAX));
        canvas.save();
        canvas.scale(scale, scale, cx, cy);
        canvas.drawBitmap(
                bitmap, cx - bitmap.getWidth() / 2f, cy - bitmap.getHeight() / 2f, glowPaint);
        canvas.restore();
    }

    /** Blurred ring drawn once per colour and size, then reused by every row. */
    private static Bitmap glowBitmap(int color, float radius, float stroke, float blur) {
        String key = color + "|" + Math.round(radius) + "|" + Math.round(stroke) + "|" + blur;
        Bitmap cached = GLOW_CACHE.get(key);
        if (cached != null) return cached;
        int side = (int) Math.ceil(2 * (radius + stroke + 2 * blur));
        Bitmap bitmap = Bitmap.createBitmap(side, side, Bitmap.Config.ARGB_8888);
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(stroke);
        paint.setColor(color);
        paint.setMaskFilter(new BlurMaskFilter(blur, BlurMaskFilter.Blur.NORMAL));
        new Canvas(bitmap).drawCircle(side / 2f, side / 2f, radius, paint);
        GLOW_CACHE.put(key, bitmap);
        return bitmap;
    }

    private void drawColdTrack(Canvas canvas, float radius, float stroke) {
        float circumference = (float) (2 * Math.PI * radius);
        if (circumference != trackDashCircumference) {
            trackDashCircumference = circumference;
            trackPaint.setPathEffect(
                    new DashPathEffect(
                            new float[] {DOT_DASH_PX, circumference * DOT_STEP_SHARE - DOT_DASH_PX},
                            0f));
        }
        trackPaint.setStrokeCap(Paint.Cap.ROUND);
        trackPaint.setStrokeWidth(stroke / 2f);
        trackPaint.setColor(StatusTheme.withAlpha(ringColor, COLD_TRACK_ALPHA));
        canvas.drawOval(oval, trackPaint);
    }

    private void drawInside(Canvas canvas, float cx, float cy, float inner) {
        if (inner <= 0f) return;
        if (photo != null && !showDays) {
            drawPhoto(canvas, cx, cy, inner);
            return;
        }
        canvas.drawCircle(cx, cy, inner, discPaint);
        if (showDays) {
            drawDays(canvas, cx, cy, inner * 2f);
            return;
        }
        textPaint.setTextSize(inner * 2f * INITIAL_SHARE);
        float baseline = cy - (textPaint.descent() + textPaint.ascent()) / 2f;
        canvas.drawText(initial, cx, baseline, textPaint);
    }

    private void drawPhoto(Canvas canvas, float cx, float cy, float inner) {
        float scale = 2 * inner / Math.min(photo.getWidth(), photo.getHeight());
        photoMatrix.setScale(scale, scale);
        photoMatrix.postTranslate(
                cx - photo.getWidth() * scale / 2f, cy - photo.getHeight() * scale / 2f);
        photoPaint.getShader().setLocalMatrix(photoMatrix);
        boolean open = !RingArc.isClosed(status) && closeProgress < 0f;
        photoPaint.setAlpha(Math.round((open ? OPEN_PHOTO_ALPHA : 1f) * ALPHA_MAX));
        canvas.drawCircle(cx, cy, inner, photoPaint);
    }

    private void drawDays(Canvas canvas, float cx, float cy, float size) {
        long days = closeProgress >= 0f ? 0 : daysSilent;
        String caption =
                days == 0
                        ? getContext().getString(R.string.ring_today)
                        : RuPlurals.word(getContext(), R.array.ring_days_caption, days);
        // Days of silence: Exo 2 Bold Italic like TextAppearance.KeepThem.Number.
        Typeface initials = textPaint.getTypeface();
        textPaint.setTypeface(daysTypeface);
        textPaint.setTextSize(size * DAYS_SHARE);
        captionPaint.setTextSize(size * CAPTION_SHARE);
        float numberHeight = textPaint.descent() - textPaint.ascent();
        float captionHeight = captionPaint.descent() - captionPaint.ascent();
        float top = cy - (numberHeight + captionHeight) / 2f;
        canvas.drawText(String.valueOf(days), cx, top - textPaint.ascent(), textPaint);
        canvas.drawText(caption, cx, top + numberHeight - captionPaint.ascent(), captionPaint);
        textPaint.setTypeface(initials);
    }

    /** Two sparks fly out from the joint at 12 o'clock during the last part of closing. */
    private void drawSparks(Canvas canvas, float jointX, float jointY) {
        if (closeProgress < SPARK_START) return;
        float s = (closeProgress - SPARK_START) / (1f - SPARK_START);
        float travel = SPARK_TRAVEL_DP * density * s;
        sparkPaint.setAlpha(Math.round((1f - s) * ALPHA_MAX));
        float r = SPARK_RADIUS_DP * density * (1f - s / 2f);
        for (int side = -1; side <= 1; side += 2) {
            double angle = -Math.PI / 2 + side * SPARK_SPREAD;
            canvas.drawCircle(
                    jointX + (float) Math.cos(angle) * travel,
                    jointY + (float) Math.sin(angle) * travel,
                    r,
                    sparkPaint);
        }
    }

    private void cancelClosing() {
        ValueAnimator running = closing;
        closing = null;
        closeProgress = -1f;
        if (running != null) running.cancel();
    }

    private void setRingColor(@ColorInt int color) {
        ringColor = color;
        arcPaint.setColor(color);
    }

    private void updateDescription() {
        Context context = getContext();
        String days = RuPlurals.format(context, R.array.ring_days_silence, daysSilent);
        String label = context.getString(StatusCopy.label(status));
        setContentDescription(
                name == null
                        ? context.getString(R.string.ring_description, label, days)
                        : context.getString(R.string.ring_description_named, name, label, days));
    }

    /** Colour at {@code t} of the walk from the scale stop {@code from} to HOT. */
    @ColorInt
    private int scaleColor(int from, float t) {
        float position = from + (SCALE.length - 1 - from) * t;
        int segment = Math.min(SCALE.length - 2, (int) position);
        float local = position - segment;
        int a =
                ContextCompat.getColor(
                        getContext(), ConnectionStatusColorHelper.of(SCALE[segment]));
        int b =
                ContextCompat.getColor(
                        getContext(), ConnectionStatusColorHelper.of(SCALE[segment + 1]));
        return (int) argb.evaluate(local, a, b);
    }

    private static int scaleIndex(ConnectionStatus status) {
        for (int i = 0; i < SCALE.length; i++) {
            if (SCALE[i] == status) return i;
        }
        return SCALE.length - 1;
    }

    private static Typeface numberTypeface(Context context) {
        Typeface family = ResourcesCompat.getFont(context, R.font.exo2);
        return Typeface.create(family, NUMBER_WEIGHT, false);
    }
}
