package com.ocms.app.ui;

import android.content.Intent;
import android.os.Bundle;

import com.ocms.app.R;
import com.ocms.app.data.Database;
import com.ocms.app.data.User;

public class LoginActivity extends BaseActivity {
    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        setScreen(R.layout.activity_login, TAB_ACCOUNT);
        findViewById(R.id.login).setOnClickListener(v -> login());
        findViewById(R.id.demo).setOnClickListener(v -> {
            fill(R.id.email, Database.DEMO_USER);
            fill(R.id.password, Database.DEMO_USER_PASSWORD);
        });
        // The extras say which screen to open after signing in, so pass them on.
        findViewById(R.id.signup).setOnClickListener(v -> goTo(new Intent(this, SignupActivity.class).putExtras(getIntent())));
    }

    private void login() {
        User user = db.login(read(R.id.email), readPassword(), false);
        if (showError(user == null ? "Wrong email or password." : null)) return;
        session.start(user);
        goTo(nextScreen(this));
    }

    /** Back to the complaint form if the person came from there, otherwise to their complaints. */
    static Intent nextScreen(BaseActivity from) {
        if (!from.getIntent().getBooleanExtra("submit", false)) return new Intent(from, MyComplaintsActivity.class);
        return new Intent(from, SubmitActivity.class).putExtra("category", from.getIntent().getStringExtra("category"));
    }
}
