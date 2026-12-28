package com.ocms.app.data;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.ocms.app.util.Passwords;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** All app data, kept in one SQLite file on the phone. */
public class Database extends SQLiteOpenHelper {
    public static final String DEMO_USER = "citizen@example.com", DEMO_USER_PASSWORD = "citizen123";
    public static final String DEMO_ADMIN = "admin", DEMO_ADMIN_PASSWORD = "admin123";
    public static final int LIST_LIMIT = 100;

    private static final long DAY = 24L * 60 * 60 * 1000;
    private static final String COLUMNS = "SELECT id, owner, name, email, phone, category, title, description, status, created_at FROM complaints";
    private static Database instance;

    public static synchronized Database get(Context context) {
        if (instance == null) instance = new Database(context.getApplicationContext());
        return instance;
    }

    private Database(Context context) {
        super(context, "ocms.db", null, 1);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE users (email TEXT PRIMARY KEY, name TEXT NOT NULL, phone TEXT NOT NULL, salt TEXT NOT NULL, password TEXT NOT NULL, role TEXT NOT NULL)");
        db.execSQL("CREATE TABLE complaints (id INTEGER PRIMARY KEY AUTOINCREMENT, owner TEXT NOT NULL, name TEXT NOT NULL, email TEXT NOT NULL, phone TEXT NOT NULL, category TEXT NOT NULL, title TEXT NOT NULL, description TEXT NOT NULL, status TEXT NOT NULL, created_at INTEGER NOT NULL)");
        db.execSQL("CREATE TABLE history (id INTEGER PRIMARY KEY AUTOINCREMENT, complaint_id INTEGER NOT NULL, status TEXT NOT NULL, remarks TEXT NOT NULL, time INTEGER NOT NULL)");
        db.execSQL("CREATE TABLE messages (id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT NOT NULL, email TEXT NOT NULL, subject TEXT NOT NULL, text TEXT NOT NULL, time INTEGER NOT NULL)");
        addSampleData(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Version 1 is the first version, so there is nothing to upgrade yet.
    }

    // ---- Users

    /** Returns false when the email is already registered. */
    public boolean signUp(String name, String email, String phone, String password) {
        SQLiteDatabase db = getWritableDatabase();
        String key = email.toLowerCase(Locale.ROOT);
        try (Cursor c = db.rawQuery("SELECT 1 FROM users WHERE email = ?", new String[]{key})) {
            if (c.moveToNext()) return false;
        }
        addUser(db, name, key, phone, password, "user");
        return true;
    }

    /** Returns the user, or null when the email or password is wrong. */
    public User login(String email, String password, boolean admin) {
        String[] args = {email.trim().toLowerCase(Locale.ROOT), admin ? "admin" : "user"};
        try (Cursor c = getReadableDatabase().rawQuery("SELECT name, email, phone, role, salt, password FROM users WHERE email = ? AND role = ?", args)) {
            if (!c.moveToNext() || !Passwords.matches(password, c.getString(4), c.getString(5))) return null;
            return new User(c.getString(0), c.getString(1), c.getString(2), c.getString(3));
        }
    }

    public User findUser(String email) {
        if (email == null) return null;
        try (Cursor c = getReadableDatabase().rawQuery("SELECT name, email, phone, role FROM users WHERE email = ?", new String[]{email})) {
            return c.moveToNext() ? new User(c.getString(0), c.getString(1), c.getString(2), c.getString(3)) : null;
        }
    }

    private void addUser(SQLiteDatabase db, String name, String email, String phone, String password, String role) {
        String salt = Passwords.newSalt();
        db.execSQL("INSERT INTO users (email, name, phone, salt, password, role) VALUES (?, ?, ?, ?, ?, ?)",
                new Object[]{email, name, phone, salt, Passwords.hash(password, salt), role});
    }

    // ---- Complaints

    /** Saves a new complaint and returns its code, such as OC-106. */
    public String addComplaint(Complaint c) {
        SQLiteDatabase db = getWritableDatabase();
        c.createdAt = System.currentTimeMillis();
        c.status = Complaint.PENDING;
        db.beginTransaction();
        try {
            insertComplaint(db, c);
            insertHistory(db, c.id, Complaint.PENDING, "Complaint received.", c.createdAt);
            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
        return c.code();
    }

    public Complaint findComplaint(long id) {
        List<Complaint> found = readComplaints(COLUMNS + " WHERE id = ?", String.valueOf(id));
        return found.isEmpty() ? null : found.get(0);
    }

    public List<Complaint> complaintsOf(String email) {
        return readComplaints(COLUMNS + " WHERE owner = ? ORDER BY created_at DESC, id DESC", email);
    }

    /** Admin list. An empty search, status or category means "all". */
    public List<Complaint> searchComplaints(String text, String status, String category) {
        String like = "%" + text.trim().replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_") + "%";
        return readComplaints(COLUMNS
                        + " WHERE (?1 = '' OR status = ?1) AND (?2 = '' OR category = ?2)"
                        + " AND (('OC-' || (100 + id)) LIKE ?3 ESCAPE '\\' OR name LIKE ?3 ESCAPE '\\' OR title LIKE ?3 ESCAPE '\\' OR email LIKE ?3 ESCAPE '\\')"
                        + " ORDER BY created_at DESC, id DESC LIMIT " + (LIST_LIMIT + 1),
                status, category, like);
    }

    public void updateStatus(long id, String status, String remarks) {
        SQLiteDatabase db = getWritableDatabase();
        db.beginTransaction();
        try {
            db.execSQL("UPDATE complaints SET status = ? WHERE id = ?", new Object[]{status, id});
            insertHistory(db, id, status, remarks, System.currentTimeMillis());
            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
    }

    public List<HistoryItem> historyOf(long complaintId) {
        List<HistoryItem> list = new ArrayList<>();
        try (Cursor c = getReadableDatabase().rawQuery("SELECT status, remarks, time FROM history WHERE complaint_id = ? ORDER BY id", new String[]{String.valueOf(complaintId)})) {
            while (c.moveToNext()) list.add(new HistoryItem(c.getString(0), c.getString(1), c.getLong(2)));
        }
        return list;
    }

    public int countByStatus(String status) {
        return count("SELECT COUNT(*) FROM complaints WHERE status = ?", status);
    }

    public int countByCategory(String category) {
        return count("SELECT COUNT(*) FROM complaints WHERE category = ?", category);
    }

    private int count(String sql, String value) {
        try (Cursor c = getReadableDatabase().rawQuery(sql, new String[]{value})) {
            return c.moveToNext() ? c.getInt(0) : 0;
        }
    }

    private List<Complaint> readComplaints(String sql, String... args) {
        List<Complaint> list = new ArrayList<>();
        try (Cursor c = getReadableDatabase().rawQuery(sql, args)) {
            while (c.moveToNext()) {
                Complaint x = new Complaint();
                x.id = c.getLong(0);
                x.owner = c.getString(1);
                x.name = c.getString(2);
                x.email = c.getString(3);
                x.phone = c.getString(4);
                x.category = c.getString(5);
                x.title = c.getString(6);
                x.description = c.getString(7);
                x.status = c.getString(8);
                x.createdAt = c.getLong(9);
                list.add(x);
            }
        }
        return list;
    }

    private void insertComplaint(SQLiteDatabase db, Complaint c) {
        db.execSQL("INSERT INTO complaints (owner, name, email, phone, category, title, description, status, created_at) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)",
                new Object[]{c.owner, c.name, c.email, c.phone, c.category, c.title, c.description, c.status, c.createdAt});
        try (Cursor row = db.rawQuery("SELECT last_insert_rowid()", null)) {
            row.moveToNext();
            c.id = row.getLong(0);
        }
    }

    private void insertHistory(SQLiteDatabase db, long id, String status, String remarks, long time) {
        db.execSQL("INSERT INTO history (complaint_id, status, remarks, time) VALUES (?, ?, ?, ?)", new Object[]{id, status, remarks, time});
    }

    // ---- Messages

    public void addMessage(String name, String email, String subject, String text) {
        insertMessage(getWritableDatabase(), name, email, subject, text, System.currentTimeMillis());
    }

    public List<Message> messages() {
        List<Message> list = new ArrayList<>();
        try (Cursor c = getReadableDatabase().rawQuery("SELECT name, email, subject, text, time FROM messages ORDER BY id DESC LIMIT " + LIST_LIMIT, null)) {
            while (c.moveToNext()) list.add(new Message(c.getString(0), c.getString(1), c.getString(2), c.getString(3), c.getLong(4)));
        }
        return list;
    }

    private void insertMessage(SQLiteDatabase db, String name, String email, String subject, String text, long time) {
        db.execSQL("INSERT INTO messages (name, email, subject, text, time) VALUES (?, ?, ?, ?, ?)", new Object[]{name, email, subject, text, time});
    }

    // ---- Sample data, added once when the app is first opened

    private void addSampleData(SQLiteDatabase db) {
        addUser(db, "Administrator", DEMO_ADMIN, "", DEMO_ADMIN_PASSWORD, "admin");
        addUser(db, "Sample Citizen", DEMO_USER, "0300 5550101", DEMO_USER_PASSWORD, "user");
        addSample(db, "Electricity", "Street light not working", "The light outside the park gate has been off for a week, so the street is dark at night.", 9, 2);
        addSample(db, "Water", "Low water pressure", "Water comes for only one hour in the morning and the pressure is very low.", 6, 1);
        addSample(db, "Roads", "Deep pothole near the school", "There is a deep pothole at the school turning. Motorcycles have to swerve around it.", 4, 1);
        addSample(db, "Sanitation", "Garbage not collected", "The bin at the market corner has been overflowing since last week.", 2, 0);
        addSample(db, "Internet", "Internet drops every evening", "The connection drops every evening between 7 and 10 pm.", 1, 0);
        insertMessage(db, "Sample Visitor", "visitor@example.com", "Office timings", "What are the support office timings on Friday?", System.currentTimeMillis() - DAY);
    }

    private void addSample(SQLiteDatabase db, String category, String title, String description, int daysAgo, int steps) {
        String[] remarks = {"Complaint received.", "A team has been assigned.", "Your complaint has been resolved successfully."};
        Complaint c = new Complaint();
        c.owner = c.email = DEMO_USER;
        c.name = "Sample Citizen";
        c.phone = "0300 5550101";
        c.category = category;
        c.title = title;
        c.description = description;
        c.status = Complaint.STATUSES[steps];
        c.createdAt = System.currentTimeMillis() - daysAgo * DAY;
        insertComplaint(db, c);
        for (int i = 0; i <= steps; i++) insertHistory(db, c.id, Complaint.STATUSES[i], remarks[i], c.createdAt + i * DAY);
    }
}
