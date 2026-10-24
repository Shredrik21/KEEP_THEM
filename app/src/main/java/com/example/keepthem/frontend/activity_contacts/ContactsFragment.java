package com.example.keepthem.frontend.activity_contacts;

import android.os.Bundle;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.fragment.NavHostFragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.keepthem.R;
import com.example.keepthem.backend.contact.domain.ConnectionStatus;
import com.example.keepthem.di.AppContainer;
import com.example.keepthem.frontend.activity_main.StatusCircleHelper;
import com.example.keepthem.frontend.activity_main.StatusCounts;
import com.example.keepthem.frontend.contact_detail.ContactDetailFragment;

/**
 * Contacts page: header with the add button, status counters and the list of contacts with status
 * stripes, fed by {@link ContactsViewModel}.
 */
public class ContactsFragment extends Fragment {

    public ContactsFragment() {
        super(R.layout.fragment_contacts);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        RecyclerView recyclerView = view.findViewById(R.id.contacts_recycler_view);
        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        ContactAdapter contactAdapter =
                new ContactAdapter(
                        item ->
                                NavHostFragment.findNavController(this)
                                        .navigate(
                                                R.id.action_pager_to_contactDetail,
                                                ContactDetailFragment.args(item.getId())));
        recyclerView.setAdapter(contactAdapter);

        view.findViewById(R.id.contacts_add_contact_button)
                .setOnClickListener(
                        v ->
                                NavHostFragment.findNavController(this)
                                        .navigate(R.id.action_pager_to_addContact));

        View emptyText = view.findViewById(R.id.contacts_empty_text);
        renderStatusCounts(view, StatusCounts.empty());

        ContactsViewModel viewModel =
                new ViewModelProvider(
                                this, AppContainer.from(requireContext()).getViewModelFactory())
                        .get(ContactsViewModel.class);
        viewModel
                .getContacts()
                .observe(
                        getViewLifecycleOwner(),
                        items -> {
                            contactAdapter.submitList(items);
                            emptyText.setVisibility(items.isEmpty() ? View.VISIBLE : View.GONE);
                        });
        viewModel
                .getStatusCounts()
                .observe(getViewLifecycleOwner(), counts -> renderStatusCounts(view, counts));
    }

    private static void renderStatusCounts(View root, StatusCounts counts) {
        renderStatusCircle(root, R.id.hot_status, ConnectionStatus.HOT, counts);
        renderStatusCircle(root, R.id.warm_status, ConnectionStatus.WARM, counts);
        renderStatusCircle(root, R.id.chilly_status, ConnectionStatus.CHILLY, counts);
        renderStatusCircle(root, R.id.cold_status, ConnectionStatus.COLD, counts);
    }

    private static void renderStatusCircle(
            View root, int viewId, ConnectionStatus status, StatusCounts counts) {
        StatusCircleHelper.doCircle(root.findViewById(viewId), status, counts.get(status));
    }
}
