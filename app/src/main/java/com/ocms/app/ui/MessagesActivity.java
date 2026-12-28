package com.ocms.app.ui;

import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.ocms.app.R;
import com.ocms.app.data.Message;
import com.ocms.app.data.User;

import java.util.List;

/** Messages sent from the Contact screen. Admin only. */
public class MessagesActivity extends BaseActivity {
    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        User user = session.user();
        if (user == null || !user.isAdmin()) {
            finish();
            return;
        }
        setScreen(R.layout.activity_messages, TAB_ACCOUNT);
        List<Message> messages = db.messages();
        findViewById(R.id.empty).setVisibility(messages.isEmpty() ? View.VISIBLE : View.GONE);
        LinearLayout box = findViewById(R.id.list);
        for (Message m : messages) {
            View card = getLayoutInflater().inflate(R.layout.item_message, box, false);
            ((TextView) card.findViewById(R.id.item_title)).setText(m.subject);
            ((TextView) card.findViewById(R.id.item_meta)).setText(m.name + ", " + m.email + "\n" + formatDate(m.time));
            ((TextView) card.findViewById(R.id.item_text)).setText(m.text);
            box.addView(card);
        }
    }
}
