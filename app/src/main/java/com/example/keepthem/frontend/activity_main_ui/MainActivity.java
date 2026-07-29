package com.example.keepthem.frontend.activity_main_ui;
import android.os.Bundle;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

import com.example.keepthem.R;
import com.example.keepthem.frontend.GradientText;
import com.example.keepthem.frontend.ButtonManager;
import com.example.keepthem.frontend.activity_add_contact_ui.AddContactFragment;
import com.example.keepthem.frontend.activity_contacts_ui.ContactsActivity;
import com.example.keepthem.frontend.activity_settings_ui.SettingsActivity;
import com.example.keepthem.frontend.activity_statistics_ui.StatisticsActivity;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        /*Circles*/ {
            StatusCircleManager hotManager = new StatusCircleManager(findViewById(R.id.hot_status), this);
            StatusCircleManager warmManager = new StatusCircleManager(findViewById(R.id.warm_status), this);
            StatusCircleManager coldManager = new StatusCircleManager(findViewById(R.id.cold_status), this);
            StatusCircleManager dormantManager = new StatusCircleManager(findViewById(R.id.dormant_status), this);

            hotManager.setStatus(R.color.hot_orange, 15);
            warmManager.setStatus(R.color.neon_pink, 8);
            coldManager.setStatus(R.color.cold_blue, 2);
            dormantManager.setStatus(R.color.inactive_gray, 10);
        }

        /*Greetings*/{
            TextView welcomeCard = findViewById(R.id.welcome_card);
            WelcomeMessageManager welcomeManager = new WelcomeMessageManager(welcomeCard, this);

            welcomeManager.setDefaultWelcome();
        }

        /*Gradients*/{

            GradientText.doGradientTextForLogo(findViewById(R.id.logo));
            GradientText.doGradientTextForButton(findViewById(R.id.contacts_button));
            GradientText.doGradientTextForButton(findViewById(R.id.add_contact_button));
            GradientText.doGradientTextForButton(findViewById(R.id.statistics_button));
            GradientText.doGradientTextForButton(findViewById(R.id.settings_button));

        }

        /*Main_TextView_Buttons*/{
            new ButtonManager(findViewById(R.id.contacts_button), this, ContactsActivity.class);
            new ButtonManager(findViewById(R.id.add_contact_button), this, new AddContactFragment(), R.id.fragment_add_contact_fragment_container_view, R.id.changeable_main_activity_container);
            new ButtonManager(findViewById(R.id.statistics_button), this, StatisticsActivity.class);
            new ButtonManager(findViewById(R.id.settings_button), this, SettingsActivity.class);
        }


    }
}