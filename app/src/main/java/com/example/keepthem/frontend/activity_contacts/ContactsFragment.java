package com.example.keepthem.frontend.activity_contacts;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.fragment.NavHostFragment;
import androidx.recyclerview.widget.ConcatAdapter;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.keepthem.R;
import com.example.keepthem.backend.contact.domain.ConnectionStatus;
import com.example.keepthem.di.AppContainer;
import com.example.keepthem.frontend.contact_detail.ContactDetailFragment;
import com.example.keepthem.frontend.helpers.RingArc;
import com.example.keepthem.frontend.helpers.TalkLogger;

import java.util.Collections;
import java.util.List;

/**
 * Contacts page of redesign W (spec, screen 3): search "Найти среди N" (case and ё/е ignored), the
 * round "+" that opens the add-contact sheet, and two sections from {@link ContactSections}: open
 * rings with the "we talked" check, closed rings by the freshest talk. Fed by {@link
 * ContactsViewModel}.
 */
public class ContactsFragment extends Fragment {

    private final SectionHeaderAdapter openHeader =
            new SectionHeaderAdapter(R.string.w_contacts_section_open);
    private final SectionHeaderAdapter closedHeader =
            new SectionHeaderAdapter(R.string.w_contacts_section_closed);
    private List<ContactListItem> allItems = Collections.emptyList();
    private ContactRowAdapter open;
    private ContactRowAdapter closed;
    private String query = "";

    private ContactsViewModel model;

    public ContactsFragment() {
        super(R.layout.fragment_contacts);
    }

    @Override
    public void onStart() {
        super.onStart();
        if (model != null) model.refresh(System.currentTimeMillis());
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        open = new ContactRowAdapter(this::openContact, this::logTalk);
        closed = new ContactRowAdapter(this::openContact, this::logTalk);
        RecyclerView recyclerView = view.findViewById(R.id.contacts_recycler_view);
        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        recyclerView.setAdapter(new ConcatAdapter(openHeader, open, closedHeader, closed));
        recyclerView.addItemDecoration(new HaloDecoration());

        view.findViewById(R.id.contacts_add_contact_button)
                .setOnClickListener(
                        v ->
                                NavHostFragment.findNavController(this)
                                        .navigate(R.id.action_pager_to_addContact));

        TextView emptyText = view.findViewById(R.id.contacts_empty_text);
        EditText search = view.findViewById(R.id.contacts_search);
        query = search.getText().toString();
        search.addTextChangedListener(
                new TextWatcher() {
                    @Override
                    public void beforeTextChanged(
                            CharSequence s, int start, int count, int after) {}

                    @Override
                    public void onTextChanged(CharSequence s, int start, int before, int count) {}

                    @Override
                    public void afterTextChanged(Editable s) {
                        query = s.toString();
                        render(emptyText);
                    }
                });

        ContactsViewModel viewModel =
                new ViewModelProvider(
                                this, AppContainer.from(requireContext()).getViewModelFactory())
                        .get(ContactsViewModel.class);
        model = viewModel;
        viewModel
                .getContacts()
                .observe(
                        getViewLifecycleOwner(),
                        items -> {
                            allItems = items;
                            search.setHint(getString(R.string.w_contacts_search, allItems.size()));
                            render(emptyText);
                        });
    }

    private void render(TextView emptyText) {
        ContactSections sections = ContactSections.of(allItems, query);
        open.submitList(sections.open);
        closed.submitList(sections.closed);
        openHeader.setCount(sections.open.size());
        openHeader.setVisible(!sections.open.isEmpty());
        closedHeader.setCount(sections.closed.size());
        closedHeader.setVisible(!sections.closed.isEmpty());
        emptyText.setText(
                allItems.isEmpty()
                        ? getString(R.string.contacts_empty_message)
                        : getString(R.string.w_contacts_not_found, query.trim()));
        emptyText.setVisibility(sections.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private void openContact(ContactListItem item) {
        NavHostFragment.findNavController(this)
                .navigate(
                        R.id.action_pager_to_contactDetail,
                        ContactDetailFragment.args(item.getId()));
    }

    /** A failed check: rebind so the row's ring and check come back. */
    private void refreshRows() {
        if (open != null) open.notifyDataSetChanged();
    }

    private void logTalk(ContactListItem item) {
        if (!isAdded() || getView() == null) return;
        TalkLogger.log(
                this,
                null,
                item.getId(),
                item.getLastInteraction(),
                item.getName(),
                null,
                null,
                null,
                this::refreshRows);
    }

    /**
     * Scrolls to the section of a status (null = top); used by the statistics page. The search is
     * cleared so the section is there.
     */
    public void showStatus(@Nullable ConnectionStatus status) {
        View root = getView();
        if (root == null) return;
        EditText search = root.findViewById(R.id.contacts_search);
        if (search.length() > 0) search.setText("");
        int position = 0;
        if (status != null && RingArc.isClosed(status)) {
            position = openHeader.getItemCount() + open.getItemCount();
        }
        RecyclerView list = root.findViewById(R.id.contacts_recycler_view);
        ((LinearLayoutManager) list.getLayoutManager()).scrollToPositionWithOffset(position, 0);
    }
}
