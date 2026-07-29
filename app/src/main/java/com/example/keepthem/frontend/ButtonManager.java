package com.example.keepthem.frontend;

import android.content.Context;
import android.content.Intent;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

public class ButtonManager {
    private TextView button;
    private Context context;
    private Class<? extends AppCompatActivity> targetActivity;
    private Fragment targetFragment;
    private boolean isFragment;
    private int containerId;
    private int viewToHideId;

    public ButtonManager(TextView button, Context context, Class<? extends AppCompatActivity> targetActivity) {
        this.button = button;
        this.context = context;
        this.targetActivity = targetActivity;
        this.targetFragment = null;
        this.isFragment = false;
        this.containerId = 0;
        this.viewToHideId = View.NO_ID;
        setupButton();
    }

    public ButtonManager(TextView button, Context context, Fragment targetFragment, int containerId) {
        this.button = button;
        this.context = context;
        this.targetFragment = targetFragment;
        this.targetActivity = null;
        this.isFragment = true;
        this.containerId = containerId;
        this.viewToHideId = View.NO_ID;
        setupButton();
    }

    public ButtonManager(TextView button, Context context, Fragment targetFragment, int containerId, int viewToHideId) {
        this.button = button;
        this.context = context;
        this.targetFragment = targetFragment;
        this.targetActivity = null;
        this.isFragment = true;
        this.containerId = containerId;
        this.viewToHideId = viewToHideId;
        setupButton();
    }

    private void setupButton() {
        button.setOnClickListener(v -> {
            if (isFragment && targetFragment != null && context instanceof FragmentActivity && containerId > 0) {
                if (viewToHideId != View.NO_ID) {
                    View viewToHide = ((FragmentActivity) context).findViewById(viewToHideId);
                    if (viewToHide != null) {
                        viewToHide.setVisibility(View.GONE);
                    }
                }
                FragmentManager fragmentManager = ((FragmentActivity) context).getSupportFragmentManager();
                FragmentTransaction transaction = fragmentManager.beginTransaction();
                transaction.replace(containerId, targetFragment);
                transaction.addToBackStack(null);
                transaction.commit();
            } else if (targetActivity != null) {
                Intent intent = new Intent(context, targetActivity);
                context.startActivity(intent);
            }
        });
    }
}
