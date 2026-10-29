package com.example.keepthem.frontend.activity_main;

import android.Manifest;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;

import android.graphics.Color;

import androidx.activity.EdgeToEdge;
import androidx.activity.SystemBarStyle;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.core.content.ContextCompat;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.keepthem.R;
import com.example.keepthem.di.AppContainer;
import com.example.keepthem.frontend.helpers.TalkLogger;
import com.example.keepthem.reminders.ReminderScheduler;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

/**
 * Single activity: hosts the NavHostFragment; pages and screens live in nav_graph.xml. Shares the
 * Home {@link MainViewModel} with HomeFragment and lights {@link VictoryGlowLayout} while the
 * day's quota is closed.
 */
public class MainActivity extends AppCompatActivity {
    private static final String PREFS_FILE = "main";
    private static final String KEY_NOTIFICATIONS_ASKED = "notifications_asked";

    private final ActivityResultLauncher<String> notificationPermission =
            registerForActivityResult(
                    new ActivityResultContracts.RequestPermission(),
                    granted -> {
                        if (granted) ReminderScheduler.rescheduleAll(this);
                    });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        EdgeToEdge.enable(
                this,
                SystemBarStyle.dark(Color.TRANSPARENT),
                SystemBarStyle.dark(Color.TRANSPARENT));
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        followVictory();
    }

    /** Warm light while nobody of the day is left; it flares when the user's own talk did it. */
    private void followVictory() {
        VictoryGlowLayout glow = findViewById(R.id.victory_glow);
        MainViewModel model =
                new ViewModelProvider(this, AppContainer.from(this).getViewModelFactory())
                        .get(MainViewModel.class);
        boolean[] shown = {false};
        model.getState()
                .observe(
                        this,
                        state -> {
                            boolean victory = state.isAllGood();
                            glow.setVictory(victory, victory && !shown[0] && TalkLogger.justLogged());
                            shown[0] = victory;
                        });
    }

    /**
     * Android 13+: reminders need the runtime permission. Asked once, after the first contact is
     * added, with the reason first ("Напомню, когда кто-то заждётся").
     */
    public void askNotificationsOnce() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return;
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                == PackageManager.PERMISSION_GRANTED) return;
        SharedPreferences prefs = getSharedPreferences(PREFS_FILE, MODE_PRIVATE);
        if (prefs.getBoolean(KEY_NOTIFICATIONS_ASKED, false)) return;
        prefs.edit().putBoolean(KEY_NOTIFICATIONS_ASKED, true).apply();
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.notifications_ask_title)
                .setMessage(R.string.notifications_ask_message)
                .setNegativeButton(R.string.notifications_ask_later, null)
                .setPositiveButton(
                        R.string.notifications_ask_allow,
                        (dialog, which) ->
                                notificationPermission.launch(
                                        Manifest.permission.POST_NOTIFICATIONS))
                .show();
    }
}
