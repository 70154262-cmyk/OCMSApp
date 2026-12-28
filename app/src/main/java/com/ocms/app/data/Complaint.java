package com.ocms.app.data;

public class Complaint {
    public static final String[] CATEGORIES = {"Electricity", "Water", "Internet", "Roads", "Sanitation"};
    public static final String PENDING = "Pending", IN_PROGRESS = "In Progress", RESOLVED = "Resolved";
    public static final String[] STATUSES = {PENDING, IN_PROGRESS, RESOLVED};

    public long id;
    public String owner, name, email, phone, category, title, description, status;
    public long createdAt;

    /** The number people see, such as OC-101. */
    public String code() {
        return "OC-" + (100 + id);
    }

    /** Reads "OC-101", "oc 101" or "101". Returns -1 when it is not a complaint ID. */
    public static long idFromCode(String code) {
        String digits = code.trim().toUpperCase(java.util.Locale.ROOT).replaceFirst("^OC[-\\s]*", "");
        if (!digits.matches("[0-9]{1,15}")) return -1;
        long id = Long.parseLong(digits) - 100;
        return id > 0 ? id : -1;
    }
}
