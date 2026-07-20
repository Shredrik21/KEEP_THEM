package com.example.keepthem.frontend;
import android.graphics.LinearGradient;
import android.graphics.Shader;
import android.widget.TextView;

import androidx.core.content.ContextCompat;

import com.example.keepthem.R;

public class GradientText {


    public static void doGradientText(TextView textView, int... colors) {
        textView.post(() -> {
            if (colors.length < 2) {
                throw new IllegalArgumentException("Minimum 2 colors required");
            }
            
            int[] colorArray = new int[colors.length];
            System.arraycopy(colors, 0, colorArray, 0, colors.length);
            
            LinearGradient gradient = new LinearGradient(0, 0, textView.getWidth(), 0,
                    colorArray, null, Shader.TileMode.CLAMP);
            textView.getPaint().setShader(gradient);
            textView.invalidate();
        });
    }
    
    public static void doGradientTextForLogo(TextView textView) {
        doGradientText(textView,
            ContextCompat.getColor(textView.getContext(), R.color.hot_orange),
            ContextCompat.getColor(textView.getContext(), R.color.neon_pink),
            ContextCompat.getColor(textView.getContext(), R.color.brand_blue)
        );
    }

    public static void doGradientTextForButton(TextView textView) {
        doGradientText(textView,
                ContextCompat.getColor(textView.getContext(), R.color.brand_blue),
                ContextCompat.getColor(textView.getContext(), R.color.cold_blue),
                ContextCompat.getColor(textView.getContext(), R.color.inactive_gray)
        );
    }
}
