package com.example.keepthem.frontend.activity_add_contact;

import android.animation.ValueAnimator;
import android.content.DialogInterface;
import android.content.res.ColorStateList;
import android.graphics.RenderEffect;
import android.graphics.Shader;
import android.os.Bundle;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.PathInterpolator;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.TextView;

import androidx.core.content.ContextCompat;

import com.example.keepthem.R;
import com.example.keepthem.backend.AppSettings;
import com.example.keepthem.backend.channel.domain.ChannelType;
import com.example.keepthem.di.AppContainer;
import com.example.keepthem.frontend.activity_main.MainActivity;
import com.example.keepthem.frontend.contact_detail.ContactDetailFragment;
import com.example.keepthem.frontend.helpers.Feedback;
import com.example.keepthem.frontend.helpers.RuPlurals;
import com.example.keepthem.frontend.helpers.StatusRingView;
import com.example.keepthem.usecase.contact.CreateContactUseCase;
import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Add-contact bottom sheet over the blurred home screen (phase 12, ADR-22), in the W look since
 * 29.10: a closed ring shows the initial of the name being typed; the main button is pinned.
 */
public class AddContactFragment extends BottomSheetDialogFragment
        implements CreateContactUseCase.Listener {
    private static final long DAY_MS = 24L * 60L * 60L * 1000L;

    private static final String STATE_HANDLES = "handles";
    private static final String STATE_NOTES = "notes";
    private static final float BLUR_RADIUS_DP = 10f;
    private static final long BLUR_IN_MS = 300;
    private static final long BLUR_OUT_MS = 200;

    private EditText nameTextFieldInput;
    private EditText customDaysInput;
    private ChipGroup thresholdChips;
    private TextView coldHint;
    private TextView channelsSummary;
    private TextView notesSummary;
    private final Map<ChannelType, Chip> channelChips = new EnumMap<>(ChannelType.class);
    private final Map<ChannelType, String> handles = new EnumMap<>(ChannelType.class);
    private final ArrayList<String> noteTitles = new ArrayList<>();
    private ValueAnimator blurAnimator;

    @Override
    public int getTheme() {
        return R.style.ThemeOverlay_KeepThem_NewContactSheet;
    }

    @Override
    public View onCreateView(
            LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_add_contact, container, false);

        nameTextFieldInput = view.findViewById(R.id.contact_name_text_field);
        customDaysInput = view.findViewById(R.id.threshold_days_text_field);
        thresholdChips = view.findViewById(R.id.threshold_chip_group);
        coldHint = view.findViewById(R.id.threshold_cold_hint);
        channelsSummary = view.findViewById(R.id.connect_with_text_view);
        notesSummary = view.findViewById(R.id.empty_notes_text_view);
        channelChips.put(ChannelType.CALL, view.findViewById(R.id.connect_with_calls_button));
        channelChips.put(
                ChannelType.TELEGRAM, view.findViewById(R.id.connect_with_telegram_button));
        channelChips.put(ChannelType.VK, view.findViewById(R.id.connect_with_vk_button));
        restore(savedInstanceState);
        if (savedInstanceState == null) {
            selectDays(AppSettings.of(requireContext()).getDefaultThresholdDays());
        }

        thresholdChips.setOnCheckedStateChangeListener((group, ids) -> renderThreshold());
        customDaysInput.addTextChangedListener(new SimpleWatcher(this::renderThreshold));
        for (Map.Entry<ChannelType, Chip> entry : channelChips.entrySet()) {
            entry.getValue().setOnClickListener(v -> askHandle(entry.getKey()));
        }
        StatusRingView ring = view.findViewById(R.id.add_contact_ring);
        ring.setInitial(null);
        nameTextFieldInput.addTextChangedListener(
                new SimpleWatcher(() -> ring.setInitial(nameTextFieldInput.getText().toString())));
        view.findViewById(R.id.add_contact_accept_button).setOnClickListener(v -> save());
        view.findViewById(R.id.add_note_button).setOnClickListener(v -> askNote());
        renderThreshold();
        renderSummaries();
        return view;
    }

    @Override
    public void onStart() {
        super.onStart();
        if (getDialog() instanceof BottomSheetDialog) {
            BottomSheetBehavior<FrameLayout> behavior =
                    ((BottomSheetDialog) getDialog()).getBehavior();
            behavior.setSkipCollapsed(true);
            behavior.setState(BottomSheetBehavior.STATE_EXPANDED);
        }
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
        for (Map.Entry<ChannelType, String> entry : handles.entrySet()) {
            flat.add(entry.getKey().name());
            flat.add(entry.getValue());
        }
        outState.putStringArrayList(STATE_HANDLES, flat);
        outState.putStringArrayList(STATE_NOTES, noteTitles);
    }

    @Override
    public void onCreated() {
        if (!isAdded()) return;
        Feedback.show(
                requireActivity().findViewById(android.R.id.content),
                getString(R.string.contact_created_message));
        if (requireActivity() instanceof MainActivity) {
            ((MainActivity) requireActivity()).askNotificationsOnce();
        }
        dismiss();
    }

    @Override
    public void onFailed(String error) {
        if (!isAdded()) return;
        View sheet = getView();
        if (sheet != null) Feedback.error(sheet, error);
    }

    private void save() {
        String name = nameTextFieldInput.getText().toString().trim();
        AppContainer.from(requireContext())
                .createContactUseCase()
                .execute(
                        name,
                        selectedDaysText(),
                        lastTalkAt(),
                        new EnumMap<>(handles),
                        List.copyOf(noteTitles),
                        this);
    }

    /** "Когда общались?": today, a week or a month ago, or "Не помню" (countdown from today). */
    private long lastTalkAt() {
        ChipGroup group = requireView().findViewById(R.id.last_talk_chip_group);
        long now = System.currentTimeMillis();
        int checked = group.getCheckedChipId();
        if (checked == R.id.last_talk_week) return now - 7 * DAY_MS;
        if (checked == R.id.last_talk_month) return now - 30 * DAY_MS;
        if (checked == R.id.last_talk_unknown) return CreateContactUseCase.LAST_TALK_UNKNOWN;
        return now;
    }

    private void restore(Bundle state) {
        if (state == null) return;
        ArrayList<String> flat = state.getStringArrayList(STATE_HANDLES);
        if (flat != null) {
            for (int i = 0; i + 1 < flat.size(); i += 2) {
                handles.put(ChannelType.valueOf(flat.get(i)), flat.get(i + 1));
            }
        }
        ArrayList<String> notes = state.getStringArrayList(STATE_NOTES);
        if (notes != null) noteTitles.addAll(notes);
    }

    private void selectDays(int days) {
        ThresholdPreset preset = ThresholdPreset.ofDays(days);
        if (preset == null) {
            customDaysInput.setText(String.valueOf(days));
            thresholdChips.check(R.id.chip_custom);
        } else {
            thresholdChips.check(chipIdOf(preset));
        }
    }

    /** Days as text for the use case; its validator reports a wrong custom value. */
    private String selectedDaysText() {
        int checked = thresholdChips.getCheckedChipId();
        for (ThresholdPreset preset : ThresholdPreset.values()) {
            if (chipIdOf(preset) == checked) return String.valueOf(preset.days);
        }
        return customDaysInput.getText().toString().trim();
    }

    private static int chipIdOf(ThresholdPreset preset) {
        switch (preset) {
            case THREE_DAYS:
                return R.id.chip_three_days;
            case WEEK:
                return R.id.chip_week;
            case TWO_WEEKS:
                return R.id.chip_two_weeks;
            default:
                return R.id.chip_month;
        }
    }

    private void renderThreshold() {
        boolean custom = thresholdChips.getCheckedChipId() == R.id.chip_custom;
        customDaysInput.setVisibility(custom ? View.VISIBLE : View.GONE);
        Integer days = ThresholdPreset.parseDays(selectedDaysText());
        if (days == null) {
            coldHint.setVisibility(View.INVISIBLE);
        } else {
            coldHint.setText(
                    RuPlurals.format(requireContext(), R.array.add_contact_cold_after, days));
            coldHint.setVisibility(View.VISIBLE);
        }
    }

    private void askHandle(ChannelType type) {
        renderChannelChips();
        EditText input = new EditText(requireContext());
        input.setHint(R.string.add_contact_channel_hint);
        input.setInputType(
                type == ChannelType.CALL ? InputType.TYPE_CLASS_PHONE : InputType.TYPE_CLASS_TEXT);
        String current = handles.get(type);
        if (current != null) input.setText(current);
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(ContactDetailFragment.channelLabel(type))
                .setView(input)
                .setNegativeButton(R.string.dialog_cancel, null)
                .setPositiveButton(
                        R.string.dialog_done,
                        (dialog, which) -> {
                            String handle = input.getText().toString().trim();
                            if (handle.isEmpty()) handles.remove(type);
                            else handles.put(type, handle);
                            renderSummaries();
                        })
                .show();
    }

    private void askNote() {
        EditText input = new EditText(requireContext());
        input.setHint(R.string.add_contact_note_hint);
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.notes_title)
                .setView(input)
                .setNegativeButton(R.string.dialog_cancel, null)
                .setPositiveButton(
                        R.string.dialog_done,
                        (dialog, which) -> {
                            String title = input.getText().toString().trim();
                            if (!title.isEmpty()) noteTitles.add(title);
                            renderSummaries();
                        })
                .show();
    }

    private void renderSummaries() {
        renderChannelChips();
        if (handles.isEmpty()) {
            channelsSummary.setVisibility(View.GONE);
        } else {
            List<String> parts = new ArrayList<>();
            for (Map.Entry<ChannelType, String> entry : handles.entrySet()) {
                parts.add(
                        getString(ContactDetailFragment.channelLabel(entry.getKey()))
                                + " "
                                + entry.getValue());
            }
            channelsSummary.setText(
                    getString(R.string.add_contact_channels_format, String.join(", ", parts)));
            channelsSummary.setVisibility(View.VISIBLE);
        }
        if (noteTitles.isEmpty()) {
            notesSummary.setVisibility(View.GONE);
        } else {
            notesSummary.setText("• " + String.join("\n• ", noteTitles));
            notesSummary.setVisibility(View.VISIBLE);
        }
    }

    /** A channel chip is "on" when it has a handle; its outline takes the channel colour. */
    private void renderChannelChips() {
        for (Map.Entry<ChannelType, Chip> entry : channelChips.entrySet()) {
            boolean on = handles.containsKey(entry.getKey());
            Chip chip = entry.getValue();
            chip.setChecked(on);
            int stroke = on ? channelColor(entry.getKey()) : R.color.inactive_gray;
            chip.setChipStrokeColor(
                    ColorStateList.valueOf(ContextCompat.getColor(requireContext(), stroke)));
        }
    }

    private static int channelColor(ChannelType type) {
        switch (type) {
            case TELEGRAM:
                return R.color.telegram_blue;
            case VK:
                return R.color.vk_blue;
            default:
                return R.color.hot_orange;
        }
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
