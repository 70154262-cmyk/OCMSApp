package com.ocms.app.data;

public class User {
    public final String name, email, phone, role;

    public User(String name, String email, String phone, String role) {
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.role = role;
    }

    public boolean isAdmin() {
        return "admin".equals(role);
    }
}
