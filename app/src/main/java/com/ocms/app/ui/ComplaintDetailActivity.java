package com.ocms.app.ui;

import android.os.Bundle;
import android.view.View;
import android.widget.RadioGroup;

import com.ocms.app.R;
import com.ocms.app.data.Complaint;
import com.ocms.app.data.User;

/** One complaint in full. Only its owner and the admin can open it, and only the admin can change it. */
public class ComplaintDetailActivity extends BaseActivity {
    private Complaint complaint;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        User user = session.user();
        complaint = db.findComplaint(getIntent().getLongExtra("id", -1));
        if (user == null || complaint == null || !(user.isAdmin() || user.email.equals(complaint.owner))) {
            finish();
            return;
        }
        setScreen(R.layout.activity_complaint_detail, TAB_ACCOUNT);
        show();
        if (user.isAdmin()) {
            findViewById(R.id.admin_box).setVisibility(View.VISIBLE);
            if (state == null) {
                ((RadioGroup) findViewById(R.id.status_group)).check(complaint.status.equals(Complaint.PENDING) ? R.id.radio_pending
                        : complaint.status.equals(Complaint.RESOLVED) ? R.id.radio_resolved : R.id.radio_progress);
            }
            findViewById(R.id.save).setOnClickListener(v -> save());
        }
    }

    private void show() {
        fill(R.id.complaint_id, complaint.code());
        showStatus(findViewById(R.id.status), complaint.status);
        fill(R.id.complaint_title, complaint.title);
        fill(R.id.meta, complaint.category + ", " + formatDate(complaint.createdAt) + "\n" + complaint.name + "\n" + complaint.phone + "\n" + complaint.email);
        fill(R.id.description, complaint.description);
        showHistory(findViewById(R.id.history), db.historyOf(complaint.id));
    }

    private void save() {
        int id = ((RadioGroup) findViewById(R.id.status_group)).getCheckedRadioButtonId();
        String status = id == R.id.radio_pending ? Complaint.PENDING : id == R.id.radio_resolved ? Complaint.RESOLVED : Complaint.IN_PROGRESS;
        String remarks = read(R.id.remarks);
        if (showError(status.equals(complaint.status) && remarks.isEmpty() ? "Choose a new status or write a remark." : null)) return;
        db.updateStatus(complaint.id, status, remarks);
        toast(complaint.code() + " is now " + status + ".");
        finish(); // the dashboard reloads itself
    }
}
