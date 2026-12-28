package com.ocms.app.ui;

import android.os.Bundle;

import com.ocms.app.R;
import com.ocms.app.data.User;
import com.ocms.app.util.Validate;

public class ContactActivity extends BaseActivity {
    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        setScreen(R.layout.activity_contact, TAB_NONE);
        User user = session.user();
        if (state == null && user != null && !user.isAdmin()) {
            fill(R.id.name, user.name);
            fill(R.id.email, user.email);
        }
        findViewById(R.id.send).setOnClickListener(v -> send());
    }

    private void send() {
        String name = read(R.id.name), email = read(R.id.email), subject = read(R.id.subject), message = read(R.id.message);
        if (showError(Validate.first(Validate.text(name, "Name", 1), Validate.email(email), Validate.text(subject, "Subject", 1), Validate.text(message, "Message", 5)))) return;
        db.addMessage(name, email, subject, message);
        fill(R.id.subject, "");
        fill(R.id.message, "");
        toast("Message sent to the administrator.");
    }
}
