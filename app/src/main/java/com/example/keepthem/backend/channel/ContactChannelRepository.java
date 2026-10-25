package com.example.keepthem.backend.channel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.Transformations;

import com.example.keepthem.backend.channel.data.ContactChannelDao;
import com.example.keepthem.backend.channel.data.ContactChannelMapper;
import com.example.keepthem.backend.channel.domain.ContactChannel;
import com.example.keepthem.backend.repository.ContactRepository;
import com.example.keepthem.backend.repository.WriteRunner;

import java.util.List;
import java.util.UUID;

/** Channels of a contact. UI arrives in phase 5, intents in phase 7. */
public class ContactChannelRepository {
    private final ContactChannelDao channelDao;
    private final WriteRunner writer;

    public ContactChannelRepository(ContactChannelDao channelDao, WriteRunner writer) {
        this.channelDao = channelDao;
        this.writer = writer;
    }

    public LiveData<List<ContactChannel>> observeForContact(UUID contactId) {
        return Transformations.map(
                channelDao.observeForContact(contactId), ContactChannelMapper::toDomain);
    }

    public LiveData<List<ContactChannel>> observeAll() {
        return Transformations.map(channelDao.observeAll(), ContactChannelMapper::toDomain);
    }

    public void insertChannel(ContactChannel channel, ContactRepository.CallbackWrite callback) {
        writer.run(
                () -> channelDao.insertChannel(ContactChannelMapper.toEntity(channel)), callback);
    }

    public void deleteChannelById(UUID id, ContactRepository.CallbackWrite callback) {
        writer.run(() -> channelDao.deleteChannelById(id), callback);
    }
}
