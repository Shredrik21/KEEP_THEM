package com.example.keepthem.frontend.activity_main;

import androidx.annotation.Nullable;

import com.example.keepthem.backend.channel.domain.ChannelType;
import com.example.keepthem.backend.channel.domain.ContactChannel;
import com.example.keepthem.backend.interaction.domain.Interaction;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * The way to get in touch Home's card shows when a person has three or more (spec
 * motion-home-contacts, card A): the channel type used most often in the talks with this person;
 * with no history, or a tie with an earlier one, the first saved channel wins.
 */
final class FavouriteChannel {

    private FavouriteChannel() {}

    @Nullable
    static ContactChannel pick(
            List<ContactChannel> channels, @Nullable List<Interaction> talks, UUID contactId) {
        if (channels.isEmpty()) return null;
        Map<ChannelType, Integer> used = new EnumMap<>(ChannelType.class);
        if (talks != null) {
            for (Interaction talk : talks) {
                if (!contactId.equals(talk.getContactId()) || talk.getChannel() == null) continue;
                used.merge(talk.getChannel(), 1, Integer::sum);
            }
        }
        ContactChannel best = channels.get(0);
        int bestCount = used.getOrDefault(best.getType(), 0);
        for (ContactChannel channel : channels) {
            int count = used.getOrDefault(channel.getType(), 0);
            if (count > bestCount) {
                best = channel;
                bestCount = count;
            }
        }
        return best;
    }
}
