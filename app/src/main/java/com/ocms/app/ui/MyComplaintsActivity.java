package com.ocms.app.ui;

import android.os.Bundle;

import com.ocms.app.R;
import com.ocms.app.data.User;

public class MyComplaintsActivity extends BaseActivity {
    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        setScreen(R.layout.activity_my_complaints, TAB_ACCOUNT);
        findViewById(R.id.new_complaint).setOnClickListener(v -> goTo(SubmitActivity.class));
    }

    @Override
    protected void onResume() {
        super.onResume();
        User user = session.user();
        if (user == null) goTo(LoginActivity.class);
        else showComplaints(db.complaintsOf(user.email), false);
    }
}
