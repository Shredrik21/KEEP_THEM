package com.example.keepthem.frontend.activity_main;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class LogoInkTest {
    private static final int WHITE = 0xFFFFFFFF;
    private static final int[] SCALE = {0xFFFF8A00, 0xFFFF4FD8, 0xFF7B61FF, 0xFF4FACFE};

    @Test
    public void unpaintedLogoIsWhiteEverywhere() {
        LogoInk.Stops stops = LogoInk.stops(0f, SCALE, WHITE);

        for (int color : stops.colors) assertEquals(WHITE, color);
    }

    @Test
    public void fullyPaintedLogoIsTheWholeScale() {
        LogoInk.Stops stops = LogoInk.stops(1f, SCALE, WHITE);

        assertArrayEquals(SCALE, stops.colors);
        assertArrayEquals(new float[] {0f, 1f / 3f, 2f / 3f, 1f}, stops.positions, 1e-4f);
    }

    @Test
    public void halfwayTheScaleRunsUpToTheFrontThenTurnsWhite() {
        LogoInk.Stops stops = LogoInk.stops(0.5f, SCALE, WHITE);

        assertEquals(SCALE[0], stops.colors[0]);
        assertEquals(WHITE, stops.colors[stops.colors.length - 1]);
        assertEquals(1f, stops.positions[stops.positions.length - 1], 1e-4f);
    }

    @Test
    public void positionsAlwaysGrowAndStayInsideTheText() {
        for (float p = 0f; p <= 1f; p += 0.05f) {
            LogoInk.Stops stops = LogoInk.stops(p, SCALE, WHITE);
            assertEquals(stops.colors.length, stops.positions.length);
            assertTrue(stops.positions.length >= 2);
            for (int i = 0; i < stops.positions.length; i++) {
                assertTrue(stops.positions[i] >= 0f && stops.positions[i] <= 1f);
                if (i > 0) assertTrue(stops.positions[i] > stops.positions[i - 1]);
            }
        }
    }
}
