package com.example.keepthem.frontend.activity_add_contact;

import androidx.annotation.Nullable;

import com.example.keepthem.backend.contact.domain.Contact;

import java.util.List;

/** "&lt;Имя&gt; уже есть в контактах": a saved contact with the typed name, case aside. */
public final class DuplicateName {

    private DuplicateName() {}

    /** The first contact named like {@code typed} (trimmed, any case), or null. */
    @Nullable
    public static Contact find(@Nullable List<Contact> contacts, @Nullable String typed) {
        if (contacts == null || typed == null) return null;
        String name = typed.trim();
        if (name.isEmpty()) return null;
        for (Contact contact : contacts) {
            String saved = contact.getName();
            if (saved != null && saved.trim().equalsIgnoreCase(name)) return contact;
        }
        return null;
    }
}
