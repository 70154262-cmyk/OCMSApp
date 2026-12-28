package com.ocms.app.ui;

import android.os.Bundle;

import com.ocms.app.R;
import com.ocms.app.data.Database;
import com.ocms.app.data.User;

public class AdminLoginActivity extends BaseActivity {
    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        setScreen(R.layout.activity_admin_login, TAB_NONE);
        findViewById(R.id.demo).setOnClickListener(v -> {
            fill(R.id.email, Database.DEMO_ADMIN);
            fill(R.id.password, Database.DEMO_ADMIN_PASSWORD);
        });
        findViewById(R.id.login).setOnClickListener(v -> {
            User admin = db.login(read(R.id.email), readPassword(), true);
            if (showError(admin == null ? "Wrong username or password." : null)) return;
            session.start(admin);
            goTo(AdminActivity.class);
        });
    }
}
