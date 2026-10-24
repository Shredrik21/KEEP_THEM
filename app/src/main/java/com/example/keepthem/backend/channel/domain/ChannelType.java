package com.example.keepthem.backend.channel.domain;

/**
 * How the user keeps in touch with a contact. Stored in Room by name, so do not rename constants.
 */
public enum ChannelType {
    CALL,
    TELEGRAM,
    VK,
    MEET
}
