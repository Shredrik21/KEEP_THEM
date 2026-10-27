package com.example.keepthem.frontend.activity_settings;

import android.content.Intent;
import android.os.Bundle;
import android.provider.Settings;
import android.text.format.DateFormat;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;
import androidx.navigation.fragment.NavHostFragment;

import com.example.keepthem.R;
import com.example.keepthem.backend.AppSettings;
import com.example.keepthem.frontend.activity_main.MainActivity;
import com.example.keepthem.frontend.helpers.DaysUnitWatcher;
import com.example.keepthem.frontend.helpers.Feedback;
import com.example.keepthem.reminders.ReminderScheduler;
import com.example.keepthem.reminders.ReminderSettings;
import com.example.keepthem.usecase.contact.ContactInputValidator;
import com.google.android.material.materialswitch.MaterialSwitch;
import com.google.android.material.timepicker.MaterialTimePicker;
import com.google.android.material.timepicker.TimeFormat;

import java.util.Locale;

/**
 * Settings screen (opened from the gear of the tab row): default day limit, reminders on/off and
 * the time of the one daily reminder. Edge-to-edge, with only "Назад" on top.
 */
public class SettingsFragment extends Fragment {
    private static final String TIME_PICKER_TAG = "reminder_time";
    private static final float DISABLED_ALPHA = 0.4f;

    public SettingsFragment() {
        super(R.layout.fragment_settings);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        keepBelowSystemBars(view);
        view.findViewById(R.id.settings_back_button)
                .setOnClickListener(v -> NavHostFragment.findNavController(this).navigateUp());
        AppSettings app = AppSettings.of(requireContext());
        ReminderSettings reminders = ReminderSettings.of(requireContext());

        EditText limit = view.findViewById(R.id.settings_default_limit);
        TextView unit = view.findViewById(R.id.settings_limit_unit_view);
        limit.addTextChangedListener(new DaysUnitWatcher(unit));
        limit.setText(String.valueOf(app.getDefaultThresholdDays()));
        view.findViewById(R.id.settings_default_limit_save)
                .setOnClickListener(
                        v -> {
                            String input = limit.getText().toString().trim();
                            if (ContactInputValidator.validate("ok", input) != null) {
                                Feedback.error(view, getString(R.string.settings_limit_error));
                                return;
                            }
                            app.setDefaultThresholdDays(Integer.parseInt(input));
                            Feedback.show(view, getString(R.string.settings_saved));
                        });

        MaterialSwitch enabled = view.findViewById(R.id.settings_reminders_enabled);
        TextView time = view.findViewById(R.id.settings_reminder_time);
        enabled.setChecked(reminders.isEnabled());
        int minutes = reminders.getReminderMinutes();
        ((TextView) view.findViewById(R.id.settings_reminder_hint))
                .setText(
                        getString(
                                R.string.settings_reminder_hint,
                                String.format(
                                        Locale.ROOT, "%02d:%02d", minutes / 60, minutes % 60)));
        renderTime(time, reminders);
        enabled.setOnCheckedChangeListener(
                (button, checked) -> {
                    reminders.setEnabled(checked);
                    renderTime(time, reminders);
                    if (checked) {
                        ReminderScheduler.rescheduleAll(requireContext());
                        if (requireActivity() instanceof MainActivity) {
                            ((MainActivity) requireActivity()).askNotificationsOnce();
                        }
                    } else {
                        ReminderScheduler.cancelPeriodic(requireContext());
                    }
                });
        time.setOnClickListener(v -> pickTime(time, reminders));
        view.findViewById(R.id.settings_blocked).setOnClickListener(v -> openSystemSettings());
    }

    @Override
    public void onResume() {
        super.onResume();
        View view = getView();
        if (view == null) return;
        boolean blocked = !NotificationManagerCompat.from(requireContext()).areNotificationsEnabled();
        view.findViewById(R.id.settings_blocked).setVisibility(blocked ? View.VISIBLE : View.GONE);
    }

    /** "Android блокирует уведомления · Включить": the app's notification settings. */
    private void openSystemSettings() {
        Intent intent =
                new Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                        .putExtra(Settings.EXTRA_APP_PACKAGE, requireContext().getPackageName());
        startActivity(intent);
    }

    private void pickTime(TextView time, ReminderSettings reminders) {
        int minutes = reminders.getReminderMinutes();
        MaterialTimePicker picker =
                new MaterialTimePicker.Builder()
                        .setTimeFormat(
                                DateFormat.is24HourFormat(requireContext())
                                        ? TimeFormat.CLOCK_24H
                                        : TimeFormat.CLOCK_12H)
                        .setHour(minutes / 60)
                        .setMinute(minutes % 60)
                        .setTitleText(R.string.settings_reminder_time_title)
                        .build();
        picker.addOnPositiveButtonClickListener(
                v -> {
                    reminders.setReminderMinutes(picker.getHour() * 60 + picker.getMinute());
                    renderTime(time, reminders);
                    if (reminders.isEnabled()) {
                        ReminderScheduler.scheduleDaily(
                                requireContext(), reminders.getReminderMinutes(), true);
                    }
                });
        picker.show(getChildFragmentManager(), TIME_PICKER_TAG);
    }

    private void renderTime(TextView time, ReminderSettings reminders) {
        int minutes = reminders.getReminderMinutes();
        String clock = String.format(Locale.ROOT, "%02d:%02d", minutes / 60, minutes % 60);
        time.setText(getString(R.string.settings_reminder_time, clock));
        View root = getView();
        if (root != null) {
            ((TextView) root.findViewById(R.id.settings_reminder_hint))
                    .setText(getString(R.string.settings_reminder_hint, clock));
        }
        time.setEnabled(reminders.isEnabled());
        time.setAlpha(reminders.isEnabled() ? 1f : DISABLED_ALPHA);
    }

    /** Edge-to-edge: the screen starts below the status bar and ends above the navigation bar. */
    private static void keepBelowSystemBars(View root) {
        int top = root.getPaddingTop();
        int bottom = root.getPaddingBottom();
        ViewCompat.setOnApplyWindowInsetsListener(
                root,
                (v, insets) -> {
                    Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
                    v.setPadding(
                            v.getPaddingLeft(),
                            top + bars.top,
                            v.getPaddingRight(),
                            bottom + bars.bottom);
                    return insets;
                });
        ViewCompat.requestApplyInsets(root);
    }
}
