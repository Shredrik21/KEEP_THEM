package com.example.keepthem.actions.contact;

import android.util.Log;

import com.example.keepthem.backend.KEEP_THEM_APP;
import com.example.keepthem.backend.contact.domain.Contact;
import com.example.keepthem.backend.repository.ContactRepository;

public class CreateContactAction {

    public interface Listener{
        void onCreated();
        void onFailed(String error);
    }

    private static final String LOG_TAG = CreateContactAction.class.toString();
    private final String nameInput;
    private final String thresholdDaysInput;
    public CreateContactAction(String nameInput, String thresholdDaysInput){
        this.nameInput = nameInput;
        this.thresholdDaysInput = thresholdDaysInput;
    }

    public void execute(Listener listener){
        String error = ContactInputValidator.validate(nameInput, thresholdDaysInput);
        if(error != null){
            Log.w(LOG_TAG, "Invalid contact input: " + error);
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
