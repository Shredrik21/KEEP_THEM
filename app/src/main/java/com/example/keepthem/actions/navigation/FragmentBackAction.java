package com.example.keepthem.actions.navigation;

import android.content.Context;
import android.util.Log;
import android.view.View;

import androidx.fragment.app.FragmentActivity;

import com.example.keepthem.actions.Action;

public class FragmentBackAction implements Action {
    private static final String TAG = "FragmentBackAction";

    private final int containerToHide;
    private final int viewToShow;

    public FragmentBackAction(int containerToHide, int viewToShow) {
        this.containerToHide = containerToHide;
        this.viewToShow = viewToShow;
    }

    @Override
    public void execute(Context context) {
        if (!(context instanceof FragmentActivity)) {
            Log.w(TAG, "Context is not FragmentActivity");
            return;
        }
        FragmentActivity activity = (FragmentActivity) context;

        View container = activity.findViewById(containerToHide);
        if (container != null) container.setVisibility(View.GONE);
        else Log.w(TAG, "containerToHide not found: " + containerToHide);

        View view = activity.findViewById(viewToShow);
        if (view != null) view.setVisibility(View.VISIBLE);
        else Log.w(TAG, "viewToShow not found: " + viewToShow);

        activity.getSupportFragmentManager().popBackStack();
    }
}