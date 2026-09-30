//Obs
package com.example.keepthem.frontend.navigation;

import android.widget.TextView;

public class ButtonManager {
    private final TextView button;
    private final NavigationAction action;

    private ButtonManager(TextView button, NavigationAction action) {
        this.button = button;
        this.action = action;
        setupButton();
    }

    public static ButtonManager forAction(TextView button, NavigationAction action) {
        return new ButtonManager(button, action);
    }

    private void setupButton() {
        button.setOnClickListener(v -> action.navigate(v.getContext()));
    }
}
