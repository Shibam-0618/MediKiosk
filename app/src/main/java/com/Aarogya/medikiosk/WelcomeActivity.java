package com.Aarogya.medikiosk;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class WelcomeActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_welcome);

        TextView startButton = findViewById(R.id.btnStart);

        startButton.setOnClickListener(v -> {

            Intent intent = new Intent(
                    WelcomeActivity.this,
                    LanguageActivity.class
            );

            startActivity(intent);
        });
    }
}