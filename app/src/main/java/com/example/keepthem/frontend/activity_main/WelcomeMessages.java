package com.example.keepthem.frontend.activity_main;

import com.example.keepthem.R;
import com.example.keepthem.backend.contact.domain.ConnectionStatus;

/** Picks the greeting on Home from status counters and the hour of day (phase 9). */
public final class WelcomeMessages {

    /** String resource and its single integer argument (0 when unused). */
    public static final class Message {
        public final int resId;
        public final int count;

        Message(int resId, int count) {
            this.resId = resId;
            this.count = count;
        }
    }

    private WelcomeMessages() {}

    public static Message pick(StatusCounts counts, int hourOfDay) {
        int cold = counts.get(ConnectionStatus.COLD);
        int chilly = counts.get(ConnectionStatus.CHILLY);
        int hot = counts.get(ConnectionStatus.HOT);
        int warm = counts.get(ConnectionStatus.WARM);
        int total = cold + chilly + hot + warm;
        if (total == 0) return new Message(R.string.welcome_empty, 0);
        if (cold > 0) return new Message(R.string.welcome_cold, cold);
        if (chilly > 0) return new Message(R.string.welcome_chilly, chilly);
        if (hourOfDay < 12) return new Message(R.string.welcome_all_good_morning, 0);
        return new Message(R.string.welcome_all_good, 0);
    }
}
