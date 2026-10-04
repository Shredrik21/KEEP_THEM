package com.example.keepthem.actions.contact;

import android.content.Context;
import android.util.Log;
import android.widget.Toast;

import com.example.keepthem.actions.Action;
import com.example.keepthem.backend.contact.domain.Contact;
import com.example.keepthem.backend.contact.domain.ContactRules;
import com.example.keepthem.backend.repository.ContactRepository;

public class CreateContactAction implements Action {
    private static final String createContactActionLogTAG = CreateContactAction.class.toString();
    private static final String nameInputError = "Incorrect name input!";
    private static final String thresholdDaysInputError = "Incorrect threshold days input!";
    private final String nameInput;
    private final String thresholdDaysInput;
    public CreateContactAction(String nameInput, String thresholdDaysInput){
        this.nameInput = nameInput;
        this.thresholdDaysInput = thresholdDaysInput;
    }

    private String validate(String name, String thresholdDays) {

        if(name == null || name.isBlank()) {
            Log.w(createContactActionLogTAG, "Name input is empty!");
            return nameInputError;
        } else if(name.length() < ContactRules.NAME_MIN_LENGTH || name.length() > ContactRules.NAME_MAX_LENGTH) {
            Log.w(createContactActionLogTAG, "Illegal name input: name < " + ContactRules.NAME_MIN_LENGTH + " || name > " + ContactRules.NAME_MAX_LENGTH);
            return nameInputError;
        } if (thresholdDays.isBlank()){
            Log.w(createContactActionLogTAG, "Threshold days input is empty!");
            return thresholdDaysInputError;
        }
        int value;
        try {
            value = Integer.parseInt(thresholdDays);
        } catch (NumberFormatException e){
            return thresholdDaysInputError;
        }
            if(value < ContactRules.THRESHOLD_DAYS_MIN || value > ContactRules.THRESHOLD_DAYS_MAX) {
                Log.w(createContactActionLogTAG, "Illegal thresholdDays input: thresholdDays < " + ContactRules.THRESHOLD_DAYS_MIN + " || thresholdDays > " + ContactRules.THRESHOLD_DAYS_MAX);
                return thresholdDaysInputError;
            }
            return null;
    }

    @Override
    public void execute(Context context) {
        String error = validate(nameInput, thresholdDaysInput);
        if (error != null) {
            Toast.makeText(context, error, Toast.LENGTH_SHORT).show();
            return;
        }

        Contact contact = Contact.create(
                nameInput,
                Integer.parseInt(thresholdDaysInput),
                System.currentTimeMillis()
        );

        ContactRepository repository = new ContactRepository(context);
        repository.insertContact(contact);

        Toast.makeText(context, "Contact created successfully!", Toast.LENGTH_SHORT).show();
    }
}

