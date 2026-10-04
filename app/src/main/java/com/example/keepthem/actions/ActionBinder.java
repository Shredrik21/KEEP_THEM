//Obs
package com.example.keepthem.actions;

import android.view.View;

public class ActionBinder {
    private final View triggerView;
    private final Action action;

    private ActionBinder(View triggerView, Action action) {
        this.triggerView = triggerView;
        this.action = action;
        setupButton();
    }

    public static ActionBinder bind(View triggerView, Action action) {
        return new ActionBinder(triggerView, action);
    }

    private void setupButton() {
        triggerView.setOnClickListener(v -> action.execute(v.getContext()));
    }
}
