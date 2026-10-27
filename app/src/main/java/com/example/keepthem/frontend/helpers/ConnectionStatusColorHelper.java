package com.example.keepthem.frontend.helpers;

import com.example.keepthem.R;
import com.example.keepthem.backend.contact.domain.ConnectionStatus;

/** The only status → colour map of the app; the scale is defined in docs/design/tokens.md. */
public class ConnectionStatusColorHelper {
    private ConnectionStatusColorHelper() {}

    /** Ring, dot and bar colour of a status. */
    public static int of(ConnectionStatus status) {
        return switch (status) {
            case HOT -> R.color.hot_orange;
            case WARM -> R.color.neon_pink;
            case CHILLY -> R.color.brand_violet;
            case COLD -> R.color.cold_blue;
        };
    }

    /** Lighter variant of {@link #of} for text and icons on the dark background (redesign W). */
    public static int textOf(ConnectionStatus status) {
        return switch (status) {
            case HOT -> R.color.hot_orange_text;
            case WARM -> R.color.neon_pink_text;
            case CHILLY -> R.color.brand_violet_text;
            case COLD -> R.color.cold_blue_text;
        };
    }
}
