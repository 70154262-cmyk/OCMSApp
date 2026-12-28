package com.ocms.app.ui;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Intent;
import android.os.Bundle;

import com.ocms.app.R;

public class SubmittedActivity extends BaseActivity {
    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        setScreen(R.layout.activity_submitted, TAB_NONE);
        String code = getIntent().getStringExtra("code");
        fill(R.id.complaint_id, code);
        findViewById(R.id.copy).setOnClickListener(v -> {
            getSystemService(ClipboardManager.class).setPrimaryClip(ClipData.newPlainText("Complaint ID", code));
            toast("ID copied.");
        });
        findViewById(R.id.track).setOnClickListener(v -> goTo(new Intent(this, TrackActivity.class).putExtra("code", code)));
        findViewById(R.id.another).setOnClickListener(v -> goTo(SubmitActivity.class));
    }
}
