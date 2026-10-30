package com.example.keepthem.frontend.activity_main;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class LogoWaveTest {
    private static final int[] SCALE = {0xFFFF8A00, 0xFFFF4FD8, 0xFF7B61FF, 0xFF4FACFE};

    @Test
    public void hopRestsAtTakeOffAndLanding() {
        assertEquals(0f, LogoWave.hop(0f), 1e-6f);
        assertEquals(0f, LogoWave.hop(1f), 1e-6f);
        assertEquals(0f, LogoWave.hop(-0.3f), 1e-6f);
        assertEquals(0f, LogoWave.hop(1.4f), 1e-6f);
    }

    @Test
    public void hopGoesUpFirstThenDipsBelowTheLineOnLanding() {
        float peak = 0f;
        float dip = 0f;
        for (float u = 0f; u <= 1f; u += 0.01f) {
            peak = Math.max(peak, LogoWave.hop(u));
            dip = Math.min(dip, LogoWave.hop(u));
        }
        assertTrue(LogoWave.hop(0.1f) > 0f);
        assertTrue(peak > 0.5f && peak <= 1f);
        assertTrue(dip < 0f && -dip < peak / 2f);
    }

    @Test
    public void waveSpreadsBothWaysFromTheTappedLetter() {
        assertEquals(0L, LogoWave.reachMs(4, 4));
        assertEquals(LogoWave.reachMs(2, 4), LogoWave.reachMs(6, 4));
        assertEquals(3 * LogoWave.STAGGER_MS, LogoWave.reachMs(7, 4));
    }

    @Test
    public void waveLastsUntilTheFarthestLetterHasLanded() {
        assertEquals(9 * LogoWave.STAGGER_MS + LogoWave.HOP_MS, LogoWave.durationMs(10, 0));
        assertEquals(5 * LogoWave.STAGGER_MS + LogoWave.HOP_MS, LogoWave.durationMs(10, 4));
    }

    @Test
    public void unshiftedScaleRunsHotToColdOverTheWord() {
        assertEquals(SCALE[0], LogoWave.colorAt(0, 10, 0f, SCALE));
        assertEquals(SCALE[3], LogoWave.colorAt(9, 10, 0f, SCALE));
    }

    @Test
    public void shiftPastTheEndBouncesBackWithoutAJump() {
        // Shifted by the whole scale, the first letter is COLD and the last is back at HOT.
        assertEquals(SCALE[3], LogoWave.colorAt(0, 10, 1f, SCALE));
        assertEquals(SCALE[0], LogoWave.colorAt(9, 10, 1f, SCALE));
        // A full round trip is the starting colours again.
        assertEquals(LogoWave.colorAt(3, 10, 0f, SCALE), LogoWave.colorAt(3, 10, 2f, SCALE));
    }

    @Test
    public void singleLetterTakesTheScaleStart() {
        assertEquals(SCALE[0], LogoWave.colorAt(0, 1, 0f, SCALE));
    }
}
