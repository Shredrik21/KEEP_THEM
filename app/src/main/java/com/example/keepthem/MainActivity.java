package com.example.keepthem;
import android.os.Bundle;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.example.keepthem.ui.GradientText;
import com.example.keepthem.ui.StatusCircleManager;
import com.example.keepthem.ui.WelcomeMessageManager;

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
            warmManager.setStatus(R.color.warm_yellow, 8);
            coldManager.setStatus(R.color.cold_blue, 2);
            dormantManager.setStatus(R.color.inactive_gray, 10);
        }

        /*Greetings*/{
            TextView welcomeCard = findViewById(R.id.welcome_card);
            WelcomeMessageManager welcomeManager = new WelcomeMessageManager(welcomeCard, this);

            welcomeManager.setDefaultWelcome();
        }

        /*Gradients*/{
            TextView logo = findViewById(R.id.logo);
            GradientText.doGradientText(logo,
                    ContextCompat.getColor(logo.getContext(), R.color.hot_orange),
                    ContextCompat.getColor(logo.getContext(), R.color.neon_pink),
                    ContextCompat.getColor(logo.getContext(), R.color.brand_blue));
        }

    }
}