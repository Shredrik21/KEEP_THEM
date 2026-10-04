package com.example.keepthem.frontend.activity_add_contact;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageView;

import androidx.fragment.app.Fragment;

import com.example.keepthem.R;
import com.example.keepthem.actions.ActionBinder;
import com.example.keepthem.actions.contact.CreateContactAction;
import com.example.keepthem.actions.navigation.FragmentBackAction;

public class AddContactFragment extends Fragment {

    private EditText nameTextFieldInput;
    private EditText thresholdDaysTextFieldInput;
    private ImageView acceptButton;
    private ImageView returnButton;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_add_contact, container, false);

        nameTextFieldInput = view.findViewById(R.id.contact_name_text_field);
        thresholdDaysTextFieldInput = view.findViewById(R.id.threshold_days_text_field);
        acceptButton = view.findViewById(R.id.add_contact_accept_button);
        returnButton = view.findViewById(R.id.add_contact_return_button);

        acceptButton.setOnClickListener(v -> {
            String name = nameTextFieldInput.getText().toString().trim();
            String days = thresholdDaysTextFieldInput.getText().toString().trim();
            new CreateContactAction(name, days).execute(requireContext());
        });
        ActionBinder.bind(returnButton, new FragmentBackAction(
                R.id.fragment_add_contact_fragment_container_view,
                R.id.changeable_main_activity_container
        ));

        return view;
    }
}