package com.ocms.app.ui;

import android.content.Intent;
import android.os.Bundle;

import com.ocms.app.R;
import com.ocms.app.util.Validate;

public class SignupActivity extends BaseActivity {
    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        setScreen(R.layout.activity_signup, TAB_ACCOUNT);
        findViewById(R.id.signup).setOnClickListener(v -> signUp());
        findViewById(R.id.login).setOnClickListener(v -> goTo(new Intent(this, LoginActivity.class).putExtras(getIntent())));
    }

    private void signUp() {
        String name = read(R.id.name), email = read(R.id.email), phone = read(R.id.phone), password = readPassword();
        if (showError(Validate.first(Validate.text(name, "Full name", 1), Validate.email(email), Validate.phone(phone), Validate.text(password, "Password", 8)))) return;
        if (showError(db.signUp(name, email, phone, password) ? null : "An account with this email already exists.")) return;
        session.start(db.login(email, password, false));
        toast("Account created.");
        goTo(LoginActivity.nextScreen(this));
    }
}
