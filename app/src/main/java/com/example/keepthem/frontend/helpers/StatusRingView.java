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
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.os.SystemClock;
import android.util.AttributeSet;
import android.util.LruCache;
import android.view.HapticFeedbackConstants;
import android.view.View;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.view.animation.DecelerateInterpolator;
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
 * cached by colour and size, so list rows never blur in {@code onDraw}. The glow never grows past
 * the view's edge: with little room it gets narrower instead of being cut square by the bounds.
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
     * Cold track: 19 round dots (one per ~5.2% of the circumference) at equal angles from 12
     * o'clock, so the gaps never drift; dots under the arc and next to its caps are skipped.
     */
    private static final int TRACK_DOTS = 19;

    private static final int NUMBER_WEIGHT = 600;
    private static final int DAYS_WEIGHT = 700;

    /** Whole closing: the arc runs to the joint, then the ring blooms. Callers wait this long. */
    public static final long CLOSE_MS = 800L;

    /** Entrance: the arc draws itself from 0 to its length ({@link #playIn}). */
    public static final long REVEAL_MS = 620L;

    /** Hold to talk: the arc closes under a held finger ({@link #holdClose}). */
    public static final long HOLD_MS = 600L;

    private static final long ROLL_BACK_MS = 200L;
    private static final float HOLD_GROWTH = 0.06f;
    private static final float HOLD_STROKE_EXTRA_DP = 1.5f;
    private static final long CHECK_MS = 700L;
    private static final float CHECK_SHARE = 0.45f;
    private static final float CHECK_STROKE_SHARE = 0.12f;
    private static final float BIG_RING_DP = 68f;
    private static final float MARK_DP = 18f;
    private static final float MARK_BIG_DP = 20f;
    private static final float MARK_EDGE_DP = 2f;
    private static final float MARK_BELL_DP = 11f;
    private static final double MARK_ANGLE = 45.0;
    private static final long HINT_MS = 900L;
    private static final float HINT_SHARE = 0.35f;

    /** Share of {@link #CLOSE_MS} the arc takes to reach the joint. */
    private static final float ARC_SHARE = 0.55f;

    /** The bloom starts a little before the arc lands, so the two read as one gesture. */
    private static final float BLOOM_START = 0.47f;

    private static final float GLOW_FLASH = 0.45f;
    private static final float GLOW_FLASH_GROWTH = 0.12f;
    private static final float RING_PULSE = 0.06f;
    private static final float WAVE_ALPHA = 0.6f;
    private static final float WAVE_THINNING = 0.75f;
    private static final float HEAD_HALO_ALPHA = 0.35f;
    private static final float HEAD_HALO_SCALE = 1.6f;
    private static final float HEAD_CORE_SCALE = 0.55f;
    private static final float HEAD_FADE_IN = 3f;
    private static final float EDGE_DP = 1f;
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
    private final Paint headPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint wavePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint captionPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint holdPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint checkPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path checkPath = new Path();
    @Nullable private HoldProgressListener holdProgressListener;

    /** Uptime until which ✓ stands in place of the initial. */
    private long checkUntil;

    private final Paint markPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint markEdgePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    @Nullable private final Drawable bell;
    private boolean reminderMark;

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

    /** 0..1 while closing; drives the arc, the glow flash and the bloom. */
    private float closeProgress = -1f;

    /** 0..1 while the ring draws itself in on a page entrance ({@link #playIn}); 1 at rest. */
    private float reveal = 1f;

    @Nullable private ValueAnimator revealing;

    /** 0..1: how far a held finger has closed the ring ({@link #holdClose}); 0 at rest. */
    private float holdProgress;

    @Nullable private ValueAnimator holding;

    private boolean landed;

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
        trackPaint.setStyle(Paint.Style.FILL);
        discPaint.setColor(ContextCompat.getColor(context, R.color.surface_field));
        headPaint.setColor(ContextCompat.getColor(context, R.color.hot_orange_text));
        wavePaint.setStyle(Paint.Style.STROKE);
        wavePaint.setColor(ContextCompat.getColor(context, R.color.hot_orange));
        textPaint.setTypeface(numberTypeface(context));
        daysTypeface =
                Typeface.create(ResourcesCompat.getFont(context, R.font.exo2), DAYS_WEIGHT, true);
        textPaint.setColor(ContextCompat.getColor(context, R.color.primary_text));
        textPaint.setTextAlign(Paint.Align.CENTER);
        captionPaint.setColor(ContextCompat.getColor(context, R.color.secondary_text));
        captionPaint.setTextAlign(Paint.Align.CENTER);
        int white = ContextCompat.getColor(context, R.color.primary_text);
        holdPaint.setStyle(Paint.Style.STROKE);
        holdPaint.setStrokeCap(Paint.Cap.ROUND);
        holdPaint.setColor(white);
        checkPaint.setStyle(Paint.Style.STROKE);
        checkPaint.setStrokeCap(Paint.Cap.ROUND);
        checkPaint.setStrokeJoin(Paint.Join.ROUND);
        checkPaint.setColor(white);
        markPaint.setColor(ContextCompat.getColor(context, R.color.hot_orange));
        int page = ContextCompat.getColor(context, R.color.background);
        markEdgePaint.setColor(page);
        Drawable icon = ContextCompat.getDrawable(context, R.drawable.ic_bell);
        bell = icon == null ? null : icon.mutate();
        if (bell != null) bell.setTint(page);
        setStatus(ConnectionStatus.HOT, 0, 0);
    }

    /** Status, days without a talk and the contact's limit; the arc is computed by RingArc. */
    public void setStatus(ConnectionStatus status, long daysSilent, int limitDays) {
        cancelClosing();
        stopHold();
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
     * After "Мы пообщались" ({@link #CLOSE_MS}): a light leads the arc to the joint while its
     * colour walks the scale to hot_orange; on landing the phone ticks, the ring pulses once, a
     * thin wave rolls out from it and the glow flares, then settles to HOT. With system animations
     * off the ring jumps to the end state.
     */
    public void animateClose() {
        // A ring closed by a held finger is already whole and hot_orange: only the bloom is left.
        boolean held = holdProgress >= 1f;
        cancelClosing();
        cancelReveal();
        stopHold();
        if (!ValueAnimator.areAnimatorsEnabled()) {
            setStatus(ConnectionStatus.HOT, 0, limitDays);
            return;
        }
        float fromFraction = held ? 1f : fraction;
        int fromIndex = held ? SCALE.length - 1 : scaleIndex(status);
        PathInterpolator arcEase = new PathInterpolator(0.45f, 0f, 0.2f, 1f);
        // The hold already ticked on closing.
        landed = held;
        ValueAnimator animator = ValueAnimator.ofFloat(0f, 1f);
        animator.setDuration(CLOSE_MS);
        animator.setInterpolator(null);
        animator.addUpdateListener(
                v -> {
                    float t = v.getAnimatedFraction();
                    closeProgress = t;
                    float arc = arcEase.getInterpolation(Math.min(1f, t / ARC_SHARE));
                    fraction = fromFraction + (1f - fromFraction) * arc;
                    setRingColor(scaleColor(fromIndex, arc));
                    if (!landed && t >= ARC_SHARE) {
                        landed = true;
                        performHapticFeedback(HapticFeedbackConstants.CONFIRM);
                    }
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

    /**
     * Page entrance (spec motion-home-contacts): after {@code delayMs} the arc draws itself from 12
     * o'clock to its length and the glow fades in with it ({@link #REVEAL_MS}, decelerate). The
     * ring stays empty until then. With system animations off nothing moves.
     */
    public void playIn(long delayMs) {
        playIn(delayMs, 0f);
    }

    /**
     * Like {@link #playIn(long)}, but the arc starts at {@code from} (0..1) of its length: the soft
     * redraw on an ordinary return to a page, where the ring never disappears.
     */
    public void playIn(long delayMs, float from) {
        cancelReveal();
        if (!ValueAnimator.areAnimatorsEnabled() || closing != null) return;
        ValueAnimator animator = ValueAnimator.ofFloat(from, 1f);
        animator.setDuration(REVEAL_MS);
        animator.setStartDelay(delayMs);
        animator.setInterpolator(new DecelerateInterpolator());
        animator.addUpdateListener(
                a -> {
                    reveal = (float) a.getAnimatedValue();
                    invalidate();
                });
        revealing = animator;
        reveal = from;
        invalidate();
        animator.start();
    }

    /**
     * A finger is held on the row (spec motion-home-contacts, hold to talk): the arc grows from its
     * length to the whole circle over {@link #HOLD_MS} while its colour walks the scale to
     * hot_orange; when it closes the phone ticks and {@code onClosed} runs. With system animations
     * off nothing is drawn and {@code onClosed} runs after the same time.
     */
    public void holdClose(Runnable onClosed) {
        if (closing != null) return;
        cancelReveal();
        if (holding != null) holding.cancel();
        if (!ValueAnimator.areAnimatorsEnabled()) {
            Runnable close =
                    () -> {
                        holding = null;
                        holdProgress = 1f;
                        performHapticFeedback(HapticFeedbackConstants.CONFIRM);
                        showCheck();
                        onClosed.run();
                    };
            ValueAnimator wait = ValueAnimator.ofFloat(0f, 1f);
            holding = wait;
            postDelayed(
                    () -> {
                        if (holding == wait) close.run();
                    },
                    HOLD_MS);
            return;
        }
        ValueAnimator animator = ValueAnimator.ofFloat(holdProgress, 1f);
        animator.setDuration(Math.round(HOLD_MS * (1f - holdProgress)));
        animator.setInterpolator(new PathInterpolator(0.3f, 0f, 0.4f, 1f));
        animator.addUpdateListener(a -> showHold((float) a.getAnimatedValue()));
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
                        holding = null;
                        performHapticFeedback(HapticFeedbackConstants.CONFIRM);
                        showCheck();
                        onClosed.run();
                    }
                });
        holding = animator;
        animator.start();
    }

    /** The finger left before the ring closed: the arc rolls back to its length. */
    public void releaseHold() {
        if (holding != null) holding.cancel();
        holding = null;
        if (holdProgress <= 0f || holdProgress >= 1f) return;
        if (!ValueAnimator.areAnimatorsEnabled()) {
            showHold(0f);
            return;
        }
        ValueAnimator animator = ValueAnimator.ofFloat(holdProgress, 0f);
        animator.setDuration(ROLL_BACK_MS);
        animator.setInterpolator(new DecelerateInterpolator());
        animator.addUpdateListener(a -> showHold((float) a.getAnimatedValue()));
        holding = animator;
        animator.start();
    }

    /** First visit: the ring starts to close by itself a little and rolls back, once. */
    public void hintHold(long delayMs) {
        if (!ValueAnimator.areAnimatorsEnabled() || closing != null) return;
        if (holding != null) holding.cancel();
        ValueAnimator animator = ValueAnimator.ofFloat(0f, HINT_SHARE, 0f);
        animator.setStartDelay(delayMs);
        animator.setDuration(HINT_MS);
        animator.setInterpolator(new AccelerateDecelerateInterpolator());
        animator.addUpdateListener(a -> showHold((float) a.getAnimatedValue()));
        holding = animator;
        animator.start();
    }

    /** Gets the hold progress 0..1 on every frame, e.g. to fill the row behind the ring. */
    public interface HoldProgressListener {
        void onHoldProgress(float progress);
    }

    public void setHoldProgressListener(@Nullable HoldProgressListener listener) {
        holdProgressListener = listener;
    }

    private void showHold(float progress) {
        holdProgress = progress;
        if (holdProgressListener != null) holdProgressListener.onHoldProgress(progress);
        float base = RingArc.fraction(status, daysSilent, limitDays);
        fraction = base + (1f - base) * progress;
        setRingColor(scaleColor(scaleIndex(status), progress));
        invalidate();
    }

    private void stopHold() {
        ValueAnimator running = holding;
        holding = null;
        holdProgress = 0f;
        if (running != null) running.cancel();
        if (holdProgressListener != null) holdProgressListener.onHoldProgress(0f);
    }

    /** The hold closed the ring: ✓ inside for {@link #CHECK_MS}, then the initial again. */
    private void showCheck() {
        checkUntil = SystemClock.uptimeMillis() + CHECK_MS;
        invalidate();
        postInvalidateDelayed(CHECK_MS);
    }

    private void cancelReveal() {
        ValueAnimator running = revealing;
        revealing = null;
        reveal = 1f;
        if (running != null) running.cancel();
        invalidate();
    }

    @Override
    protected void onDetachedFromWindow() {
        cancelClosing();
        cancelReveal();
        stopHold();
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
        float bloom = bloom();
        drawGlow(canvas, cx, cy, radius, stroke, bloom);
        drawWave(canvas, cx, cy, radius, stroke, bloom);
        float pulse = 1f + RING_PULSE * (float) Math.sin(Math.PI * bloom);
        // A held finger grows the ring a little, the same for every status colour.
        pulse *= 1f + HOLD_GROWTH * holdProgress;
        canvas.save();
        canvas.scale(pulse, pulse, cx, cy);
        oval.set(cx - radius, cy - radius, cx + radius, cy + radius);
        arcPaint.setStrokeWidth(stroke);
        if (status == ConnectionStatus.COLD && closeProgress < 0f) {
            drawColdTrack(canvas, cx, cy, radius, stroke);
        }
        float shown = fraction * reveal;
        if (shown >= 1f) {
            canvas.drawCircle(cx, cy, radius, arcPaint);
        } else if (shown > 0f) {
            canvas.drawArc(oval, START_ANGLE, FULL_CIRCLE * shown, false, arcPaint);
        }
        if (holdProgress > 0f) {
            // The progress of a hold: a white arc over the ring, thicker than it.
            holdPaint.setStrokeWidth(stroke + HOLD_STROKE_EXTRA_DP * density);
            canvas.drawArc(oval, START_ANGLE, FULL_CIRCLE * holdProgress, false, holdPaint);
        }
        float inner = radius - stroke / 2f - PHOTO_GAP_DP * density;
        if (SystemClock.uptimeMillis() < checkUntil) {
            canvas.drawCircle(cx, cy, inner, discPaint);
            drawCheck(canvas, cx, cy, inner);
        } else {
            drawInside(canvas, cx, cy, inner);
        }
        drawHead(canvas, cx, cy, radius, stroke);
        canvas.restore();
        if (reminderMark) drawReminderMark(canvas, cx, cy, radius + stroke / 2f, size);
    }

    /**
     * A note reminder is due today or overdue: a bell mark on the top-right edge of the ring
     * (developer 2026-11-01), so mini rings in lists show it without text.
     */
    public void setReminderMark(boolean due) {
        if (reminderMark == due) return;
        reminderMark = due;
        updateDescription();
        invalidate();
    }

    /**
     * hot_orange circle (18dp, 20dp on rings of 68dp and more) with a 2dp ring of the page
     * background and a dark 11dp bell, centred on the ring's edge at 45°.
     */
    private void drawReminderMark(Canvas canvas, float cx, float cy, float outer, float size) {
        float diameter = (size >= BIG_RING_DP * density ? MARK_BIG_DP : MARK_DP) * density;
        float r = diameter / 2f;
        float offset = (float) (outer * Math.cos(Math.toRadians(MARK_ANGLE)));
        float mx = cx + offset;
        float my = cy - offset;
        canvas.drawCircle(mx, my, r, markEdgePaint);
        canvas.drawCircle(mx, my, r - MARK_EDGE_DP * density, markPaint);
        if (bell == null) return;
        int half = Math.round(MARK_BELL_DP * density / 2f);
        bell.setBounds(
                Math.round(mx) - half,
                Math.round(my) - half,
                Math.round(mx) + half,
                Math.round(my) + half);
        bell.draw(canvas);
    }

    /** ✓ in place of the initial for {@link #CHECK_MS} after a hold closed the ring. */
    private void drawCheck(Canvas canvas, float cx, float cy, float inner) {
        float s = inner * CHECK_SHARE;
        checkPath.reset();
        checkPath.moveTo(cx - s, cy);
        checkPath.lineTo(cx - s * 0.3f, cy + s * 0.7f);
        checkPath.lineTo(cx + s, cy - s * 0.6f);
        checkPaint.setStrokeWidth(Math.max(2f * density, inner * CHECK_STROKE_SHARE));
        canvas.drawPath(checkPath, checkPaint);
    }

    /** 0 until the arc is about to land, then 0..1 over the rest of closing; 0 when idle. */
    private float bloom() {
        if (closeProgress < BLOOM_START) return 0f;
        return (closeProgress - BLOOM_START) / (1f - BLOOM_START);
    }

    /** Distance from the ring's centre to the nearest edge of the view, less a hair. */
    private float reach() {
        return Math.min(getWidth(), getHeight()) / 2f - EDGE_DP * density;
    }

    private void drawGlow(
            Canvas canvas, float cx, float cy, float radius, float stroke, float bloom) {
        RingArc.Glow shown = glow;
        float alpha = glow.alpha * reveal;
        float scale = 1f;
        int color = ringColor;
        if (closeProgress >= 0f) {
            // The glow follows the arc in, flares on landing and settles to HOT today.
            shown = RingArc.glow(ConnectionStatus.HOT, 0);
            float flash = (float) Math.sin(Math.PI * bloom);
            float arc = Math.min(1f, closeProgress / ARC_SHARE);
            alpha = Math.min(1f, arc + GLOW_FLASH * flash);
            scale = 1f + GLOW_FLASH_GROWTH * flash;
            color = ContextCompat.getColor(getContext(), R.color.hot_orange);
        }
        if (!shown.isVisible()) return;
        // A blur cut by the view's bounds shows a square: narrow it to the room there is.
        float room = reach() / scale - radius - stroke / 2f;
        float blur = Math.min(shown.radiusDp * density, room);
        if (blur < EDGE_DP * density) return;
        Bitmap bitmap = glowBitmap(color, radius, stroke, Math.round(blur));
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

    private void drawColdTrack(Canvas canvas, float cx, float cy, float radius, float stroke) {
        float dotRadius = stroke / 4f;
        float sweep = FULL_CIRCLE * fraction;
        float step = FULL_CIRCLE / TRACK_DOTS;
        // A dot keeps a track width of air from the arc's round caps.
        float clear = (float) Math.toDegrees((stroke + dotRadius) / radius);
        trackPaint.setColor(StatusTheme.withAlpha(ringColor, COLD_TRACK_ALPHA));
        for (int i = 0; i < TRACK_DOTS; i++) {
            float offset = i * step;
            if (offset < sweep + clear || offset > FULL_CIRCLE - clear) continue;
            double angle = Math.toRadians(START_ANGLE + offset);
            canvas.drawCircle(
                    cx + (float) Math.cos(angle) * radius,
                    cy + (float) Math.sin(angle) * radius,
                    dotRadius,
                    trackPaint);
        }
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

    /** While the arc runs: a light at its leading end, a soft halo around a bright core. */
    private void drawHead(Canvas canvas, float cx, float cy, float radius, float stroke) {
        if (closeProgress < 0f || closeProgress >= ARC_SHARE) return;
        double angle = Math.toRadians(START_ANGLE + FULL_CIRCLE * fraction);
        float x = cx + (float) Math.cos(angle) * radius;
        float y = cy + (float) Math.sin(angle) * radius;
        // Fades in at once and out as it reaches the joint, so the landing belongs to the bloom.
        float shown = Math.min(1f, HEAD_FADE_IN * (1f - closeProgress / ARC_SHARE));
        headPaint.setAlpha(Math.round(HEAD_HALO_ALPHA * shown * ALPHA_MAX));
        canvas.drawCircle(x, y, stroke * HEAD_HALO_SCALE, headPaint);
        headPaint.setAlpha(Math.round(shown * ALPHA_MAX));
        canvas.drawCircle(x, y, stroke * HEAD_CORE_SCALE, headPaint);
    }

    /** On landing: a thin ring rolls out to the edge of the view and fades. */
    private void drawWave(
            Canvas canvas, float cx, float cy, float radius, float stroke, float bloom) {
        if (bloom <= 0f || bloom >= 1f) return;
        float eased = 1f - (1f - bloom) * (1f - bloom);
        float width = stroke * (1f - WAVE_THINNING * eased);
        float end = reach() - width / 2f;
        if (end <= radius) return;
        wavePaint.setStrokeWidth(width);
        wavePaint.setAlpha(Math.round(WAVE_ALPHA * (1f - bloom) * ALPHA_MAX));
        canvas.drawCircle(cx, cy, radius + (end - radius) * eased, wavePaint);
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
        String description =
                name == null
                        ? context.getString(R.string.ring_description, label, days)
                        : context.getString(R.string.ring_description_named, name, label, days);
        if (reminderMark) {
            description = description + ", " + context.getString(R.string.w_reminder_badge);
        }
        setContentDescription(description);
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
