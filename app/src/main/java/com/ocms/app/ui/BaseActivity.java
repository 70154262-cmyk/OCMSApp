package com.ocms.app.ui;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Rect;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.PopupMenu;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import com.ocms.app.R;
import com.ocms.app.data.Complaint;
import com.ocms.app.data.Database;
import com.ocms.app.data.HistoryItem;
import com.ocms.app.data.User;
import com.ocms.app.util.Session;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/** Shared parts of every screen: the blue header, the menu and the bottom bar. */
public abstract class BaseActivity extends Activity {
    protected static final int TAB_NONE = 0, TAB_HOME = 1, TAB_SUBMIT = 2, TAB_TRACK = 3, TAB_ACCOUNT = 4;

    protected Database db;
    protected Session session;
    private int tab;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        db = Database.get(this);
        session = new Session(this);
    }

    /** Call this in place of setContentView. */
    protected void setScreen(int layout, int tab) {
        this.tab = tab;
        setContentView(R.layout.activity_base);
        LayoutInflater.from(this).inflate(layout, (ViewGroup) findViewById(R.id.content), true);

        findViewById(R.id.nav_home).setOnClickListener(v -> goTo(MainActivity.class));
        findViewById(R.id.nav_submit).setOnClickListener(v -> goTo(SubmitActivity.class));
        findViewById(R.id.nav_track).setOnClickListener(v -> goTo(TrackActivity.class));
        findViewById(R.id.nav_account).setOnClickListener(v -> goTo(accountScreen()));
        findViewById(R.id.menu).setOnClickListener(this::showMenu);

        // Hide the bottom bar while the keyboard is open, so the form has more room.
        View root = findViewById(R.id.root), nav = findViewById(R.id.nav);
        root.getViewTreeObserver().addOnGlobalLayoutListener(() -> {
            Rect visible = new Rect();
            root.getWindowVisibleDisplayFrame(visible);
            int full = root.getRootView().getHeight();
            int want = full - visible.bottom > full / 5 ? View.GONE : View.VISIBLE;
            if (nav.getVisibility() != want) nav.setVisibility(want);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        paintTabs();
    }

    private void paintTabs() {
        if (findViewById(R.id.nav) == null) return;
        User user = session.user();
        ((TextView) findViewById(R.id.nav_account_text)).setText(user == null ? "Login" : user.isAdmin() ? "Admin" : "Mine");
        paintTab(R.id.nav_home, R.id.nav_home_icon, R.id.nav_home_text, tab == TAB_HOME);
        paintTab(R.id.nav_submit, R.id.nav_submit_icon, R.id.nav_submit_text, tab == TAB_SUBMIT);
        paintTab(R.id.nav_track, R.id.nav_track_icon, R.id.nav_track_text, tab == TAB_TRACK);
        paintTab(R.id.nav_account, R.id.nav_account_icon, R.id.nav_account_text, tab == TAB_ACCOUNT);
    }

    private void paintTab(int box, int icon, int text, boolean on) {
        int color = getColor(on ? R.color.blue : R.color.soft);
        findViewById(box).setSelected(on);
        ((ImageView) findViewById(icon)).setColorFilter(color);
        ((TextView) findViewById(text)).setTextColor(color);
    }

    private Class<?> accountScreen() {
        User user = session.user();
        return user == null ? LoginActivity.class : user.isAdmin() ? AdminActivity.class : MyComplaintsActivity.class;
    }

    /** Opens a main screen. Home always stays underneath, so Back leads there. */
    protected void goTo(Class<?> screen) {
        goTo(new Intent(this, screen));
    }

    protected void goTo(Intent intent) {
        String target = intent.getComponent().getClassName();
        if (target.equals(getClass().getName())) return; // already here
        // If the screen is already open underneath, go back to it rather than opening it twice.
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        startActivity(intent);
        overridePendingTransition(0, 0);
        if (!(this instanceof MainActivity)) finish();
    }

    private void showMenu(View anchor) {
        User user = session.user();
        PopupMenu menu = new PopupMenu(this, anchor);
        menu.getMenu().add(0, 1, 0, "About");
        menu.getMenu().add(0, 2, 1, "Contact support");
        if (user == null) menu.getMenu().add(0, 3, 2, "Admin login");
        else menu.getMenu().add(0, 4, 2, "Log out");
        menu.setOnMenuItemClickListener(item -> {
            switch (item.getItemId()) {
                case 1: goTo(AboutActivity.class); break;
                case 2: goTo(ContactActivity.class); break;
                case 3: goTo(AdminLoginActivity.class); break;
                default:
                    session.end();
                    toast("Logged out.");
                    if (this instanceof MainActivity) paintTabs();
                    else goTo(MainActivity.class);
            }
            return true;
        });
        menu.show();
    }

    // ---- Small helpers used by the screens

    protected void toast(String text) {
        Toast.makeText(this, text, Toast.LENGTH_SHORT).show();
    }

    protected String read(int field) {
        return ((EditText) findViewById(field)).getText().toString().trim();
    }

    /** Passwords are read exactly as typed, spaces included. */
    protected String readPassword() {
        return ((EditText) findViewById(R.id.password)).getText().toString();
    }

    protected void fill(int field, String value) {
        ((TextView) findViewById(field)).setText(value);
    }

    /** Shows the message in red, or hides it when it is null. Returns true when there was an error. */
    protected boolean showError(String message) {
        TextView view = findViewById(R.id.error);
        view.setText(message);
        view.setVisibility(message == null ? View.GONE : View.VISIBLE);
        return message != null;
    }

    protected static String formatDate(long time) {
        return new SimpleDateFormat("d MMM yyyy, h:mm a", Locale.ENGLISH).format(new Date(time));
    }

    protected void setUpSpinner(int id, String first, String[] values) {
        String[] all = new String[values.length + 1];
        all[0] = first;
        System.arraycopy(values, 0, all, 1, values.length);
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, all);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        ((Spinner) findViewById(id)).setAdapter(adapter);
    }

    /** The chosen value, or "" while the first entry is selected. */
    protected String chosen(int id) {
        Spinner spinner = findViewById(id);
        return spinner.getSelectedItemPosition() <= 0 ? "" : spinner.getSelectedItem().toString();
    }

    protected void showStatus(TextView view, String status) {
        boolean pending = status.equals(Complaint.PENDING);
        view.setText(status);
        view.setTextColor(getColor(pending ? R.color.ink : R.color.white));
        view.setBackgroundResource(pending ? R.drawable.pill_pending
                : status.equals(Complaint.RESOLVED) ? R.drawable.pill_resolved : R.drawable.pill_progress);
        int side = dp(10), top = dp(3);
        view.setPadding(side, top, side, top);
    }

    protected void showHistory(LinearLayout box, List<HistoryItem> items) {
        box.removeAllViews();
        for (HistoryItem h : items) {
            View row = getLayoutInflater().inflate(R.layout.item_history, box, false);
            ((TextView) row.findViewById(R.id.item_title)).setText(h.status);
            ((TextView) row.findViewById(R.id.item_meta)).setText(formatDate(h.time));
            TextView remarks = row.findViewById(R.id.item_text);
            remarks.setText(h.remarks);
            remarks.setVisibility(h.remarks.isEmpty() ? View.GONE : View.VISIBLE);
            box.addView(row);
        }
    }

    /** Fills the list with complaint cards. Tapping a card opens its details. */
    protected void showComplaints(List<Complaint> complaints, boolean showName) {
        LinearLayout box = findViewById(R.id.list);
        box.removeAllViews();
        findViewById(R.id.empty).setVisibility(complaints.isEmpty() ? View.VISIBLE : View.GONE);
        for (Complaint c : complaints) {
            View card = getLayoutInflater().inflate(R.layout.item_complaint, box, false);
            ((TextView) card.findViewById(R.id.item_title)).setText(c.code() + ": " + c.title);
            showStatus(card.findViewById(R.id.item_status), c.status);
            ((TextView) card.findViewById(R.id.item_meta)).setText((showName ? c.name + ", " : "") + c.category + ", " + formatDate(c.createdAt));
            card.setOnClickListener(v -> startActivity(new Intent(this, ComplaintDetailActivity.class).putExtra("id", c.id)));
            box.addView(card);
        }
    }

    protected int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
