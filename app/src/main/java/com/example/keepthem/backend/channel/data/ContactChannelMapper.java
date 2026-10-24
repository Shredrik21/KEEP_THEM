package com.example.keepthem.backend.channel.data;

import com.example.keepthem.backend.channel.domain.ContactChannel;

import java.util.ArrayList;
import java.util.List;

public final class ContactChannelMapper {
    private ContactChannelMapper() {}

    public static ContactChannel toDomain(ContactChannelEntity entity) {
        return new ContactChannel(entity.id, entity.contactId, entity.type, entity.handle);
    }

    public static ContactChannelEntity toEntity(ContactChannel channel) {
        ContactChannelEntity entity = new ContactChannelEntity();
        entity.id = channel.getId();
        entity.contactId = channel.getContactId();
        entity.type = channel.getType();
        entity.handle = channel.getHandle();
        return entity;
    }

    public static List<ContactChannel> toDomain(List<ContactChannelEntity> entities) {
        List<ContactChannel> result = new ArrayList<>();
        if (entities == null) return result;
        for (ContactChannelEntity entity : entities) result.add(toDomain(entity));
        return result;
    }
}
