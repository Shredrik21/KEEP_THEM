//Obs
package com.example.keepthem.frontend.helpers;
import android.graphics.LinearGradient;
import android.graphics.RadialGradient;
import android.graphics.Shader;
import android.graphics.SweepGradient;
import android.widget.TextView;

import androidx.core.content.ContextCompat;

import com.example.keepthem.R;
public class GradientTextHelper {
    public enum GradientType{
        LINEAR,
        RADIAL,
        SWEEP
    }
    public static void doGradientText(TextView textView, GradientType gradientType, int... colors) {
            if (colors == null || colors.length < 2) {
                throw new IllegalArgumentException("Minimum 2 colors required");
            }

            textView.post(() -> {
                float w = textView.getWidth();
                float h = textView.getHeight();

                //TODO: Сделать Логгирование тут //CLAMP
                if (w == 0 || h == 0) return;

                Shader shader = switch (gradientType) {
                    case LINEAR -> new LinearGradient(0, 0, w, 0,
                            colors, null, Shader.TileMode.CLAMP);
                    //Unused and unchecked
                    case RADIAL -> new RadialGradient(w / 2f, h / 2f, Math.max(w, h) / 2f,
                            colors, null, Shader.TileMode.CLAMP);
                    //Unused and unchecked
                    case SWEEP -> new SweepGradient(w / 2f, h / 2f, colors, null);
                };

                textView.getPaint().setShader(shader);
                textView.invalidate();

                });
    }
    
    /*public static void doGradientTextForLogo(TextView textView) {
        doGradientText(textView, GradientType.LINEAR,
            ContextCompat.getColor(textView.getContext(), R.color.hot_orange),
            ContextCompat.getColor(textView.getContext(), R.color.neon_pink),
            ContextCompat.getColor(textView.getContext(), R.color.brand_blue)
        );
    }*/ /**Изначнальная версия**/

    public static void doGradientTextForButton(TextView textView) {
        doGradientText(textView, GradientType.LINEAR,
                ContextCompat.getColor(textView.getContext(), R.color.brand_blue),
                ContextCompat.getColor(textView.getContext(), R.color.cold_blue),
                ContextCompat.getColor(textView.getContext(), R.color.inactive_gray)
        );
    }

    public static void doGradientTextForLogo(TextView textView) {
        doGradientText(textView, GradientType.LINEAR,
                ContextCompat.getColor(textView.getContext(), R.color.hot_orange),
                ContextCompat.getColor(textView.getContext(), R.color.neon_pink),
                ContextCompat.getColor(textView.getContext(), R.color.brand_violet),
                ContextCompat.getColor(textView.getContext(), R.color.cold_blue)
        );
    }
}
