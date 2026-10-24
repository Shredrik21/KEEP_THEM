package com.example.keepthem.frontend.activity_statistics;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

/**
 * Temporary host for {@link StatisticsFragment} until the ViewPager2 host replaces it (phase 4, part C).
 */
public class StatisticsActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (savedInstanceState == null) {
            getSupportFragmentManager()
                    .beginTransaction()
                    .replace(android.R.id.content, new StatisticsFragment())
                    .commit();
        }
    }
}
