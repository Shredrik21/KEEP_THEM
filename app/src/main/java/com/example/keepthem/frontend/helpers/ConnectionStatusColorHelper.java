package com.example.keepthem.frontend.helpers;

import com.example.keepthem.R;
import com.example.keepthem.backend.contact.domain.ConnectionStatus;

public class ConnectionStatusColorHelper {
    private ConnectionStatusColorHelper() {}

    //TODO: Поправить цвета если надо
    public static int of(ConnectionStatus status) {
        return switch (status) {
            case HOT-> R.color.hot_orange;
            case WARM -> R.color.warm_yellow;
            case CHILLY -> R.color.neon_pink;
            case COLD -> R.color.cold_blue;
        };
    }
}
