//Obs
package com.example.keepthem.frontend.activity_main;

import android.widget.TextView;

import com.example.keepthem.R;

public class WelcomeMessageHelper {

    public static void setDefaultWelcomeMessage(TextView welcomeCard) {
        setWelcomeMessage(welcomeCard, R.string.default_welcome_message);
    }
    /** Dynamic greeting from {@link WelcomeMessages#pick}; null view is ignored. */
    public static void setWelcomeMessage(TextView welcomeCard, StatusCounts counts, int hourOfDay) {
        if (welcomeCard == null) return;
        WelcomeMessages.Message message = WelcomeMessages.pick(counts, hourOfDay);
        welcomeCard.setText(welcomeCard.getContext().getString(message.resId, message.count));
    }

    public static void setWelcomeMessage(TextView welcomeCard, int welcomeMessageResId) {
        if (welcomeCard == null) return;
        welcomeCard.setText(welcomeCard.getContext().getString(welcomeMessageResId));
    }
}
