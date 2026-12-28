package com.ocms.app.ui;

import android.os.Bundle;

import com.ocms.app.R;

public class AboutActivity extends BaseActivity {
    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        setScreen(R.layout.activity_about, TAB_NONE);
        findViewById(R.id.submit).setOnClickListener(v -> goTo(SubmitActivity.class));
    }
}
