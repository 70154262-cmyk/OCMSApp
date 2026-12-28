package com.ocms.app.ui;

import android.content.Intent;
import android.os.Bundle;

import com.ocms.app.R;

/** Home screen. */
public class MainActivity extends BaseActivity {
    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        setScreen(R.layout.activity_main, TAB_HOME);
        findViewById(R.id.submit).setOnClickListener(v -> goTo(SubmitActivity.class));
        findViewById(R.id.track).setOnClickListener(v -> goTo(TrackActivity.class));
        StreetView street = findViewById(R.id.street);
        street.setOnPick(category -> goTo(new Intent(this, SubmitActivity.class).putExtra("category", category)));
    }
}
