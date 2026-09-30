package com.example.keepthem.frontend.activity_main_ui;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.example.keepthem.R;
import com.example.keepthem.frontend.GradientTextHelper;
import com.example.keepthem.frontend.navigation.ButtonManager;
import com.example.keepthem.frontend.activity_add_contact_ui.AddContactFragment;
import com.example.keepthem.frontend.activity_contacts_ui.ContactsActivity;
import com.example.keepthem.frontend.activity_settings_ui.SettingsActivity;
import com.example.keepthem.frontend.activity_statistics_ui.StatisticsActivity;
import com.example.keepthem.frontend.navigation.OpenActivityAction;
import com.example.keepthem.frontend.navigation.OpenFragmentAction;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        /*Circles*/
        // TODO: Рефакторинг — перевести счётчики статусов на LiveData в MainViewModel
            StatusCircleHelper.doCircle(findViewById(R.id.hot_status), R.color.hot_orange, 15);
            StatusCircleHelper.doCircle(findViewById(R.id.warm_status), R.color.neon_pink, 16);
            StatusCircleHelper.doCircle(findViewById(R.id.cold_status), R.color.cold_blue, 13);
            StatusCircleHelper.doCircle(findViewById(R.id.dormant_status), R.color.inactive_gray, 1);

        /*Greetings*/
            WelcomeMessageHelper.setDefaultWelcomeMessage(findViewById(R.id.welcome_card));

        /*Gradients*/
            GradientTextHelper.doGradientTextForLogo(findViewById(R.id.logo));
            GradientTextHelper.doGradientTextForButton(findViewById(R.id.contacts_button));
            GradientTextHelper.doGradientTextForButton(findViewById(R.id.add_contact_button));
            GradientTextHelper.doGradientTextForButton(findViewById(R.id.statistics_button));
            GradientTextHelper.doGradientTextForButton(findViewById(R.id.settings_button));

        /*Main_TextView_Buttons*/
            ButtonManager.forAction(findViewById(R.id.contacts_button), new OpenActivityAction(ContactsActivity.class));
            ButtonManager.forAction(findViewById(R.id.add_contact_button), new OpenFragmentAction(AddContactFragment.class, R.id.fragment_add_contact_fragment_container_view, R.id.changeable_main_activity_container));
            ButtonManager.forAction(findViewById(R.id.statistics_button), new OpenActivityAction(StatisticsActivity.class));
            ButtonManager.forAction(findViewById(R.id.settings_button), new OpenActivityAction(SettingsActivity.class));


    }
}