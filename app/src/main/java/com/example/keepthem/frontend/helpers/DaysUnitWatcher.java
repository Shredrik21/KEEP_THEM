package com.example.keepthem.frontend.helpers;

import android.text.Editable;
import android.text.TextWatcher;
import android.widget.TextView;

import androidx.annotation.ArrayRes;

import com.example.keepthem.R;

/** Keeps "день / дня / дней" (or other three forms) after a days field in step with the number. */
public final class DaysUnitWatcher implements TextWatcher {
    private static final long FALLBACK_DAYS = 5;
    private final TextView unit;
    @ArrayRes private final int forms;

    public DaysUnitWatcher(TextView unit) {
        this(unit, R.array.days_word);
    }

    public DaysUnitWatcher(TextView unit, @ArrayRes int forms) {
        this.unit = unit;
        this.forms = forms;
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
        unit.setText(RuPlurals.word(unit.getContext(), forms, days));
    }
}
