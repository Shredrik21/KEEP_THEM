//Obs
package com.example.keepthem.actions.navigation;

import android.content.Context;
import android.util.Log;
import android.view.View;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.fragment.app.FragmentContainerView;

import com.example.keepthem.actions.Action;

public class OpenFragmentAction implements Action {
    private static final String TAG = "OpenFragmentAction";

    private final Class<? extends Fragment> fragmentClass;
    private final int containerId;
    private final int viewToHideId;

    public OpenFragmentAction(Class<? extends Fragment> fragmentClass,
                              int containerId,
                              int viewToHideId) {
        this.fragmentClass = fragmentClass;
        this.containerId = containerId;
        this.viewToHideId = viewToHideId;
    }

    public OpenFragmentAction(Class<? extends Fragment> fragmentClass, int containerId) {
        this(fragmentClass, containerId, View.NO_ID);
    }

    @Override
    public void execute(Context context) {
        if (!(context instanceof FragmentActivity)) {
            Log.w(TAG, "Context is not FragmentActivity");
            return;
        }
        if (containerId <= 0) {
            Log.w(TAG, "Invalid containerId: " + containerId);
            return;
        }

        FragmentActivity activity = (FragmentActivity) context;

        if (viewToHideId != View.NO_ID) {
            View toHide = activity.findViewById(viewToHideId);
            if (toHide != null) {
                toHide.setVisibility(View.GONE);
            } else {
                Log.w(TAG, "viewToHide not found: " + viewToHideId);
            }
        }

        FragmentContainerView container = activity.findViewById(containerId);
        if (container == null) {
            Log.w(TAG, "container not found: " + containerId);
            return;
        }
        container.setVisibility(View.VISIBLE);
        Fragment fragment;
        try {
            fragment = activity.getSupportFragmentManager()
                    .getFragmentFactory()
                    .instantiate(activity.getClassLoader(), fragmentClass.getName());
        } catch (Exception e) {
            Log.e(TAG, "Cannot instantiate fragment: " + fragmentClass.getName(), e);
            return;
        }

        Fragment current = activity.getSupportFragmentManager().findFragmentById(containerId);
        if (current != null && current.getClass() == fragmentClass) {
            Log.d(TAG, "Fragment already shown");
            return;
        }

        activity.getSupportFragmentManager()
                .beginTransaction()
                .replace(containerId, fragment)
                .addToBackStack(null)
                .commit();
    }
}
