package com.example.keepthem.frontend.activity_add_contact;

import android.content.Context;
import android.content.res.ColorStateList;
import android.view.View;
import android.view.animation.PathInterpolator;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.core.content.ContextCompat;

import com.example.keepthem.R;
import com.example.keepthem.frontend.helpers.RuPlurals;

/**
 * "Напомнить, если не общались · <срок>" of the add sheet v6. The value button opens the drawer in
 * the plate: a segment Неделя · 2 Недели · Месяц · timer whose highlight slides to the pick; a
 * preset closes the drawer, the timer shows the big number and the {@link DaysRulerView}. The own
 * term starts at the default limit from Settings.
 */
final class TermPanel {
    private static final long THUMB_MS = 250L;
    private static final long CLOSE_AFTER_PICK_MS = 220L;
    private static final float CHEVRON_OPEN = 180f;
    private static final int CUSTOM_INDEX = 3;

    private final Context context;
    private final View value;
    private final TextView valueText;
    private final View chevron;
    private final View drawer;
    private final View segment;
    private final View thumb;
    private final TextView[] presets;
    private final ImageView customButton;
    private final View custom;
    private final TextView number;
    private final TextView unit;
    private final DaysRulerView ruler;

    private ReminderTerm term;
    private int customDays;

    TermPanel(View root, int defaultDays) {
        context = root.getContext();
        value = root.findViewById(R.id.term_value);
        valueText = root.findViewById(R.id.term_value_text);
        chevron = root.findViewById(R.id.term_value_chevron);
        drawer = root.findViewById(R.id.term_drawer);
        segment = root.findViewById(R.id.term_segment);
        thumb = root.findViewById(R.id.term_thumb);
        presets =
                new TextView[] {
                    root.findViewById(R.id.term_seg_week),
                    root.findViewById(R.id.term_seg_two_weeks),
                    root.findViewById(R.id.term_seg_month)
                };
        customButton = root.findViewById(R.id.term_seg_custom);
        custom = root.findViewById(R.id.term_custom);
        number = root.findViewById(R.id.term_custom_number);
        unit = root.findViewById(R.id.term_custom_unit);
        ruler = root.findViewById(R.id.term_ruler);

        term = ReminderTerm.of(defaultDays);
        customDays = defaultDays;

        value.setOnClickListener(v -> setOpen(!Reveal.isOpen(drawer)));
        ThresholdPreset[] all = ThresholdPreset.values();
        for (int i = 0; i < presets.length; i++) {
            ThresholdPreset preset = all[i];
            presets[i].setOnClickListener(v -> pickPreset(preset));
        }
        customButton.setOnClickListener(v -> pickCustom());
        ruler.setListener(this::onRuler);
        segment.addOnLayoutChangeListener((v, l, t, r, b, ol, ot, or, ob) -> placeThumb(false));
        render(false);
    }

    /** Days to save. */
    int days() {
        return term.days();
    }

    ReminderTerm term() {
        return term;
    }

    /** After a restore: the term as it was, the drawer closed. */
    void restore(ReminderTerm restored) {
        term = restored;
        if (restored.isCustom()) customDays = restored.days();
        render(false);
    }

    private void setOpen(boolean open) {
        Reveal.toggle(drawer, open, Reveal.PANEL_MS);
        chevron.animate().rotation(open ? CHEVRON_OPEN : 0f).setDuration(THUMB_MS).start();
    }

    private void pickPreset(ThresholdPreset preset) {
        term = ReminderTerm.preset(preset);
        render(true);
        drawer.postDelayed(() -> setOpen(false), CLOSE_AFTER_PICK_MS);
    }

    private void pickCustom() {
        term = ReminderTerm.custom(customDays);
        render(true);
    }

    private void onRuler(int days) {
        customDays = days;
        term = ReminderTerm.custom(days);
        renderValue();
        renderNumber();
    }

    private void render(boolean animate) {
        int selected = selectedIndex();
        int on = ContextCompat.getColor(context, R.color.primary_text);
        int off = ContextCompat.getColor(context, R.color.secondary_text);
        for (int i = 0; i < presets.length; i++) {
            presets[i].setTextColor(i == selected ? on : off);
            presets[i].setSelected(i == selected);
        }
        customButton.setImageTintList(ColorStateList.valueOf(selected == CUSTOM_INDEX ? on : off));
        customButton.setSelected(selected == CUSTOM_INDEX);
        placeThumb(animate);
        if (animate) {
            Reveal.toggle(custom, term.isCustom(), Reveal.FIELD_MS);
        } else {
            custom.setVisibility(term.isCustom() ? View.VISIBLE : View.GONE);
        }
        ruler.setDays(customDays);
        renderNumber();
        renderValue();
    }

    private void renderNumber() {
        number.setText(String.valueOf(customDays));
        unit.setText(RuPlurals.word(context, R.array.add_contact_days_without, customDays));
    }

    private void renderValue() {
        String text = valueText(term);
        valueText.setText(text);
        value.setContentDescription(
                context.getString(R.string.add_contact_remind_value_description, text));
    }

    private String valueText(ReminderTerm shown) {
        if (shown.isCustom()) return RuPlurals.format(context, R.array.days_count, shown.days());
        switch (shown.preset()) {
            case WEEK:
                return context.getString(R.string.add_contact_value_week);
            case TWO_WEEKS:
                return context.getString(R.string.add_contact_value_two_weeks);
            default:
                return context.getString(R.string.add_contact_value_month);
        }
    }

    private int selectedIndex() {
        return term.isCustom() ? CUSTOM_INDEX : term.preset().ordinal();
    }

    /** The highlight is a quarter of the segment wide and slides under the picked cell. */
    private void placeThumb(boolean animate) {
        int inner = segment.getWidth() - segment.getPaddingLeft() - segment.getPaddingRight();
        if (inner <= 0) return;
        int cell = inner / (CUSTOM_INDEX + 1);
        if (thumb.getLayoutParams().width != cell) {
            thumb.getLayoutParams().width = cell;
            thumb.post(thumb::requestLayout);
        }
        float x = cell * selectedIndex();
        if (animate) {
            thumb.animate()
                    .translationX(x)
                    .setDuration(THUMB_MS)
                    .setInterpolator(new PathInterpolator(0.2f, 0f, 0f, 1f))
                    .start();
        } else {
            thumb.setTranslationX(x);
        }
    }
}
