package com.ocms.app.ui;

import android.os.Bundle;
import android.content.Intent;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.AdapterView;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;

import com.ocms.app.R;
import com.ocms.app.data.Complaint;
import com.ocms.app.data.Database;
import com.ocms.app.data.User;

import java.util.List;

/** Dashboard: statistics, search, filters and the list of complaints. */
public class AdminActivity extends BaseActivity {
    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        setScreen(R.layout.activity_admin, TAB_ACCOUNT);
        setUpSpinner(R.id.filter_status, "All statuses", Complaint.STATUSES);
        setUpSpinner(R.id.filter_category, "All categories", Complaint.CATEGORIES);
        findViewById(R.id.messages).setOnClickListener(v -> startActivity(new Intent(this, MessagesActivity.class)));

        AdapterView.OnItemSelectedListener onFilter = new AdapterView.OnItemSelectedListener() {
            @Override public void onItemSelected(AdapterView<?> parent, View view, int position, long id) { loadList(); }
            @Override public void onNothingSelected(AdapterView<?> parent) { }
        };
        ((Spinner) findViewById(R.id.filter_status)).setOnItemSelectedListener(onFilter);
        ((Spinner) findViewById(R.id.filter_category)).setOnItemSelectedListener(onFilter);
        ((EditText) findViewById(R.id.search)).addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) { }
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) { }
            @Override public void afterTextChanged(Editable s) { loadList(); }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (!isAdmin()) {
            goTo(AdminLoginActivity.class);
            return;
        }
        loadStatistics();
        loadList();
    }

    private boolean isAdmin() {
        User user = session.user();
        return user != null && user.isAdmin();
    }

    private void loadStatistics() {
        int pending = db.countByStatus(Complaint.PENDING), progress = db.countByStatus(Complaint.IN_PROGRESS), resolved = db.countByStatus(Complaint.RESOLVED);
        fill(R.id.stat_total, String.valueOf(pending + progress + resolved));
        fill(R.id.stat_pending, String.valueOf(pending));
        fill(R.id.stat_progress, String.valueOf(progress));
        fill(R.id.stat_resolved, String.valueOf(resolved));

        int[] counts = new int[Complaint.CATEGORIES.length];
        int max = 1;
        for (int i = 0; i < counts.length; i++) {
            counts[i] = db.countByCategory(Complaint.CATEGORIES[i]);
            max = Math.max(max, counts[i]);
        }
        LinearLayout bars = findViewById(R.id.bars);
        bars.removeAllViews();
        for (int i = 0; i < counts.length; i++) {
            View row = getLayoutInflater().inflate(R.layout.item_bar, bars, false);
            ((TextView) row.findViewById(R.id.bar_name)).setText(Complaint.CATEGORIES[i]);
            ((TextView) row.findViewById(R.id.bar_count)).setText(String.valueOf(counts[i]));
            setWeight(row.findViewById(R.id.bar_fill), counts[i]);
            setWeight(row.findViewById(R.id.bar_rest), max - counts[i]);
            bars.addView(row);
        }
    }

    private void setWeight(View view, int weight) {
        ((LinearLayout.LayoutParams) view.getLayoutParams()).weight = weight;
    }

    private void loadList() {
        if (!isAdmin()) return;
        List<Complaint> found = db.searchComplaints(read(R.id.search), chosen(R.id.filter_status), chosen(R.id.filter_category));
        boolean more = found.size() > Database.LIST_LIMIT;
        findViewById(R.id.more).setVisibility(more ? View.VISIBLE : View.GONE);
        showComplaints(more ? found.subList(0, Database.LIST_LIMIT) : found, true);
    }
}
