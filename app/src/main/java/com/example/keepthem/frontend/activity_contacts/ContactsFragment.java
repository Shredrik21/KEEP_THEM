package com.example.keepthem.frontend.activity_contacts;

import android.content.res.ColorStateList;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.fragment.NavHostFragment;
import androidx.recyclerview.widget.ConcatAdapter;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.keepthem.R;
import com.example.keepthem.backend.contact.domain.ConnectionStatus;
import com.example.keepthem.di.AppContainer;
import com.example.keepthem.frontend.activity_main.StatusCounts;
import com.example.keepthem.frontend.contact_detail.ChannelLauncher;
import com.example.keepthem.frontend.contact_detail.ContactDetailFragment;
import com.example.keepthem.frontend.helpers.Feedback;
import com.example.keepthem.frontend.helpers.ConnectionStatusColorHelper;
import com.example.keepthem.frontend.helpers.StatusCopy;
import com.example.keepthem.frontend.helpers.TalkLogger;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Contacts page (design canvas): status filter chips, the "waiting to hear from you" section
 * (CHILLY, COLD) above "in touch" (HOT, WARM), a check button on each row to log a talk and the FAB
 * that opens the add-contact sheet. Fed by {@link ContactsViewModel}.
 */
public class ContactsFragment extends Fragment {
    private static final int[] STATUS_CHIPS = {
        R.id.filter_hot, R.id.filter_warm, R.id.filter_chilly, R.id.filter_cold
    };

    private static final float EMPTY_CHIP_ALPHA = 0.4f;

    private final SectionHeaderAdapter waitingHeader =
            new SectionHeaderAdapter(R.string.contacts_section_waiting);
    private final SectionHeaderAdapter okHeader =
            new SectionHeaderAdapter(R.string.contacts_section_ok);
    private List<ContactListItem> allItems = Collections.emptyList();
    private ContactAdapter waiting;
    private ContactAdapter ok;
    @Nullable private ConnectionStatus filter;

    private ContactsViewModel model;

    @Override
    public void onStart() {
        super.onStart();
        if (model != null) model.refresh(System.currentTimeMillis());
    }

    public ContactsFragment() {
        super(R.layout.fragment_contacts);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        waiting = new ContactAdapter(this::openContact, this::logTalk, this::openChannel);
        ok = new ContactAdapter(this::openContact, this::logTalk, this::openChannel);
        RecyclerView recyclerView = view.findViewById(R.id.contacts_recycler_view);
        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        recyclerView.setAdapter(new ConcatAdapter(waitingHeader, waiting, okHeader, ok));

        view.findViewById(R.id.contacts_add_contact_button)
                .setOnClickListener(
                        v ->
                                NavHostFragment.findNavController(this)
                                        .navigate(R.id.action_pager_to_addContact));

        TextView emptyText = view.findViewById(R.id.contacts_empty_text);
        setUpFilter(view, () -> render(waiting, ok, emptyText));
        renderStatusCounts(view, StatusCounts.empty());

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
                            render(waiting, ok, emptyText);
                        });
        viewModel
                .getStatusCounts()
                .observe(getViewLifecycleOwner(), counts -> renderStatusCounts(view, counts));
    }

    private void setUpFilter(View root, Runnable onChange) {
        ConnectionStatus[] statuses = ConnectionStatus.values();
        for (int i = 0; i < STATUS_CHIPS.length; i++) {
            Chip chip = root.findViewById(STATUS_CHIPS[i]);
            chip.setChipIconTint(
                    ColorStateList.valueOf(
                            ContextCompat.getColor(
                                    requireContext(),
                                    ConnectionStatusColorHelper.of(statuses[i]))));
        }
        ChipGroup group = root.findViewById(R.id.contacts_filter_group);
        group.setOnCheckedStateChangeListener(
                (chipGroup, checked) -> {
                    filter = checked.isEmpty() ? null : statusOfChip(checked.get(0));
                    onChange.run();
                });
    }

    @Nullable
    private static ConnectionStatus statusOfChip(int chipId) {
        for (int i = 0; i < STATUS_CHIPS.length; i++) {
            if (STATUS_CHIPS[i] == chipId) return ConnectionStatus.values()[i];
        }
        return null;
    }

    private void render(ContactAdapter waiting, ContactAdapter ok, TextView emptyText) {
        List<ContactListItem> waitingItems = new ArrayList<>();
        List<ContactListItem> okItems = new ArrayList<>();
        for (ContactListItem item : allItems) {
            if (filter != null && item.getStatus() != filter) continue;
            (item.isWaiting() ? waitingItems : okItems).add(item);
        }
        waiting.submitList(waitingItems);
        ok.submitList(okItems);
        waitingHeader.setCount(waitingItems.size());
        waitingHeader.setVisible(!waitingItems.isEmpty());
        okHeader.setVisible(!okItems.isEmpty());
        boolean empty = waitingItems.isEmpty() && okItems.isEmpty();
        emptyText.setText(
                allItems.isEmpty()
                        ? R.string.contacts_empty_message
                        : R.string.contacts_filter_empty);
        emptyText.setVisibility(empty ? View.VISIBLE : View.GONE);
    }

    private void renderStatusCounts(View root, StatusCounts counts) {
        int total = 0;
        ConnectionStatus[] statuses = ConnectionStatus.values();
        for (int i = 0; i < STATUS_CHIPS.length; i++) {
            int count = counts.get(statuses[i]);
            total += count;
            Chip chip = root.findViewById(STATUS_CHIPS[i]);
            chip.setText(String.valueOf(count));
            chip.setAlpha(count == 0 ? EMPTY_CHIP_ALPHA : 1f);
            chip.setContentDescription(
                    getString(
                            R.string.status_count_description,
                            getString(StatusCopy.label(statuses[i])),
                            count));
        }
        ((Chip) root.findViewById(R.id.filter_all))
                .setText(getString(R.string.contacts_filter_all, total));
    }

    private void openContact(ContactListItem item) {
        NavHostFragment.findNavController(this)
                .navigate(
                        R.id.action_pager_to_contactDetail,
                        ContactDetailFragment.args(item.getId()));
    }

    private void openChannel(ContactListItem item) {
        if (item.getQuickChannel() == null) return;
        if (!ChannelLauncher.open(requireContext(), item.getQuickChannel())) {
            Feedback.error(requireView(), getString(R.string.channel_open_failed));
        }
    }

    /** A failed quick check: rebind so its button is active again. */
    private void refreshRows() {
        if (waiting != null) waiting.notifyDataSetChanged();
        if (ok != null) ok.notifyDataSetChanged();
    }

    private void logTalk(ContactListItem item) {
        View fab = requireView().findViewById(R.id.contacts_add_contact_button);
        TalkLogger.log(
                this,
                fab,
                item.getId(),
                item.getLastInteraction(),
                item.getName(),
                null,
                null,
                null,
                this::refreshRows);
    }

    /** Selects the filter chip of a status (null = all); used by the statistics page. */
    public void showStatus(@Nullable ConnectionStatus status) {
        View root = getView();
        if (root == null) return;
        int chip = R.id.filter_all;
        if (status != null) chip = STATUS_CHIPS[status.ordinal()];
        ((ChipGroup) root.findViewById(R.id.contacts_filter_group)).check(chip);
    }
}
