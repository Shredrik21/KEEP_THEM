package com.example.keepthem.frontend.activity_settings;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

/**
 * Temporary host for {@link SettingsFragment} until the ViewPager2 host replaces it (phase 4, part C).
 */
public class SettingsActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (savedInstanceState == null) {
            getSupportFragmentManager()
                    .beginTransaction()
                    .replace(android.R.id.content, new SettingsFragment())
                    .commit();
        }
    }
}
