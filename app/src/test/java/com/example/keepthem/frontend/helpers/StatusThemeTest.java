package com.example.keepthem.frontend.helpers;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

/** StatusTheme builds every tint of a status screen from the one status RGB. */
public class StatusThemeTest {
    private static final int VIOLET = 0xFF7B61FF;
    private static final int VIOLET_TEXT = 0xFFA594FF;

    @Test
    public void withAlpha_replacesAlphaAndKeepsRgb() {
        assertEquals(0x297B61FF, StatusTheme.withAlpha(VIOLET, 0.16f));
        assertEquals(0x007B61FF, StatusTheme.withAlpha(VIOLET, 0f));
        assertEquals(0xFF7B61FF, StatusTheme.withAlpha(0x007B61FF, 1f));
    }

    @Test
    public void withAlpha_clampsOutOfRange() {
        assertEquals(0xFF7B61FF, StatusTheme.withAlpha(VIOLET, 3f));
        assertEquals(0x007B61FF, StatusTheme.withAlpha(VIOLET, -1f));
    }

    @Test
    public void from_buildsSpecTints() {
        StatusTheme theme = StatusTheme.from(VIOLET, VIOLET_TEXT);

        assertEquals(VIOLET, theme.ring);
        assertEquals(VIOLET_TEXT, theme.text);
        assertEquals(StatusTheme.withAlpha(VIOLET, StatusTheme.HAZE_ALPHA), theme.haze);
        assertEquals(0x087B61FF, theme.tint);
        assertEquals(0x0D7B61FF, theme.tile);
        assertEquals(0x477B61FF, theme.border);
        assertEquals(0x217B61FF, theme.pill);
    }
}
