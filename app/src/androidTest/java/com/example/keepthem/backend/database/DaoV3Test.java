package com.example.keepthem.backend.database;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import androidx.room.Room;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.example.keepthem.backend.channel.data.ContactChannelEntity;
import com.example.keepthem.backend.channel.domain.ChannelType;
import com.example.keepthem.backend.contact.data.ContactEntity;
import com.example.keepthem.backend.interaction.data.InteractionEntity;
import com.example.keepthem.backend.note.data.NoteEntity;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.List;
import java.util.UUID;

/** DAO behaviour of schema v3 on an in-memory Room database. */
@RunWith(AndroidJUnit4.class)
public class DaoV3Test {

    private KEEP_THEM_DATABASE db;

    @Before
    public void setUp() {
        db =
                Room.inMemoryDatabaseBuilder(
                                ApplicationProvider.getApplicationContext(),
                                KEEP_THEM_DATABASE.class)
                        .allowMainThreadQueries()
                        .build();
    }

    @After
    public void tearDown() {
        db.close();
    }

    @Test
    public void insertContactWithFirstInteraction_writesBothRows() {
        ContactEntity contact = contact(1_000L);

        db.contactDao().insertContactWithFirstInteraction(contact, interaction(contact.id, 1_000L));

        List<InteractionEntity> history = db.interactionDao().getForContact(contact.id);
        assertEquals(1, history.size());
        assertEquals(1_000L, history.get(0).timestamp);
        assertNull(history.get(0).channel);
    }

    @Test
    public void recordInteraction_raisesLastInteractionAndKeepsNewestFirst() {
        ContactEntity contact = contact(1_000L);
        db.contactDao().insertContact(contact);

        InteractionEntity newer = interaction(contact.id, 5_000L);
        newer.channel = ChannelType.TELEGRAM;
        db.interactionDao().recordInteraction(newer);
        db.interactionDao().recordInteraction(interaction(contact.id, 3_000L));

        assertEquals(5_000L, db.contactDao().getContactById(contact.id).lastInteraction);
        List<InteractionEntity> history = db.interactionDao().getForContact(contact.id);
        assertEquals(5_000L, history.get(0).timestamp);
        assertEquals(ChannelType.TELEGRAM, history.get(0).channel);
        assertEquals(3_000L, history.get(1).timestamp);
    }

    @Test
    public void deleteContact_cascadesToInteractionsNotesAndChannels() {
        ContactEntity contact = contact(1_000L);
        db.contactDao().insertContactWithFirstInteraction(contact, interaction(contact.id, 1_000L));
        db.noteDao().insertNote(note(contact.id));
        db.contactChannelDao().insertChannel(channel(contact.id));

        db.contactDao().deleteContactById(contact.id);

        assertTrue(db.interactionDao().getForContact(contact.id).isEmpty());
        assertTrue(db.noteDao().getForContact(contact.id).isEmpty());
        assertTrue(db.contactChannelDao().getForContact(contact.id).isEmpty());
    }

    @Test
    public void notesAndChannels_roundTrip() {
        ContactEntity contact = contact(1_000L);
        db.contactDao().insertContact(contact);
        NoteEntity note = note(contact.id);
        db.noteDao().insertNote(note);
        db.contactChannelDao().insertChannel(channel(contact.id));

        note.title = "Birthday";
        db.noteDao().updateNote(note);

        assertEquals("Birthday", db.noteDao().getForContact(contact.id).get(0).title);
        ContactChannelEntity stored = db.contactChannelDao().getForContact(contact.id).get(0);
        assertEquals(ChannelType.CALL, stored.type);
        assertEquals("+70000000000", stored.handle);
    }

    @Test(expected = android.database.sqlite.SQLiteConstraintException.class)
    public void insertInteraction_forUnknownContactFails() {
        db.interactionDao().insertInteraction(interaction(UUID.randomUUID(), 1_000L));
    }

    private static ContactEntity contact(long lastInteraction) {
        ContactEntity contact = new ContactEntity();
        contact.id = UUID.randomUUID();
        contact.name = "Anna";
        contact.thresholdDays = 7;
        contact.lastInteraction = lastInteraction;
        return contact;
    }

    private static InteractionEntity interaction(UUID contactId, long timestamp) {
        InteractionEntity interaction = new InteractionEntity();
        interaction.id = UUID.randomUUID();
        interaction.contactId = contactId;
        interaction.timestamp = timestamp;
        return interaction;
    }

    private static NoteEntity note(UUID contactId) {
        NoteEntity note = new NoteEntity();
        note.id = UUID.randomUUID();
        note.contactId = contactId;
        note.title = "Call back";
        note.notificationDate = 2_000L;
        return note;
    }

    private static ContactChannelEntity channel(UUID contactId) {
        ContactChannelEntity channel = new ContactChannelEntity();
        channel.id = UUID.randomUUID();
        channel.contactId = contactId;
        channel.type = ChannelType.CALL;
        channel.handle = "+70000000000";
        return channel;
    }
}
