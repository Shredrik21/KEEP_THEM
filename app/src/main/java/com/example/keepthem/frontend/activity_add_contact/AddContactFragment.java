package com.example.keepthem.frontend.activity_add_contact;

import android.animation.ValueAnimator;
import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.DialogInterface;
import android.content.Intent;
import android.database.Cursor;
import android.graphics.RenderEffect;
import android.graphics.Shader;
import android.net.Uri;
import android.os.Bundle;
import android.os.SystemClock;
import android.provider.ContactsContract;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.view.animation.PathInterpolator;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.TextView;

import androidx.activity.result.ActivityResult;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;

import com.example.keepthem.R;
import com.example.keepthem.backend.AppSettings;
import com.example.keepthem.backend.channel.domain.ChannelType;
import com.example.keepthem.backend.contact.domain.Contact;
import com.example.keepthem.di.AppContainer;
import com.example.keepthem.frontend.activity_main.MainActivity;
import com.example.keepthem.frontend.contact_detail.ContactDetailFragment;
import com.example.keepthem.frontend.helpers.Feedback;
import com.example.keepthem.usecase.contact.CreateContactUseCase;
import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Add-contact sheet v6 over the blurred home screen (mockup
 * docs/design/mockups/add-contact-v6.html, ADR-22): the typed name closes the {@link NameRingView};
 * the term ({@link TermPanel}), channels ({@link ChannelTiles}) and notes ({@link FormNotes}) are
 * filled in place. A new contact counts from today: its ring is closed now and no invented talk
 * goes to its history.
 */
public class AddContactFragment extends BottomSheetDialogFragment
        implements CreateContactUseCase.Listener {
    private static final String LOG_TAG = "AddContactFragment";
    private static final String STATE_HANDLES = "handles";
    private static final String STATE_NOTES = "notes";
    private static final String STATE_NOTE_REMINDERS = "noteReminders";
    private static final String STATE_TERM_DAYS = "termDays";
    private static final String STATE_TERM_CUSTOM = "termCustom";
    private static final float BLUR_RADIUS_DP = 10f;
    private static final long BLUR_IN_MS = 300;
    private static final long BLUR_OUT_MS = 200;
    private static final long BUTTON_FADE_MS = 200;
    private static final float BUTTON_DIM = 0.35f;
    private static final float BUTTON_GLOW_DP = 12f;

    /** The ring flashes before the sheet goes down (mockup: 450 ms). */
    private static final long LEAVE_AFTER_MS = 450L;

    private EditText name;
    private NameRingView ring;
    private View duplicate;
    private TextView duplicateText;
    private View phoneBook;
    private View saveButton;
    private TermPanel term;
    private ChannelTiles channels;
    private FormNotes notes;
    @Nullable private List<Contact> saved;
    @Nullable private Contact sameName;
    private ValueAnimator blurAnimator;
    private boolean saving;
    private long savePressedAt;

    private final ActivityResultLauncher<Intent> pickFromBook =
            registerForActivityResult(
                    new ActivityResultContracts.StartActivityForResult(), this::onPicked);

    @Override
    public int getTheme() {
        return R.style.ThemeOverlay_KeepThem_NewContactSheet;
    }

    @Override
    public View onCreateView(
            LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_add_contact, container, false);
        name = view.findViewById(R.id.contact_name_text_field);
        ring = view.findViewById(R.id.add_contact_ring);
        duplicate = view.findViewById(R.id.add_contact_duplicate);
        duplicateText = view.findViewById(R.id.add_contact_duplicate_text);
        phoneBook = view.findViewById(R.id.add_contact_phone_book);
        saveButton = view.findViewById(R.id.add_contact_accept_button);
        int pink = ContextCompat.getColor(requireContext(), R.color.neon_pink);
        saveButton.setOutlineSpotShadowColor(pink);
        saveButton.setOutlineAmbientShadowColor(pink);

        term = new TermPanel(view, AppSettings.of(requireContext()).getDefaultThresholdDays());
        channels = new ChannelTiles(view);
        notes = new FormNotes(view, getChildFragmentManager());
        restore(savedInstanceState);

        name.addTextChangedListener(new SimpleWatcher(this::renderName));
        name.setOnEditorActionListener(
                (v, action, event) -> {
                    if (action != EditorInfo.IME_ACTION_DONE) return false;
                    save();
                    return true;
                });
        saveButton.setOnClickListener(v -> save());
        phoneBook.setOnClickListener(v -> openPhoneBook());
        view.findViewById(R.id.add_contact_duplicate_open).setOnClickListener(v -> openExisting());
        AppContainer.from(requireContext())
                .getContactRepository()
                .observeAll()
                .observe(
                        getViewLifecycleOwner(),
                        list -> {
                            saved = list;
                            renderDuplicate();
                        });
        renderName();
        return view;
    }

    @Override
    public void onStart() {
        super.onStart();
        if (getDialog() instanceof BottomSheetDialog) {
            BottomSheetDialog dialog = (BottomSheetDialog) getDialog();
            BottomSheetBehavior<FrameLayout> behavior = dialog.getBehavior();
            behavior.setSkipCollapsed(true);
            behavior.setState(BottomSheetBehavior.STATE_EXPANDED);
            if (dialog.getWindow() != null) {
                dialog.getWindow()
                        .setSoftInputMode(
                                WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE
                                        | WindowManager.LayoutParams.SOFT_INPUT_STATE_VISIBLE);
            }
        }
        if (name.length() == 0) name.requestFocus();
        animateBlur(true);
    }

    @Override
    public void onDismiss(DialogInterface dialog) {
        animateBlur(false);
        super.onDismiss(dialog);
    }

    @Override
    public void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        ArrayList<String> flat = new ArrayList<>();
        for (Map.Entry<ChannelType, String> entry : channels.handles().entrySet()) {
            flat.add(entry.getKey().name());
            flat.add(entry.getValue());
        }
        outState.putStringArrayList(STATE_HANDLES, flat);
        List<CreateContactUseCase.NoteDraft> drafts = notes.notes();
        ArrayList<String> titles = new ArrayList<>();
        long[] reminders = new long[drafts.size()];
        for (int i = 0; i < drafts.size(); i++) {
            titles.add(drafts.get(i).title());
            reminders[i] = drafts.get(i).reminderAt();
        }
        outState.putStringArrayList(STATE_NOTES, titles);
        outState.putLongArray(STATE_NOTE_REMINDERS, reminders);
        outState.putInt(STATE_TERM_DAYS, term.days());
        outState.putBoolean(STATE_TERM_CUSTOM, term.term().isCustom());
    }

    @Override
    public void onCreated() {
        // The sheet needs the new id to open the card: see onCreated(UUID).
    }

    /** The ring has flashed, the sheet goes down, Home shows "<Имя> в контактах · Открыть". */
    @Override
    public void onCreated(UUID contactId) {
        if (!isAdded()) return;
        View content = requireActivity().findViewById(android.R.id.content);
        NavController nav = NavHostFragment.findNavController(this);
        String message = getString(R.string.add_contact_created, firstWord(typedName()));
        if (requireActivity() instanceof MainActivity) {
            ((MainActivity) requireActivity()).askNotificationsOnce();
        }
        long wait = Math.max(0L, LEAVE_AFTER_MS - (SystemClock.uptimeMillis() - savePressedAt));
        content.postDelayed(
                () -> {
                    if (isAdded()) dismiss();
                    Feedback.showAction(
                            content,
                            message,
                            R.string.add_contact_open,
                            () -> openCard(nav, contactId));
                },
                wait);
    }

    @Override
    public void onFailed(String error) {
        saving = false;
        if (!isAdded()) return;
        View sheet = getView();
        if (sheet != null) Feedback.error(sheet, error);
    }

    /**
     * Counts from today with {@link CreateContactUseCase#LAST_TALK_UNKNOWN}: the ring is closed
     * from now, as with "Сегодня", but the history starts with "Добавили в контакты" instead of a
     * talk that did not happen.
     */
    private void save() {
        if (saving || typedName().isEmpty()) return;
        saving = true;
        savePressedAt = SystemClock.uptimeMillis();
        ring.pulse();
        AppContainer.from(requireContext())
                .createContactUseCase()
                .execute(
                        typedName(),
                        String.valueOf(term.days()),
                        CreateContactUseCase.LAST_TALK_UNKNOWN,
                        channels.handles(),
                        notes.notes(),
                        this);
    }

    private String typedName() {
        return name.getText().toString().trim();
    }

    private void renderName() {
        String typed = typedName();
        boolean filled = !typed.isEmpty();
        ring.setName(typed);
        phoneBook.setVisibility(filled ? View.GONE : View.VISIBLE);
        saveButton.setEnabled(filled);
        saveButton.animate().alpha(filled ? 1f : BUTTON_DIM).setDuration(BUTTON_FADE_MS).start();
        saveButton.setElevation(
                filled ? BUTTON_GLOW_DP * getResources().getDisplayMetrics().density : 0f);
        renderDuplicate();
    }

    private void renderDuplicate() {
        sameName = DuplicateName.find(saved, typedName());
        duplicate.setVisibility(sameName == null ? View.GONE : View.VISIBLE);
        if (sameName != null) {
            duplicateText.setText(getString(R.string.add_contact_duplicate, typedName()));
        }
    }

    /** "Открыть" next to a duplicate: closes the sheet and opens the saved contact's card. */
    private void openExisting() {
        if (sameName == null) return;
        NavController nav = NavHostFragment.findNavController(this);
        UUID id = sameName.getId();
        dismiss();
        openCard(nav, id);
    }

    /** The card opens from Home: the action belongs to the pager destination. */
    private static void openCard(NavController nav, UUID id) {
        if (nav.getCurrentDestination() == null
                || nav.getCurrentDestination().getId() != R.id.pager) {
            nav.popBackStack(R.id.pager, false);
        }
        if (nav.getCurrentDestination() != null
                && nav.getCurrentDestination().getId() == R.id.pager) {
            nav.navigate(R.id.action_pager_to_contactDetail, ContactDetailFragment.args(id));
        }
    }

    /** One person with a number from the phone book; the pick grants access to that row only. */
    private void openPhoneBook() {
        Intent intent =
                new Intent(Intent.ACTION_PICK, ContactsContract.CommonDataKinds.Phone.CONTENT_URI);
        try {
            pickFromBook.launch(intent);
        } catch (ActivityNotFoundException e) {
            Log.w(LOG_TAG, "No phone book app", e);
            Feedback.error(requireView(), getString(R.string.three_pick_failed));
        }
    }

    private void onPicked(ActivityResult result) {
        Uri uri = result.getData() == null ? null : result.getData().getData();
        if (result.getResultCode() != Activity.RESULT_OK || uri == null || !isAdded()) return;
        String[] projection = {
            ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME,
            ContactsContract.CommonDataKinds.Phone.NUMBER
        };
        try (Cursor cursor =
                requireContext().getContentResolver().query(uri, projection, null, null, null)) {
            if (cursor == null || !cursor.moveToFirst()) return;
            String picked = cursor.getString(0);
            String number = cursor.getString(1);
            if (picked != null) {
                name.setText(picked.trim());
                name.setSelection(name.length());
            }
            if (number != null && !number.isBlank()) channels.setPhone(number.trim());
        } catch (RuntimeException e) {
            Log.e(LOG_TAG, "Не удалось прочитать контакт из телефонной книги", e);
            Feedback.error(requireView(), getString(R.string.three_pick_failed));
        }
    }

    private void restore(@Nullable Bundle state) {
        if (state == null) return;
        ArrayList<String> flat = state.getStringArrayList(STATE_HANDLES);
        if (flat != null) {
            Map<ChannelType, String> handles = new EnumMap<>(ChannelType.class);
            for (int i = 0; i + 1 < flat.size(); i += 2) {
                handles.put(ChannelType.valueOf(flat.get(i)), flat.get(i + 1));
            }
            channels.restore(handles);
        }
        ArrayList<String> titles = state.getStringArrayList(STATE_NOTES);
        long[] reminders = state.getLongArray(STATE_NOTE_REMINDERS);
        if (titles != null) {
            List<CreateContactUseCase.NoteDraft> drafts = new ArrayList<>();
            for (int i = 0; i < titles.size(); i++) {
                long at = reminders != null && i < reminders.length ? reminders[i] : 0L;
                drafts.add(new CreateContactUseCase.NoteDraft(titles.get(i), at));
            }
            notes.restore(drafts);
        }
        if (state.containsKey(STATE_TERM_DAYS)) {
            int days = state.getInt(STATE_TERM_DAYS);
            term.restore(
                    state.getBoolean(STATE_TERM_CUSTOM)
                            ? ReminderTerm.custom(days)
                            : ReminderTerm.of(days));
        }
    }

    private static String firstWord(String text) {
        int space = text.indexOf(' ');
        return space < 0 ? text : text.substring(0, space);
    }

    /** Blurs the activity content under the sheet; the dim comes from the dialog window. */
    private void animateBlur(boolean in) {
        if (getActivity() == null) return;
        View content = getActivity().findViewById(android.R.id.content);
        if (content == null) return;
        if (blurAnimator != null) blurAnimator.cancel();
        float max = BLUR_RADIUS_DP * getResources().getDisplayMetrics().density;
        blurAnimator = in ? ValueAnimator.ofFloat(0f, max) : ValueAnimator.ofFloat(max, 0f);
        blurAnimator.setDuration(in ? BLUR_IN_MS : BLUR_OUT_MS);
        blurAnimator.setInterpolator(new PathInterpolator(0.05f, 0.7f, 0.1f, 1f));
        blurAnimator.addUpdateListener(
                animation -> {
                    float radius = (float) animation.getAnimatedValue();
                    content.setRenderEffect(
                            radius < 0.5f
                                    ? null
                                    : RenderEffect.createBlurEffect(
                                            radius, radius, Shader.TileMode.CLAMP));
                });
        blurAnimator.start();
    }

    /** TextWatcher that only cares that the text changed. */
    private static final class SimpleWatcher implements TextWatcher {
        private final Runnable onChange;

        SimpleWatcher(Runnable onChange) {
            this.onChange = onChange;
        }

        @Override
        public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

        @Override
        public void onTextChanged(CharSequence s, int start, int before, int count) {}

        @Override
        public void afterTextChanged(Editable s) {
            onChange.run();
        }
    }
}
