package com.example.keepthem.frontend.activity_contacts;

import android.os.Bundle;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.keepthem.R;
import com.example.keepthem.di.AppContainer;

/** Contacts page: list of contacts with status stripes, fed by {@link ContactsViewModel}. */
public class ContactsFragment extends Fragment {

    public ContactsFragment() {
        super(R.layout.fragment_contacts);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        RecyclerView recyclerView = view.findViewById(R.id.contacts_recycler_view);
        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        ContactAdapter contactAdapter = new ContactAdapter();
        recyclerView.setAdapter(contactAdapter);

        ContactsViewModel viewModel =
                new ViewModelProvider(
                                this, AppContainer.from(requireContext()).getViewModelFactory())
                        .get(ContactsViewModel.class);
        viewModel.getContacts().observe(getViewLifecycleOwner(), contactAdapter::submitList);
    }
}
