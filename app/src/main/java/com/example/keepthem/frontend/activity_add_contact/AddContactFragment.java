package com.example.keepthem.frontend.activity_add_contact;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.Toast;

import androidx.fragment.app.Fragment;

import com.example.keepthem.R;
import com.example.keepthem.actions.ActionBinder;
import com.example.keepthem.actions.navigation.FragmentBackAction;
import com.example.keepthem.di.AppContainer;
import com.example.keepthem.usecase.contact.CreateContactUseCase;

public class AddContactFragment extends Fragment implements CreateContactUseCase.Listener {

    private EditText nameTextFieldInput;
    private EditText thresholdDaysTextFieldInput;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_add_contact, container, false);

        nameTextFieldInput = view.findViewById(R.id.contact_name_text_field);
        thresholdDaysTextFieldInput = view.findViewById(R.id.threshold_days_text_field);


        view.findViewById(R.id.add_contact_accept_button).setOnClickListener(v -> {
            String name = nameTextFieldInput.getText().toString().trim();
            String days = thresholdDaysTextFieldInput.getText().toString().trim();
            AppContainer.from(requireContext()).createContactUseCase().execute(name, days, this);
        });

        ActionBinder.bind(view.findViewById(R.id.add_contact_return_button), new FragmentBackAction(
                R.id.fragment_add_contact_fragment_container_view,
                R.id.changeable_main_activity_container));
        return view;
    }

    @Override
    public void onCreated() {
        if(!isAdded()) return;;
        Toast.makeText(requireContext(), "Contact was successfully created!", Toast.LENGTH_SHORT).show();
        closeFragment();

    }

    @Override
    public void onFailed(String error) {
        if(!isAdded()) return;
        Toast.makeText(requireContext(), error, Toast.LENGTH_SHORT).show();
     }

    private void closeFragment() {
        new FragmentBackAction(
                R.id.fragment_add_contact_fragment_container_view,
                R.id.changeable_main_activity_container)
                .execute(requireActivity());
    }
}