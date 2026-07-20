package com.example.keepthem.frontend.activity_main_ui;

import android.content.Context;
import android.widget.TextView;

import com.example.keepthem.R;

public class WelcomeMessageManager {

    private TextView welcomeCard;
    private Context context;

    public WelcomeMessageManager(TextView welcomeCard, Context context) {
        this.welcomeCard = welcomeCard;
        this.context = context;
    }

    public void setDefaultWelcome() {
        welcomeCard.setText(context.getString(R.string.welcome_message));
    }

    /*public void setWelcomeWithUser(String username) {
        String message = context.getString(R.string.welcome_message_user);
        welcomeCard.setText(String.format(message, username));
    }

    public void setTimeBasedWelcome() {
        int hour = java.time.LocalTime.now().getHour();
        String message;

        if (hour >= 5 && hour < 12) {
            message = context.getString(R.string.good_morning);
        } else if (hour >= 12 && hour < 18) {
            message = context.getString(R.string.good_afternoon);
        } else if (hour >= 18 && hour < 23) {
            message = context.getString(R.string.good_evening);
        } else {
            message = context.getString(R.string.good_night);
        }

        welcomeCard.setText(message);
    }

    public void setRandomWelcome() {
        String[] messages = {
                context.getString(R.string.welcome_message),
                context.getString(R.string.welcome_message_user, "Друг"),
                context.getString(R.string.good_morning),
                context.getString(R.string.good_afternoon)
        };

        int randomIndex = (int) (Math.random() * messages.length);
        welcomeCard.setText(messages[randomIndex]);
    }

    public void setUserAndTimeWelcome(String username) {
        int hour = java.time.LocalTime.now().getHour();
        String timeGreeting;

        if (hour >= 5 && hour < 12) {
            timeGreeting = context.getString(R.string.good_morning);
        } else if (hour >= 12 && hour < 18) {
            timeGreeting = context.getString(R.string.good_afternoon);
        } else if (hour >= 18 && hour < 23) {
            timeGreeting = context.getString(R.string.good_evening);
        } else {
            timeGreeting = context.getString(R.string.good_night);
        }

        String finalMessage = String.format(context.getString(R.string.welcome_time_user), timeGreeting, username);
        welcomeCard.setText(finalMessage);
    }*/
}
