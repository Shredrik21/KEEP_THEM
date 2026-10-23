package com.example.keepthem.frontend.activity_main;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.keepthem.R;
import com.example.keepthem.backend.contact.domain.ConnectionStatus;
import com.example.keepthem.di.AppContainer;
import com.example.keepthem.frontend.helpers.GradientTextHelper;
import com.example.keepthem.actions.ActionBinder;
import com.example.keepthem.frontend.activity_add_contact.AddContactFragment;
import com.example.keepthem.frontend.activity_contacts.ContactsActivity;
import com.example.keepthem.frontend.activity_settings.SettingsActivity;
import com.example.keepthem.frontend.activity_statistics.StatisticsActivity;
import com.example.keepthem.actions.navigation.OpenActivityAction;
import com.example.keepthem.actions.navigation.OpenFragmentAction;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        /*Circles*/
        //TODO: Сделать навигацию по стрелке (OnBackPressed)
            renderStatusCounts(StatusCounts.empty());
            MainViewModel viewModel = new ViewModelProvider(
                    this, AppContainer.from(this).getViewModelFactory()).get(MainViewModel.class);
            viewModel.getStatusCounts().observe(this, this::renderStatusCounts);

        /*Greetings*/
            WelcomeMessageHelper.setDefaultWelcomeMessage(findViewById(R.id.welcome_card));

        /*Gradients*/
            GradientTextHelper.doGradientTextForLogo(findViewById(R.id.logo));
            GradientTextHelper.doGradientTextForButton(findViewById(R.id.contacts_button));
            GradientTextHelper.doGradientTextForButton(findViewById(R.id.add_contact_button));
            GradientTextHelper.doGradientTextForButton(findViewById(R.id.statistics_button));
            GradientTextHelper.doGradientTextForButton(findViewById(R.id.settings_button));

        /*Main_TextView_Buttons*/
            ActionBinder.bind(findViewById(R.id.contacts_button), new OpenActivityAction(ContactsActivity.class));
            ActionBinder.bind(findViewById(R.id.add_contact_button), new OpenFragmentAction(AddContactFragment.class, R.id.fragment_add_contact_fragment_container_view, R.id.changeable_main_activity_container));
            ActionBinder.bind(findViewById(R.id.statistics_button), new OpenActivityAction(StatisticsActivity.class));
            ActionBinder.bind(findViewById(R.id.settings_button), new OpenActivityAction(SettingsActivity.class));


    }

    private void renderStatusCounts(StatusCounts counts) {
        renderStatusCircle(R.id.hot_status, ConnectionStatus.HOT, counts);
        renderStatusCircle(R.id.warm_status, ConnectionStatus.WARM, counts);
        renderStatusCircle(R.id.chilly_status, ConnectionStatus.CHILLY, counts);
        renderStatusCircle(R.id.cold_status, ConnectionStatus.COLD, counts);
    }

    private void renderStatusCircle(int viewId, ConnectionStatus status, StatusCounts counts) {
        StatusCircleHelper.doCircle(findViewById(viewId), status, counts.get(status));
    }
}