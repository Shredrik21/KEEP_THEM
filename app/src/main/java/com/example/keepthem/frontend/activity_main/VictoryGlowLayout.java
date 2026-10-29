package com.example.keepthem.frontend.activity_main;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.BlendMode;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RadialGradient;
import android.graphics.Shader;
import android.util.AttributeSet;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.PathInterpolator;
import android.widget.FrameLayout;

import androidx.annotation.ColorInt;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import com.example.keepthem.R;
import com.example.keepthem.frontend.helpers.StatusTheme;

/**
 * Warm light of a closed day ("Победная"): while the day's quota is closed, every screen of the app
 * lies under a soft hot_orange glow from above and a fainter one from below. It is drawn over the
 * screens in SCREEN blend mode, so it only lifts the dark background toward orange and leaves white
 * text and bright colours as they are. When the user's own talk closes the quota, the light flares
 * up once and settles.
 */
public class VictoryGlowLayout extends FrameLayout {

    /** Peak opacity of hot_orange at the centre of the top glow, when settled. */
    private static final float TOP_ALPHA = 0.11f;

    private static final float BOTTOM_ALPHA = 0.07f;

    /** Top glow: centre above the screen, radius as a share of the height. */
    private static final float TOP_CENTER_Y = -0.12f;

    private static final float TOP_RADIUS = 0.72f;
    private static final float BOTTOM_CENTER_Y = 1.1f;
    private static final float BOTTOM_RADIUS = 0.5f;

    /** Gradient stops: a long soft shoulder, no visible rim. */
    private static final float[] STOPS = {0f, 0.35f, 0.7f, 1f};

    private static final float[] FALLOFF = {1f, 0.62f, 0.2f, 0f};

    private static final long CELEBRATE_MS = 1800L;
    private static final long FADE_MS = 700L;

    /** On celebrating, the light rises past its settled level by this much, then settles. */
    private static final float FLARE = 0.9f;

    /** Share of the celebration spent rising to the flare. */
    private static final float FLARE_PEAK = 0.3f;

    private static final int ALPHA_MAX = 255;

    private final Paint topPaint = new Paint();
    private final Paint bottomPaint = new Paint();
    @ColorInt private final int warm;

    /** 0 = no glow, 1 = settled glow; above 1 while flaring. */
    private float level;

    @Nullable private ValueAnimator running;
    private boolean victory;

    public VictoryGlowLayout(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        warm = ContextCompat.getColor(context, R.color.hot_orange);
        for (Paint paint : new Paint[] {topPaint, bottomPaint}) {
            paint.setBlendMode(BlendMode.SCREEN);
            paint.setDither(true);
        }
    }

    /**
     * The day is closed or not. {@code celebrate} = the user's own talk closed it just now: the
     * light flares and settles; otherwise it fades in or out quietly. Without system animations it
     * jumps to the end.
     */
    public void setVictory(boolean victory, boolean celebrate) {
        if (this.victory == victory && !celebrate) return;
        this.victory = victory;
        cancel();
        float target = victory ? 1f : 0f;
        if (!ValueAnimator.areAnimatorsEnabled()) {
            setLevel(target);
            return;
        }
        ValueAnimator animator = ValueAnimator.ofFloat(0f, 1f);
        float from = level;
        if (victory && celebrate) {
            animator.setDuration(CELEBRATE_MS);
            animator.setInterpolator(null);
            PathInterpolator rise = new PathInterpolator(0.3f, 0f, 0.2f, 1f);
            DecelerateInterpolator settle = new DecelerateInterpolator(1.5f);
            float peak = 1f + FLARE;
            animator.addUpdateListener(
                    a -> {
                        float t = a.getAnimatedFraction();
                        if (t < FLARE_PEAK) {
                            setLevel(from + (peak - from) * rise.getInterpolation(t / FLARE_PEAK));
                        } else {
                            float down = (t - FLARE_PEAK) / (1f - FLARE_PEAK);
                            setLevel(peak - FLARE * settle.getInterpolation(down));
                        }
                    });
        } else {
            animator.setDuration(FADE_MS);
            animator.setInterpolator(new DecelerateInterpolator());
            animator.addUpdateListener(
                    a -> setLevel(from + (target - from) * a.getAnimatedFraction()));
        }
        running = animator;
        animator.start();
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        if (w == 0 || h == 0) return;
        topPaint.setShader(glow(w / 2f, h * TOP_CENTER_Y, h * TOP_RADIUS, TOP_ALPHA));
        bottomPaint.setShader(glow(w / 2f, h * BOTTOM_CENTER_Y, h * BOTTOM_RADIUS, BOTTOM_ALPHA));
    }

    @Override
    protected void dispatchDraw(Canvas canvas) {
        super.dispatchDraw(canvas);
        if (level <= 0f || topPaint.getShader() == null) return;
        // The shaders carry the flare's full strength; the level scales it down from there.
        int alpha = Math.round(Math.min(1f, level / (1f + FLARE)) * ALPHA_MAX);
        topPaint.setAlpha(alpha);
        bottomPaint.setAlpha(alpha);
        canvas.drawRect(0, 0, getWidth(), getHeight(), topPaint);
        canvas.drawRect(0, 0, getWidth(), getHeight(), bottomPaint);
    }

    @Override
    protected void onDetachedFromWindow() {
        cancel();
        super.onDetachedFromWindow();
    }

    /** Radial glow at the flare's full strength; a settled glow draws it at 1 / (1 + FLARE). */
    private Shader glow(float cx, float cy, float radius, float settledAlpha) {
        float full = Math.min(1f, settledAlpha * (1f + FLARE));
        int[] colors = new int[FALLOFF.length];
        for (int i = 0; i < colors.length; i++) {
            colors[i] = StatusTheme.withAlpha(warm, full * FALLOFF[i]);
        }
        return new RadialGradient(cx, cy, radius, colors, STOPS, Shader.TileMode.CLAMP);
    }

    private void setLevel(float level) {
        this.level = level;
        invalidate();
    }

    private void cancel() {
        ValueAnimator animator = running;
        running = null;
        if (animator != null) animator.cancel();
    }
}
