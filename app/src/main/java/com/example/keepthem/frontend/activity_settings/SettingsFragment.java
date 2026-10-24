package com.example.keepthem.frontend.activity_settings;

import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.SwitchCompat;
import androidx.fragment.app.Fragment;

import com.example.keepthem.R;
import com.example.keepthem.backend.AppSettings;
import com.example.keepthem.reminders.ReminderScheduler;
import com.example.keepthem.reminders.ReminderSettings;
import com.example.keepthem.usecase.contact.ContactInputValidator;

/** Settings page: default day limit, reminders on/off and how often to check. */
public class SettingsFragment extends Fragment {

    public SettingsFragment() {
        super(R.layout.fragment_settings);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        AppSettings app = AppSettings.of(requireContext());
        ReminderSettings reminders = ReminderSettings.of(requireContext());

        EditText limit = view.findViewById(R.id.settings_default_limit);
        limit.setText(String.valueOf(app.getDefaultThresholdDays()));
        view.findViewById(R.id.settings_default_limit_save).setOnClickListener(v -> {
            String input = limit.getText().toString().trim();
            if (ContactInputValidator.validate("ok", input) != null) {
                Toast.makeText(requireContext(), R.string.settings_limit_error, Toast.LENGTH_SHORT).show();
                return;
            }
            app.setDefaultThresholdDays(Integer.parseInt(input));
            Toast.makeText(requireContext(), R.string.settings_saved, Toast.LENGTH_SHORT).show();
        });

        SwitchCompat enabled = view.findViewById(R.id.settings_reminders_enabled);
        RadioGroup period = view.findViewById(R.id.settings_reminder_period);
        enabled.setChecked(reminders.isEnabled());
        period.check(idForHours(reminders.getPeriodHours()));
        period.setEnabled(reminders.isEnabled());
        enabled.setOnCheckedChangeListener((button, checked) -> {
            reminders.setEnabled(checked);
            if (checked) {
                ReminderScheduler.schedulePeriodic(requireContext(), reminders.getPeriodHours(), true);
            } else {
                ReminderScheduler.cancelPeriodic(requireContext());
            }
        });
        period.setOnCheckedChangeListener((group, checkedId) -> {
            long hours = hoursForId(checkedId);
            reminders.setPeriodHours(hours);
            if (reminders.isEnabled()) ReminderScheduler.schedulePeriodic(requireContext(), hours, true);
        });
    }

    private static int idForHours(long hours) {
        if (hours <= 6) return R.id.settings_period_6;
        if (hours >= 24) return R.id.settings_period_24;
        return R.id.settings_period_12;
    }

    private static long hoursForId(int id) {
        if (id == R.id.settings_period_6) return 6;
        if (id == R.id.settings_period_24) return 24;
        return 12;
    }
}
