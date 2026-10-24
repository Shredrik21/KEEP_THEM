package com.example.keepthem.backend.interaction.data;

import com.example.keepthem.backend.interaction.domain.Interaction;

import java.util.ArrayList;
import java.util.List;

public final class InteractionMapper {
    private InteractionMapper() {}

    public static Interaction toDomain(InteractionEntity entity) {
        return new Interaction(
                entity.id, entity.contactId, entity.timestamp, entity.channel, entity.comment);
    }

    public static InteractionEntity toEntity(Interaction interaction) {
        InteractionEntity entity = new InteractionEntity();
        entity.id = interaction.getId();
        entity.contactId = interaction.getContactId();
        entity.timestamp = interaction.getTimestamp();
        entity.channel = interaction.getChannel();
        entity.comment = interaction.getComment();
        return entity;
    }

    public static List<Interaction> toDomain(List<InteractionEntity> entities) {
        List<Interaction> result = new ArrayList<>();
        if (entities == null) return result;
        for (InteractionEntity entity : entities) result.add(toDomain(entity));
        return result;
    }
}
