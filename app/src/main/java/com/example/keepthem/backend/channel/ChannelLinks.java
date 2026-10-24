package com.example.keepthem.backend.channel;

import com.example.keepthem.backend.channel.domain.ChannelType;

/**
 * Builds the URI that opens a channel app from a stored handle (phase 7). Plain Java, so it is
 * tested on the JVM; {@code ChannelIntents} wraps the result into an Intent.
 */
public final class ChannelLinks {

    private ChannelLinks() {}

    /** Primary URI, or null when the channel has no app (MEET) or the handle is unusable. */
    public static String primary(ChannelType type, String handle) {
        String h = handle == null ? "" : handle.trim();
        if (h.isEmpty()) return null;
        switch (type) {
            case CALL: {
                String digits = h.replaceAll("[^0-9+]", "");
                return digits.isEmpty() ? null : "tel:" + digits;
            }
            case TELEGRAM: {
                if (isUrl(h)) return h;
                String name = stripAt(h);
                return name.isEmpty() ? null : "tg://resolve?domain=" + name;
            }
            case VK: {
                if (isUrl(h)) return h;
                String name = stripAt(h);
                return name.isEmpty() ? null : "https://vk.com/" + name;
            }
            default:
                return null;
        }
    }

    /** Web fallback when no app handles {@link #primary}; null when there is none. */
    public static String fallback(ChannelType type, String handle) {
        if (type != ChannelType.TELEGRAM || handle == null) return null;
        String h = handle.trim();
        if (isUrl(h)) return null;
        String name = stripAt(h);
        return name.isEmpty() ? null : "https://t.me/" + name;
    }

    /** CALL opens the dialer (ACTION_DIAL); others are ACTION_VIEW. */
    public static boolean isDial(ChannelType type) {
        return type == ChannelType.CALL;
    }

    private static boolean isUrl(String h) {
        return h.startsWith("https://") || h.startsWith("http://");
    }

    private static String stripAt(String h) {
        String name = h.startsWith("@") ? h.substring(1) : h;
        return name.replaceAll("[^A-Za-z0-9_.]", "");
    }
}
