//Obs
package com.example.keepthem.frontend.navigation;

import android.content.Context;
import android.util.Log;

import androidx.fragment.app.FragmentActivity;

public class RemoveFragmentAction implements NavigationAction{
    private static final String TAG = "RemoveFragmentAction";

    @Override
    public void navigate(Context context) {
        if (!(context instanceof FragmentActivity)) {
            Log.w(TAG, "Context is not FragmentActivity");
            return;
        }
        FragmentActivity activity = (FragmentActivity) context;
        activity.getSupportFragmentManager().popBackStack();
    }
}
