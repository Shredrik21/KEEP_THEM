package com.example.keepthem.ui;

import android.content.Context;
import android.content.Intent;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class ButtonManager {
    private TextView button;
    private Context context;
    private Class<? extends AppCompatActivity> targetActivity;

    public ButtonManager(TextView button, Context context, Class<? extends AppCompatActivity> targetActivity) {
        this.button = button;
        this.context = context;
        this.targetActivity = targetActivity;

        setupButton();
    }

    private void setupButton() {
        button.setOnClickListener(v -> {
            v.performHapticFeedback(2);
            Intent intent = new Intent(context, targetActivity);
            context.startActivity(intent);
        });
    }
}
