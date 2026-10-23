package com.example.keepthem.actions.contact;

import android.util.Log;

import com.example.keepthem.backend.KEEP_THEM_APP;
import com.example.keepthem.backend.contact.domain.Contact;
import com.example.keepthem.backend.contact.domain.ContactRules;
import com.example.keepthem.backend.repository.ContactRepository;

public class CreateContactAction {

    public interface Listener{
        void onCreated();
        void onFailed(String error);
    }

    private static final String LOG_TAG = CreateContactAction.class.toString();
    private static final String NAME_ERROR = "Incorrect name input!";
    private static final String THRESHOLD_DAYS_ERROR = "Incorrect threshold days input!";
    private final String nameInput;
    private final String thresholdDaysInput;
    public CreateContactAction(String nameInput, String thresholdDaysInput){
        this.nameInput = nameInput;
        this.thresholdDaysInput = thresholdDaysInput;
    }

    private String validate(String name, String thresholdDays) {

        if(name == null || name.isBlank()) {
            Log.w(LOG_TAG, "Name input is empty!");
            return NAME_ERROR;
        } else if(name.length() < ContactRules.NAME_MIN_LENGTH || name.length() > ContactRules.NAME_MAX_LENGTH) {
            Log.w(LOG_TAG, "Illegal name input: name < " + ContactRules.NAME_MIN_LENGTH + " || name > " + ContactRules.NAME_MAX_LENGTH);
            return NAME_ERROR;
        } if (thresholdDays.isBlank()){
            Log.w(LOG_TAG, "Threshold days input is empty!");
            return THRESHOLD_DAYS_ERROR;
        }
        int value;
        try {
            value = Integer.parseInt(thresholdDays);
        } catch (NumberFormatException e){
            return THRESHOLD_DAYS_ERROR;
        }
            if(value < ContactRules.THRESHOLD_DAYS_MIN || value > ContactRules.THRESHOLD_DAYS_MAX) {
                Log.w(LOG_TAG, "Illegal thresholdDays input: thresholdDays < " + ContactRules.THRESHOLD_DAYS_MIN + " || thresholdDays > " + ContactRules.THRESHOLD_DAYS_MAX);
                return THRESHOLD_DAYS_ERROR;
            }
            return null;
    }

    public void execute(Listener listener){
        String error = validate(nameInput, thresholdDaysInput);
        if(error != null){
            listener.onFailed(error);
            return;
        }
        Contact contact = Contact.create(
                nameInput, Integer.parseInt(thresholdDaysInput), System.currentTimeMillis());
        KEEP_THEM_APP.getContactRepository().insertContact(contact, new ContactRepository.CallbackWrite() {
            @Override
            public void onSuccess() {
                listener.onCreated();
            }

            @Override
            public void onError(Exception e) {
                Log.e(LOG_TAG, "Не удалось сохранить контакт: " + nameInput, e);
                listener.onFailed("Не удалось сохранить контакт");
            }
        });
    }
}
