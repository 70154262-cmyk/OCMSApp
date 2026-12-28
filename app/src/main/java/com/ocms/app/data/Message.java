package com.ocms.app.data;

public class Message {
    public final String name, email, subject, text;
    public final long time;

    public Message(String name, String email, String subject, String text, long time) {
        this.name = name;
        this.email = email;
        this.subject = subject;
        this.text = text;
        this.time = time;
    }
}
