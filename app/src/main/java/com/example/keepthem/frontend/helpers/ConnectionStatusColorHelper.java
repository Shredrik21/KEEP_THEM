package com.example.keepthem.frontend.helpers;

import com.example.keepthem.R;
import com.example.keepthem.backend.contact.domain.ConnectionStatus;

/** The only status → colour map of the app; the scale is defined in docs/design/tokens.md. */
public class ConnectionStatusColorHelper {
    private ConnectionStatusColorHelper() {}

    public static int of(ConnectionStatus status) {
        return switch (status) {
            case HOT-> R.color.hot_orange;
            case WARM -> R.color.neon_pink;
            case CHILLY -> R.color.brand_violet;
            case COLD -> R.color.cold_blue;
        };
    }
}
