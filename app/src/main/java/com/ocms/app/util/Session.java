package com.ocms.app.util;

import android.content.Context;
import android.content.SharedPreferences;

import com.ocms.app.data.Database;
import com.ocms.app.data.User;

/** Remembers who is logged in, also after the app is closed. */
public class Session {
    private final SharedPreferences prefs;
    private final Database db;

    public Session(Context context) {
        prefs = context.getApplicationContext().getSharedPreferences("session", Context.MODE_PRIVATE);
        db = Database.get(context);
    }

    /** The logged-in user, or null for a guest. */
    public User user() {
        return db.findUser(prefs.getString("email", null));
    }

    public void start(User user) {
        prefs.edit().putString("email", user.email).apply();
    }

    public void end() {
        prefs.edit().clear().apply();
    }
}
