package com.example.keepthem.frontend.activity_statistics;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;

import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import com.example.keepthem.R;
import com.example.keepthem.backend.contact.domain.ConnectionStatus;
import com.example.keepthem.frontend.activity_main.StatusCounts;
import com.example.keepthem.frontend.helpers.ConnectionStatusColorHelper;

/** Rounded horizontal bar split into HOT → COLD segments proportional to the contact counts. */
public class StatusBarView extends View {
    private static final float GAP_DP = 3f;

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF rect = new RectF();
    private final Reveal reveal = new Reveal(this);
    private final float gap;
    private StatusCounts counts = StatusCounts.empty();

    public StatusBarView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        gap = GAP_DP * getResources().getDisplayMetrics().density;
    }

    public void setCounts(StatusCounts counts) {
        this.counts = counts;
        reveal.onData(true);
        invalidate();
    }

    /** The page is on screen: the parts slide open from the left, keeping their round ends. */
    public void playIn() {
        reveal.play();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        float height = getHeight();
        float radius = height / 2f;
        int total = 0;
        for (ConnectionStatus status : ConnectionStatus.values()) total += counts.get(status);
        if (total == 0) {
            paint.setColor(
                    ContextCompat.getColor(getContext(), R.color.background_button_dark_blue));
            rect.set(0, 0, getWidth(), height);
            canvas.drawRoundRect(rect, radius, radius, paint);
            return;
        }
        float x = 0;
        float span = getWidth() * reveal.progress();
        for (ConnectionStatus status : ConnectionStatus.values()) {
            int count = counts.get(status);
            if (count == 0) continue;
            float width = span * count / (float) total;
            paint.setColor(
                    ContextCompat.getColor(getContext(), ConnectionStatusColorHelper.of(status)));
            rect.set(x, 0, Math.max(x, x + width - gap), height);
            canvas.drawRoundRect(rect, radius, radius, paint);
            x += width;
        }
    }
}
