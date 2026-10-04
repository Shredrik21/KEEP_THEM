//Obs
package com.example.keepthem.actions.navigation;

import android.content.Context;
import android.content.Intent;

import androidx.appcompat.app.AppCompatActivity;

import com.example.keepthem.actions.Action;

public class OpenActivityAction implements Action {
    private final Class<? extends AppCompatActivity> target;

    public OpenActivityAction(Class<? extends AppCompatActivity> target) {
        this.target = target;
    }

    @Override
    public void execute(Context context) {
        context.startActivity(new Intent(context, target));
    }
}
