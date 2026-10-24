package com.example.keepthem.frontend.activity_statistics;

import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.keepthem.R;
import com.example.keepthem.backend.contact.domain.ConnectionStatus;
import com.example.keepthem.di.AppContainer;
import com.example.keepthem.frontend.helpers.ConnectionStatusColorHelper;

/** Statistics page: distribution by status, contacts over a period, who is missing longest. */
public class StatisticsFragment extends Fragment {

    public StatisticsFragment() {
        super(R.layout.fragment_statistics);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        StatisticsViewModel viewModel = new ViewModelProvider(
                this, AppContainer.from(requireContext()).getViewModelFactory()).get(StatisticsViewModel.class);
        viewModel.getStatistics().observe(getViewLifecycleOwner(), stats -> render(view, stats));
    }

    private void render(View view, Statistics stats) {
        ((TextView) view.findViewById(R.id.statistics_total)).setText(
                getString(R.string.statistics_total, stats.total));
        LinearLayout byStatus = view.findViewById(R.id.statistics_by_status);
        byStatus.removeAllViews();
        for (ConnectionStatus status : ConnectionStatus.values()) {
            TextView row = row(getString(statusLabel(status)) + ": " + stats.byStatus.get(status));
            row.setTextColor(ContextCompat.getColor(requireContext(), ConnectionStatusColorHelper.of(status)));
            byStatus.addView(row);
        }
        ((TextView) view.findViewById(R.id.statistics_period)).setText(getString(
                R.string.statistics_period, stats.contactedLastWeek, stats.contactedLastMonth));
        LinearLayout missing = view.findViewById(R.id.statistics_missing);
        missing.removeAllViews();
        if (stats.missingLongest.isEmpty()) {
            missing.addView(row(getString(R.string.statistics_nobody_missing)));
        }
        for (Statistics.Overdue overdue : stats.missingLongest) {
            missing.addView(row(getString(R.string.statistics_missing_row, overdue.name, overdue.days)));
        }
    }

    private TextView row(String text) {
        TextView row = new TextView(requireContext(), null, 0, R.style.DetailRow);
        row.setText(text);
        return row;
    }

    private static int statusLabel(ConnectionStatus status) {
        switch (status) {
            case HOT: return R.string.status_hot;
            case WARM: return R.string.status_warm;
            case CHILLY: return R.string.status_chilly;
            default: return R.string.status_cold;
        }
    }
}
