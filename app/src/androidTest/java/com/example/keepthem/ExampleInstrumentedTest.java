package com.example.keepthem.ui;

import android.widget.TextView;

import androidx.test.platform.app.InstrumentationRegistry;

import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Unit tests for GradientText.
 */
public class GradientTextTest {

    @Test
    public void apply_withVarargs_shouldAcceptMultipleColors() {
        // Given
        TextView textView = new TextView(InstrumentationRegistry.getInstrumentation().getTargetContext());
        int color1 = 0xFFFF0000; // Red
        int color2 = 0xFF00FF00; // Green
        int color3 = 0xFF0000FF; // Blue

        // When/Then - should not throw exception
        assertDoesNotThrow(() -> GradientText.apply(textView, color1, color2, color3));
    }

    @Test
    public void apply_withTwoColors_shouldAccept() {
        // Given
        TextView textView = new TextView(InstrumentationRegistry.getInstrumentation().getTargetContext());
        int color1 = 0xFFFF0000;
        int color2 = 0xFF00FF00;

        // When/Then
        assertDoesNotThrow(() -> GradientText.apply(textView, color1, color2));
    }

    @Test(expected = IllegalArgumentException.class)
    public void apply_withOneColor_shouldThrowException() {
        // Given
        TextView textView = new TextView(InstrumentationRegistry.getInstrumentation().getTargetContext());
        int color1 = 0xFFFF0000;

        // When/Then
        GradientText.apply(textView, color1);
    }

    @Test
    public void apply_withoutColors_shouldUseDefaults() {
        // Given
        TextView textView = new TextView(InstrumentationRegistry.getInstrumentation().getTargetContext());

        // When/Then - should not throw exception
        assertDoesNotThrow(() -> GradientText.apply(textView));
    }
}