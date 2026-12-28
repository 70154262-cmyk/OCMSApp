package com.ocms.app.ui;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Spinner;

import com.ocms.app.R;
import com.ocms.app.data.Complaint;
import com.ocms.app.data.User;
import com.ocms.app.util.Validate;

import java.util.Arrays;

public class SubmitActivity extends BaseActivity {
    private User user;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        String category = getIntent().getStringExtra("category");
        user = session.user();
        if (user == null) {
            toast("Log in or sign up to continue.");
            goTo(new Intent(this, LoginActivity.class).putExtra("submit", true).putExtra("category", category));
            return;
        }
        if (user.isAdmin()) {
            toast("Admins manage complaints here. Log out to submit one.");
            goTo(AdminActivity.class);
            return;
        }
        setScreen(R.layout.activity_submit, TAB_SUBMIT);
        setUpSpinner(R.id.category, "Select category", Complaint.CATEGORIES);
        if (state == null) {
            fill(R.id.name, user.name);
            fill(R.id.email, user.email);
            fill(R.id.phone, user.phone);
            ((Spinner) findViewById(R.id.category)).setSelection(Arrays.asList(Complaint.CATEGORIES).indexOf(category) + 1);
        }
        findViewById(R.id.submit).setOnClickListener(v -> submit());
    }

    private void submit() {
        Complaint c = new Complaint();
        c.owner = user.email;
        c.name = read(R.id.name);
        c.email = read(R.id.email);
        c.phone = read(R.id.phone);
        c.category = chosen(R.id.category);
        c.title = read(R.id.title);
        c.description = read(R.id.description);
        if (showError(Validate.first(
                Validate.text(c.name, "Full name", 1),
                Validate.email(c.email),
                Validate.phone(c.phone),
                c.category.isEmpty() ? "Select a category." : null,
                Validate.text(c.title, "Title", 3),
                Validate.text(c.description, "Description", 10)))) return;
        findViewById(R.id.submit).setEnabled(false); // a second tap must not send it twice
        goTo(new Intent(this, SubmittedActivity.class).putExtra("code", db.addComplaint(c)));
    }
}
