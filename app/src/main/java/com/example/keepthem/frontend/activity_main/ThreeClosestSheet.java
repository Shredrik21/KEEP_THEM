package com.example.keepthem.frontend.activity_main;

import android.content.Context;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.provider.ContactsContract;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.FragmentManager;

import com.example.keepthem.R;
import com.example.keepthem.backend.AppSettings;
import com.example.keepthem.di.AppContainer;
import com.example.keepthem.frontend.helpers.Feedback;
import com.example.keepthem.usecase.contact.CreateContactUseCase;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;

import java.util.ArrayList;
import java.util.List;

/**
 * First launch "Трое главных": "С кем ты не хочешь терять связь? Выбери троих". Names come from
 * the system contact picker, which grants access to the picked contact only, so the app needs no
 * contacts permission. The call log is not touched.
 */
public class ThreeClosestSheet extends BottomSheetDialogFragment {
    private static final String TAG = "three_closest";
    private static final String PREFS_FILE = "main";
    private static final String KEY_SHOWN = "three_closest_shown";
    private static final String STATE_NAMES = "names";

    private final ThreeClosest picked = new ThreeClosest();
    private final ActivityResultLauncher<Void> pickContact =
            registerForActivityResult(new ActivityResultContracts.PickContact(), this::onPicked);
    private View root;

    /** Shows the sheet once per install, when there are no contacts yet. */
    public static void showOnce(Context context, FragmentManager manager) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_FILE, Context.MODE_PRIVATE);
        if (prefs.getBoolean(KEY_SHOWN, false) || manager.findFragmentByTag(TAG) != null) return;
        prefs.edit().putBoolean(KEY_SHOWN, true).apply();
        new ThreeClosestSheet().show(manager, TAG);
    }

    /** Shows the sheet on demand ("Начни с самых близких"). */
    public static void show(FragmentManager manager) {
        if (manager.findFragmentByTag(TAG) == null) new ThreeClosestSheet().show(manager, TAG);
    }

    @Override
    public int getTheme() {
        return R.style.ThemeOverlay_KEEPTHEM_AddContactSheet;
    }

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState) {
        root = inflater.inflate(R.layout.sheet_three_closest, container, false);
        if (savedInstanceState != null) {
            ArrayList<String> names = savedInstanceState.getStringArrayList(STATE_NAMES);
            if (names != null) for (String name : names) picked.add(name);
        }
        root.findViewById(R.id.three_pick).setOnClickListener(v -> pickContact.launch(null));
        root.findViewById(R.id.three_done).setOnClickListener(v -> save());
        root.findViewById(R.id.three_skip).setOnClickListener(v -> dismiss());
        renderChips();
        return root;
    }

    @Override
    public void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putStringArrayList(STATE_NAMES, new ArrayList<>(picked.names()));
    }

    private void onPicked(@Nullable Uri contact) {
        if (contact == null || root == null) return;
        String name = displayName(contact);
        if (name == null) return;
        if (!picked.add(name)) {
            Feedback.show(root, getString(picked.isFull() ? R.string.three_full : R.string.three_already));
            return;
        }
        renderChips();
    }

    @Nullable
    private String displayName(Uri contact) {
        String[] projection = {ContactsContract.Contacts.DISPLAY_NAME};
        try (Cursor cursor =
                requireContext().getContentResolver().query(contact, projection, null, null, null)) {
            if (cursor != null && cursor.moveToFirst()) return cursor.getString(0);
        } catch (SecurityException | IllegalArgumentException e) {
            Feedback.error(root, getString(R.string.three_pick_failed));
        }
        return null;
    }

    private void renderChips() {
        ChipGroup chips = root.findViewById(R.id.three_chips);
        chips.removeAllViews();
        for (String name : picked.names()) {
            Chip chip = new Chip(requireContext());
            chip.setText(name);
            chip.setCloseIconVisible(true);
            chip.setOnCloseIconClickListener(
                    v -> {
                        picked.remove(name);
                        renderChips();
                    });
            chips.addView(chip);
        }
        root.findViewById(R.id.three_pick).setVisibility(picked.isFull() ? View.GONE : View.VISIBLE);
        root.findViewById(R.id.three_done).setEnabled(!picked.names().isEmpty());
        root.findViewById(R.id.three_done).setAlpha(picked.names().isEmpty() ? 0.4f : 1f);
    }

    private void save() {
        List<String> names = picked.names();
        if (names.isEmpty()) return;
        String days = String.valueOf(AppSettings.of(requireContext()).getDefaultThresholdDays());
        CreateContactUseCase useCase = AppContainer.from(requireContext()).createContactUseCase();
        View content = requireActivity().findViewById(android.R.id.content);
        int[] left = {names.size()};
        List<String> failed = new ArrayList<>();
        for (String name : names) {
            useCase.execute(
                    name,
                    days,
                    CreateContactUseCase.LAST_TALK_UNKNOWN,
                    java.util.Map.of(),
                    List.of(),
                    new CreateContactUseCase.Listener() {
                        @Override
                        public void onCreated() {
                            finish(content, --left[0], failed);
                        }

                        @Override
                        public void onFailed(String error) {
                            failed.add(name);
                            finish(content, --left[0], failed);
                        }
                    });
        }
        if (requireActivity() instanceof MainActivity) {
            ((MainActivity) requireActivity()).askNotificationsOnce();
        }
        dismiss();
    }

    private void finish(View content, int left, List<String> failed) {
        if (left > 0) return;
        Feedback.show(
                content,
                failed.isEmpty()
                        ? content.getContext().getString(R.string.three_saved)
                        : content.getContext().getString(R.string.three_failed, String.join(", ", failed)));
    }
}
