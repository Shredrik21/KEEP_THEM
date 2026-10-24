package com.example.keepthem.frontend.activity_main;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.example.keepthem.R;

/** Single activity: hosts the NavHostFragment; pages and screens live in nav_graph.xml. */
public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
    }
}
