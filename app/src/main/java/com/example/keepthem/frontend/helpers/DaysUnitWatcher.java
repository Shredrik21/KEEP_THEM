package com.example.keepthem.frontend.helpers;

import android.text.Editable;
import android.text.TextWatcher;
import android.widget.TextView;

import com.example.keepthem.R;

/** Keeps "день / дня / дней" after a days field in step with the typed number. */
public final class DaysUnitWatcher implements TextWatcher {
    private static final long FALLBACK_DAYS = 5;
    private final TextView unit;

    public DaysUnitWatcher(TextView unit) {
        this.unit = unit;
    }

    @Override
    public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

    @Override
    public void onTextChanged(CharSequence s, int start, int before, int count) {}

    @Override
    public void afterTextChanged(Editable text) {
        long days;
        try {
            days = Long.parseLong(text.toString().trim());
        } catch (NumberFormatException e) {
            days = FALLBACK_DAYS;
        }
        unit.setText(RuPlurals.word(unit.getContext(), R.array.days_word, days));
    }
}
