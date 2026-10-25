package com.example.keepthem.frontend.contact_detail;

import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.util.Log;

import com.example.keepthem.backend.channel.ChannelLinks;
import com.example.keepthem.backend.channel.domain.ContactChannel;

/** Opens a channel app; returns false when nothing could be opened. */
public final class ChannelLauncher {

    private static final String LOG_TAG = ChannelLauncher.class.getSimpleName();

    private ChannelLauncher() {}

    public static boolean open(Context context, ContactChannel channel) {
        String primary = ChannelLinks.primary(channel.getType(), channel.getHandle());
        if (primary == null) return false;
        String action = ChannelLinks.isDial(channel.getType()) ? Intent.ACTION_DIAL : Intent.ACTION_VIEW;
        if (start(context, action, primary)) return true;
        String fallback = ChannelLinks.fallback(channel.getType(), channel.getHandle());
        return fallback != null && start(context, Intent.ACTION_VIEW, fallback);
    }

    private static boolean start(Context context, String action, String uri) {
        try {
            context.startActivity(new Intent(action, Uri.parse(uri)));
            return true;
        } catch (ActivityNotFoundException e) {
            Log.w(LOG_TAG, "No app for " + uri);
            return false;
        }
    }
}
