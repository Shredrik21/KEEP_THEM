package com.example.keepthem.frontend.activity_contacts;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.EditText;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.fragment.NavHostFragment;
import androidx.recyclerview.widget.ConcatAdapter;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.keepthem.R;
import com.example.keepthem.backend.contact.domain.ConnectionStatus;
import com.example.keepthem.di.AppContainer;
import com.example.keepthem.frontend.activity_main.MainViewModel;
import com.example.keepthem.frontend.contact_detail.ContactDetailFragment;
import com.example.keepthem.frontend.helpers.Entrance;
import com.example.keepthem.frontend.helpers.HoldTalkLayout;
import com.example.keepthem.frontend.helpers.ReminderPick;
import com.example.keepthem.frontend.helpers.RingArc;
import com.example.keepthem.frontend.helpers.StatusRingView;
import com.example.keepthem.frontend.helpers.TalkLogger;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Contacts page of redesign W (spec, screen 3): search "Найти среди N" (case and ё/е ignored), the
 * round "+" that opens the add-contact sheet, and two sections from {@link ContactSections}: open
 * rings as a grid of rings four a row on top, closed rings as row cards by the freshest talk (spec
 * motion-home-contacts, item 4). A finger held on a ring or a row closes the ring and marks the
 * talk; horizontal swipes only page. Each time the page comes on
 * screen its items rise in one after another, their rings draw themselves in and the number in the
 * search counts up (item 5); on the first visit of the session one ring starts to close and rolls
 * back as a hint of the hold (item 6).
 * Fed by {@link ContactsViewModel}.
 */
public class ContactsFragment extends Fragment {
    /** Within 6–8dp, from 85% (developer 2026-10-31: content never disappears). */
    private static final float CASCADE_RISE_DP = 8f;

    /** Ordinary return to the page: the rings only finish drawing from 70% of their length. */
    private static final float SOFT_RING_FROM = 0.7f;

    private static final long CASCADE_MS = 360L;
    private static final long CASCADE_STEP_MS = 40L;
    private static final long RINGS_FROM_MS = 120L;
    private static final long COUNT_MS = 600L;
    private static final long HINT_DELAY_MS = 900L;
    private static final long GRID_MOTION_MS = 250L;

    /** The hold hint plays once per process: "при первом входе за сессию". */
    private static boolean hinted;

    /** The list the full cascade last played for, shared by every copy of the page. */
    @Nullable private static List<ContactListItem> entered;

    private final SectionHeaderAdapter openHeader =
            new SectionHeaderAdapter(R.string.w_contacts_section_open);
    private final SectionHeaderAdapter closedHeader =
            new SectionHeaderAdapter(R.string.w_contacts_section_closed);
    private List<ContactListItem> allItems = Collections.emptyList();
    private RingGridAdapter grid;
    private ContactRowAdapter closed;
    private String query = "";
    private boolean loaded;
    private boolean entrancePending;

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
    public void onResume() {
        super.onResume();
        entrancePending = true;
        if (loaded) playEntrance();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        loaded = false;

        grid = new RingGridAdapter(this::openContact, this::logTalk);
        closed = new ContactRowAdapter(this::openContact, this::logTalk);
        RecyclerView recyclerView = view.findViewById(R.id.contacts_recycler_view);
        GridLayoutManager layout = new GridLayoutManager(requireContext(), RingGridAdapter.COLUMNS);
        // Rings take a quarter of the width; headers and row cards the whole row.
        layout.setSpanSizeLookup(
                new GridLayoutManager.SpanSizeLookup() {
                    @Override
                    public int getSpanSize(int position) {
                        int first = openHeader.getItemCount();
                        boolean ring = position >= first && position < first + grid.getItemCount();
                        return ring ? 1 : RingGridAdapter.COLUMNS;
                    }
                });
        recyclerView.setLayoutManager(layout);
        recyclerView.setAdapter(new ConcatAdapter(openHeader, grid, closedHeader, closed));
        // A tap on "Пора пообщаться" folds the opened section; rows move softly in 250 ms.
        openHeader.setOnClick(() -> grid.collapse());
        RecyclerView.ItemAnimator animator = recyclerView.getItemAnimator();
        if (animator != null) {
            animator.setAddDuration(GRID_MOTION_MS);
            animator.setRemoveDuration(GRID_MOTION_MS);
            animator.setMoveDuration(GRID_MOTION_MS);
        }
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

        // Shared by the activity: the endless pager makes a new copy of this page on each visit,
        // and a copy of its own would load the list from Room again, an empty frame first.
        ContactsViewModel viewModel =
                new ViewModelProvider(
                                requireActivity(),
                                AppContainer.from(requireContext()).getViewModelFactory())
                        .get(ContactsViewModel.class);
        model = viewModel;
        // Bell marks come from the notes Home already watches (activity-scoped MainViewModel).
        new ViewModelProvider(
                        requireActivity(),
                        AppContainer.from(requireContext()).getViewModelFactory())
                .get(MainViewModel.class)
                .getReminders()
                .observe(
                        getViewLifecycleOwner(),
                        notes -> {
                            ReminderPick.Marks marks =
                                    new ReminderPick.Marks(
                                            ReminderPick.byContact(notes),
                                            ReminderPick.endOfToday(System.currentTimeMillis()));
                            grid.setReminders(marks);
                            closed.setReminders(marks);
                        });
        viewModel
                .getContacts()
                .observe(
                        getViewLifecycleOwner(),
                        items -> {
                            allItems = items;
                            search.setHint(searchHint(allItems.size()));
                            render(emptyText);
                            loaded = true;
                            if (entrancePending) playEntrance();
                        });
    }

    private String searchHint(long count) {
        return getString(R.string.w_contacts_search, (int) count);
    }

    private void render(TextView emptyText) {
        ContactSections sections = ContactSections.of(allItems, query);
        grid.submitPeople(sections.open);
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

    /**
     * onResume comes once the pager has settled on the page, so it is already visible. The full
     * cascade plays on the first show of the session or with new data, after the layout of the list
     * and before its first frame; an ordinary return only redraws the rings softly.
     */
    private void playEntrance() {
        entrancePending = false;
        View root = getView();
        if (root == null || !Entrance.enabled()) return;
        RecyclerView list = root.findViewById(R.id.contacts_recycler_view);
        if (allItems.equals(entered)) {
            for (StatusRingView ring : rings(list, new ArrayList<>())) {
                ring.playIn(0L, SOFT_RING_FROM);
            }
            return;
        }
        entered = allItems;
        list.getViewTreeObserver()
                .addOnPreDrawListener(
                        new ViewTreeObserver.OnPreDrawListener() {
                            @Override
                            public boolean onPreDraw() {
                                list.getViewTreeObserver().removeOnPreDrawListener(this);
                                if (getView() != null) cascade(root, list);
                                return true;
                            }
                        });
        list.invalidate();
    }

    /**
     * The search row, then every item of the list (each ring of the grid on its own) rise 8dp from
     * 85% 40ms apart; each ring draws itself in with its item and "Найти среди N" counts up.
     */
    private void cascade(View root, RecyclerView list) {
        int step = 0;
        Entrance.rise(root.findViewById(R.id.contacts_top_row), CASCADE_RISE_DP, CASCADE_MS, 0L);
        step++;
        HoldTalkLayout firstRow = null;
        for (int i = 0; i < list.getChildCount(); i++) {
            View item = list.getChildAt(i);
            enterItem(item, step++);
            if (firstRow == null && item instanceof HoldTalkLayout) {
                firstRow = (HoldTalkLayout) item;
            }
        }
        EditText search = root.findViewById(R.id.contacts_search);
        Entrance.countUp(allItems.size(), COUNT_MS, 0L, n -> search.setHint(searchHint(n)));
        if (!hinted && firstRow != null) {
            hinted = true;
            firstRow.hint(HINT_DELAY_MS);
        }
    }

    private static void enterItem(View item, int step) {
        Entrance.rise(item, CASCADE_RISE_DP, CASCADE_MS, step * CASCADE_STEP_MS);
        StatusRingView ring = findRing(item);
        if (ring != null) ring.playIn(RINGS_FROM_MS + step * CASCADE_STEP_MS);
    }

    private static List<StatusRingView> rings(View view, List<StatusRingView> found) {
        if (view instanceof StatusRingView) {
            found.add((StatusRingView) view);
        } else if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) rings(group.getChildAt(i), found);
        }
        return found;
    }

    @Nullable
    private static StatusRingView findRing(View view) {
        if (view instanceof StatusRingView) return (StatusRingView) view;
        if (!(view instanceof ViewGroup)) return null;
        ViewGroup group = (ViewGroup) view;
        for (int i = 0; i < group.getChildCount(); i++) {
            StatusRingView ring = findRing(group.getChildAt(i));
            if (ring != null) return ring;
        }
        return null;
    }

    private void openContact(ContactListItem item) {
        NavHostFragment.findNavController(this)
                .navigate(
                        R.id.action_pager_to_contactDetail,
                        ContactDetailFragment.args(item.getId()));
    }

    /** A failed talk: rebind so the row's ring and check come back. */
    private void refreshRows() {
        if (closed != null) closed.notifyDataSetChanged();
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
            position = openHeader.getItemCount() + grid.getItemCount();
        }
        RecyclerView list = root.findViewById(R.id.contacts_recycler_view);
        ((LinearLayoutManager) list.getLayoutManager()).scrollToPositionWithOffset(position, 0);
    }
}
