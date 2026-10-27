package com.example.keepthem.frontend.helpers;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import com.example.keepthem.backend.contact.domain.ConnectionStatus;

import org.junit.Test;

/** Arc share, stroke and glow of the W status ring (spec "Кольцо статуса"). */
public class RingArcTest {
    private static final float EPS = 1e-4f;

    @Test
    public void closedRings_areAlwaysFull() {
        assertEquals(1f, RingArc.fraction(ConnectionStatus.HOT, 0, 7), EPS);
        assertEquals(1f, RingArc.fraction(ConnectionStatus.WARM, 6, 7), EPS);
    }

    @Test
    public void chilly_losesArcAsSilenceGrows() {
        // 1 - 7 / (2 * 7) = 0.5; 1 - 10 / 14 ≈ 0.2857
        assertEquals(0.5f, RingArc.fraction(ConnectionStatus.CHILLY, 7, 7), EPS);
        assertEquals(1f - 10f / 14f, RingArc.fraction(ConnectionStatus.CHILLY, 10, 7), EPS);
    }

    @Test
    public void openRing_neverDropsBelowMinimum() {
        assertEquals(RingArc.MIN_OPEN, RingArc.fraction(ConnectionStatus.CHILLY, 100, 7), EPS);
        assertEquals(RingArc.MIN_OPEN, RingArc.fraction(ConnectionStatus.COLD, 365, 7), EPS);
    }

    @Test
    public void cold_isAShortArcCappedAt35Percent() {
        assertEquals(RingArc.MAX_COLD, RingArc.fraction(ConnectionStatus.COLD, 1, 30), EPS);
        assertEquals(1f - 25f / 30f, RingArc.fraction(ConnectionStatus.COLD, 25, 15), EPS);
    }

    @Test
    public void openRing_withoutLimit_showsMinimum() {
        assertEquals(RingArc.MIN_OPEN, RingArc.fraction(ConnectionStatus.CHILLY, 3, 0), EPS);
    }

    @Test
    public void negativeSilence_countsAsNone() {
        assertEquals(1f, RingArc.fraction(ConnectionStatus.CHILLY, -4, 7), EPS);
    }

    @Test
    public void isClosed_onlyForHotAndWarm() {
        assertTrue(RingArc.isClosed(ConnectionStatus.HOT));
        assertTrue(RingArc.isClosed(ConnectionStatus.WARM));
        assertFalse(RingArc.isClosed(ConnectionStatus.CHILLY));
        assertFalse(RingArc.isClosed(ConnectionStatus.COLD));
    }

    @Test
    public void strokeDp_followsSpecSizes() {
        assertEquals(4f, RingArc.strokeDp(44f), EPS);
        assertEquals(5f, RingArc.strokeDp(60f), EPS);
        assertEquals(3.5f, RingArc.strokeDp(128f), EPS);
        assertEquals(2.9091f, RingArc.strokeDp(32f), EPS);
    }

    @Test
    public void glow_brightToday_softerLater_noneWhenOpen() {
        RingArc.Glow today = RingArc.glow(ConnectionStatus.HOT, 0);
        assertEquals(7f, today.radiusDp, EPS);
        assertEquals(1f, today.alpha, EPS);
        RingArc.Glow hot = RingArc.glow(ConnectionStatus.HOT, 2);
        assertEquals(4f, hot.radiusDp, EPS);
        assertEquals(0.7f, hot.alpha, EPS);
        RingArc.Glow warm = RingArc.glow(ConnectionStatus.WARM, 5);
        assertEquals(3f, warm.radiusDp, EPS);
        assertEquals(0.55f, warm.alpha, EPS);
        assertSame(RingArc.NONE, RingArc.glow(ConnectionStatus.CHILLY, 9));
        assertFalse(RingArc.glow(ConnectionStatus.COLD, 30).isVisible());
    }
}
