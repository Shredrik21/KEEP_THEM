//Obs
package com.example.keepthem.frontend.navigation;

import android.content.Context;
import android.content.Intent;

import androidx.appcompat.app.AppCompatActivity;

public class OpenActivityAction implements NavigationAction {
    private final Class<? extends AppCompatActivity> target;

    public OpenActivityAction(Class<? extends AppCompatActivity> target) {
        this.target = target;
    }

    @Override
    public void navigate(Context context) {
        context.startActivity(new Intent(context, target));
    }
}
