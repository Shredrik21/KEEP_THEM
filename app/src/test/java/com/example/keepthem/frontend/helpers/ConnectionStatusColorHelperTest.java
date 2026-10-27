package com.example.keepthem.frontend.helpers;

import static org.junit.Assert.assertEquals;

import com.example.keepthem.R;
import com.example.keepthem.backend.contact.domain.ConnectionStatus;

import org.junit.Test;

/** Guards the status scale from docs/design/tokens.md: hot_orange → neon_pink → brand_violet → cold_blue. */
public class ConnectionStatusColorHelperTest {

    @Test
    public void of_followsDesignTokenScale() {
        assertEquals(R.color.hot_orange, ConnectionStatusColorHelper.of(ConnectionStatus.HOT));
        assertEquals(R.color.neon_pink, ConnectionStatusColorHelper.of(ConnectionStatus.WARM));
        assertEquals(R.color.brand_violet, ConnectionStatusColorHelper.of(ConnectionStatus.CHILLY));
        assertEquals(R.color.cold_blue, ConnectionStatusColorHelper.of(ConnectionStatus.COLD));
    }

    @Test
    public void textOf_isTheLightVariantOfEachStatus() {
        assertEquals(R.color.hot_orange_text, ConnectionStatusColorHelper.textOf(ConnectionStatus.HOT));
        assertEquals(R.color.neon_pink_text, ConnectionStatusColorHelper.textOf(ConnectionStatus.WARM));
        assertEquals(
                R.color.brand_violet_text, ConnectionStatusColorHelper.textOf(ConnectionStatus.CHILLY));
        assertEquals(R.color.cold_blue_text, ConnectionStatusColorHelper.textOf(ConnectionStatus.COLD));
    }
}
