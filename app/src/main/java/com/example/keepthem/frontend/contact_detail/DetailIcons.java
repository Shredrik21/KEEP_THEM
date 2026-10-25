package com.example.keepthem.frontend.contact_detail;

import androidx.annotation.DrawableRes;

import com.example.keepthem.R;
import com.example.keepthem.backend.channel.domain.ChannelType;

/** Monochrome outline icon of a channel, shared by rows, tiles and sheets. */
public final class DetailIcons {

    private DetailIcons() {}

    @DrawableRes
    public static int of(ChannelType type) {
        switch (type) {
            case CALL:
                return R.drawable.ic_channel_call;
            case TELEGRAM:
                return R.drawable.ic_channel_telegram;
            case VK:
                return R.drawable.ic_channel_vk;
            default:
                return R.drawable.ic_channel_meet;
        }
    }
}
