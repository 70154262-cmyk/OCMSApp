package com.ocms.app.util;

/** Each check returns an error message, or null when the value is fine. */
public final class Validate {
    private Validate() {}

    public static String text(String value, String label, int min) {
        if (value.isEmpty()) return label + " is required.";
        return value.length() < min ? label + " must be at least " + min + " characters." : null;
    }

    public static String email(String value) {
        return value.matches("[^\\s@]+@[^\\s@]+\\.[^\\s@]+") ? null : "Enter a valid email address.";
    }

    public static String phone(String value) {
        boolean ok = value.matches("\\+?[0-9\\s-]+") && value.replaceAll("[^0-9]", "").matches("[0-9]{10,15}");
        return ok ? null : "Enter a valid phone number (10 to 15 digits).";
    }

    /** Returns the first error in the list, or null when there is none. */
    public static String first(String... errors) {
        for (String e : errors) if (e != null) return e;
        return null;
    }
}
