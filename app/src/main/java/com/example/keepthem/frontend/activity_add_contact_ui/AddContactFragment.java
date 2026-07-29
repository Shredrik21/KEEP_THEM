package com.example.keepthem.frontend.activity_add_contact_ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.fragment.app.Fragment;

import com.example.keepthem.R;
import com.example.keepthem.frontend.ButtonManager;

public class AddContactFragment extends Fragment {

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_add_contact, container, false);

       // new ButtonManager(view.findViewById(R.id.add_contact_accept_button), requireContext(), new AcceptFragment());
       // new ButtonManager(view.findViewById(R.id.add_contact_cancel_button), requireContext(), new CancelFragment());

        return view;
    }
}
