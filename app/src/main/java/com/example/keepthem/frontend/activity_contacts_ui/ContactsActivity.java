package com.example.keepthem.frontend.activity_contacts_ui;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.keepthem.R;
import com.example.keepthem.backend.models.Contact;
import com.example.keepthem.backend.repository.ContactRepository;

import java.util.List;

public class ContactsActivity extends AppCompatActivity {

    private ContactRepository contactRepository;
    private ContactAdapter contactAdapter;
    private RecyclerView recyclerView;

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_contacts);

        contactRepository = new ContactRepository(this);

        recyclerView = findViewById(R.id.recycler_view_contacts);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        loadContacts();
    }

    private void loadContacts() {
        List<Contact> contacts = contactRepository.getAllContacts();

        if (contacts.isEmpty()) {
            Toast.makeText(this, "Нет контактов", Toast.LENGTH_SHORT).show();
        }

        contactAdapter = new ContactAdapter(contacts);
        recyclerView.setAdapter(contactAdapter);
    }
}


