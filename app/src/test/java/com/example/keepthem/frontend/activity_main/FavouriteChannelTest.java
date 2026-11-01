package com.example.keepthem.frontend.activity_main;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import com.example.keepthem.backend.channel.domain.ChannelType;
import com.example.keepthem.backend.channel.domain.ContactChannel;
import com.example.keepthem.backend.interaction.domain.Interaction;

import org.junit.Test;

import java.util.List;
import java.util.UUID;

/** The one channel Home's card shows for three or more: most used in the history, else first. */
public class FavouriteChannelTest {
    private static final UUID ANYA = UUID.randomUUID();
    private static final UUID OTHER = UUID.randomUUID();

    private final ContactChannel call = ContactChannel.create(ANYA, ChannelType.CALL, "+7");
    private final ContactChannel telegram = ContactChannel.create(ANYA, ChannelType.TELEGRAM, "@a");
    private final ContactChannel vk = ContactChannel.create(ANYA, ChannelType.VK, "id1");

    private static Interaction talk(UUID contact, ChannelType channel) {
        return Interaction.create(contact, 1L, channel, null);
    }

    @Test
    public void mostUsedInHistory_wins() {
        List<Interaction> talks =
                List.of(
                        talk(ANYA, ChannelType.TELEGRAM),
                        talk(ANYA, ChannelType.TELEGRAM),
                        talk(ANYA, ChannelType.CALL),
                        talk(OTHER, ChannelType.VK),
                        talk(OTHER, ChannelType.VK),
                        talk(OTHER, ChannelType.VK));

        assertEquals(telegram, FavouriteChannel.pick(List.of(call, telegram, vk), talks, ANYA));
    }

    @Test
    public void noHistory_firstSaved() {
        assertEquals(call, FavouriteChannel.pick(List.of(call, telegram, vk), List.of(), ANYA));
    }

    @Test
    public void tie_earlierSavedWins() {
        List<Interaction> talks =
                List.of(talk(ANYA, ChannelType.VK), talk(ANYA, ChannelType.CALL), talk(ANYA, null));

        assertEquals(call, FavouriteChannel.pick(List.of(call, telegram, vk), talks, ANYA));
    }

    @Test
    public void noChannels_none() {
        assertNull(FavouriteChannel.pick(List.of(), null, ANYA));
    }
}
