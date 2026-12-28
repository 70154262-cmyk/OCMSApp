package com.ocms.app.ui;

import android.os.Bundle;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;

import com.ocms.app.R;
import com.ocms.app.data.Complaint;

/** Anyone can track by ID, so names, contact details and descriptions are not shown here. */
public class TrackActivity extends BaseActivity {
    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        setScreen(R.layout.activity_track, TAB_TRACK);
        findViewById(R.id.track).setOnClickListener(v -> track());
        ((EditText) findViewById(R.id.complaint_id)).setOnEditorActionListener((v, action, event) -> {
            track();
            return true;
        });
        String code = getIntent().getStringExtra("code");
        if (code != null && state == null) {
            fill(R.id.complaint_id, code);
            track();
        }
    }

    private void track() {
        View field = findViewById(R.id.complaint_id);
        getSystemService(InputMethodManager.class).hideSoftInputFromWindow(field.getWindowToken(), 0);
        Complaint c = db.findComplaint(Complaint.idFromCode(read(R.id.complaint_id)));
        findViewById(R.id.result).setVisibility(c == null ? View.GONE : View.VISIBLE);
        if (showError(c == null ? "No complaint found with this ID." : null)) return;
        fill(R.id.result_id, c.code());
        showStatus(findViewById(R.id.result_status), c.status);
        fill(R.id.result_meta, c.category + ", submitted " + formatDate(c.createdAt));
        showHistory(findViewById(R.id.result_history), db.historyOf(c.id));
    }
}
