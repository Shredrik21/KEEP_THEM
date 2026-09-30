//Obs
package com.example.keepthem.frontend.activity_main_ui;

import android.widget.TextView;

import com.example.keepthem.R;

public class WelcomeMessageHelper {

    public static void setDefaultWelcomeMessage(TextView welcomeCard) {
        setWelcomeMessage(welcomeCard, R.string.default_welcome_message);
    }
    public static void setWelcomeMessage(TextView welcomeCard, int welcomeMessageResId) {
        welcomeCard.setText(welcomeCard.getContext().getString(welcomeMessageResId));
    }
}
