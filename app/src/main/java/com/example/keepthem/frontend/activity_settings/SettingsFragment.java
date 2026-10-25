package com.example.keepthem.frontend.activity_settings;

import android.os.Bundle;
import android.text.format.DateFormat;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.keepthem.R;
import com.example.keepthem.backend.AppSettings;
import com.example.keepthem.frontend.helpers.Feedback;
import com.example.keepthem.reminders.ReminderScheduler;
import com.example.keepthem.reminders.ReminderSettings;
import com.example.keepthem.usecase.contact.ContactInputValidator;
import com.google.android.material.materialswitch.MaterialSwitch;
import com.google.android.material.timepicker.MaterialTimePicker;
import com.google.android.material.timepicker.TimeFormat;

import java.util.Locale;

/** Settings page: default day limit, reminders on/off and the time of the one daily reminder. */
public class SettingsFragment extends Fragment {
    private static final String TIME_PICKER_TAG = "reminder_time";
    private static final float DISABLED_ALPHA = 0.4f;

    public SettingsFragment() {
        super(R.layout.fragment_settings);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        AppSettings app = AppSettings.of(requireContext());
        ReminderSettings reminders = ReminderSettings.of(requireContext());

        EditText limit = view.findViewById(R.id.settings_default_limit);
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
        renderTime(time, reminders);
        enabled.setOnCheckedChangeListener(
                (button, checked) -> {
                    reminders.setEnabled(checked);
                    renderTime(time, reminders);
                    if (checked) {
                        ReminderScheduler.scheduleDaily(
                                requireContext(), reminders.getReminderMinutes(), true);
                    } else {
                        ReminderScheduler.cancelPeriodic(requireContext());
                    }
                });
        time.setOnClickListener(v -> pickTime(time, reminders));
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
        time.setText(
                getString(
                        R.string.settings_reminder_time,
                        String.format(Locale.ROOT, "%02d:%02d", minutes / 60, minutes % 60)));
        time.setEnabled(reminders.isEnabled());
        time.setAlpha(reminders.isEnabled() ? 1f : DISABLED_ALPHA);
    }
}
