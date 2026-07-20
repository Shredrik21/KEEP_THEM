package com.example.keepthem.frontend.activity_main_ui;

import android.content.Context;
import android.view.View;
import android.widget.TextView;

import androidx.core.content.ContextCompat;

import com.example.keepthem.R;

public class StatusCircleManager {

    private View circleView;
    private TextView countText;
    private Context context;

    public StatusCircleManager(View container, Context context) {
        this.circleView = container.findViewById(R.id.circleView);
        this.countText = container.findViewById(R.id.countText);
        this.context = context;
    }

    public void setStatus(int colorResId, String count) {
        if (circleView != null && countText != null) {
            circleView.setBackgroundTintList(
                    android.content.res.ColorStateList.valueOf(
                            ContextCompat.getColor(context, colorResId)
                    )
            );
            countText.setText(count);
        }
    }

    public void setStatus(int colorResId, int count) {
        setStatus(colorResId, String.valueOf(count));
    }
}