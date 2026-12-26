
package com.Aarogya.medikiosk;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class LanguageActivity extends AppCompatActivity {

    private String selectedLanguage = "English";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_language);

        TextView english = findViewById(R.id.languageEnglish);
        TextView hindi = findViewById(R.id.languageHindi);
        TextView bengali = findViewById(R.id.languageBengali);
        TextView tamil = findViewById(R.id.languageTamil);
        TextView continueButton = findViewById(R.id.btnContinueLanguage);
        TextView backButton = findViewById(R.id.btnBack);

        // English selected by default
        english.setSelected(true);

        english.setOnClickListener(v -> {
            selectedLanguage = "English";
            selectLanguage(english, hindi, bengali, tamil);
        });

        hindi.setOnClickListener(v -> {
            selectedLanguage = "Hindi";
            selectLanguage(hindi, english, bengali, tamil);
        });

        bengali.setOnClickListener(v -> {
            selectedLanguage = "Bengali";
            selectLanguage(bengali, english, hindi, tamil);
        });

        tamil.setOnClickListener(v -> {
            selectedLanguage = "Tamil";
            selectLanguage(tamil, english, hindi, bengali);
        });

        continueButton.setOnClickListener(v -> {
            // We will connect this to Patient Identification in the next step.
            Intent intent = new Intent(
                    LanguageActivity.this,
                    PatientIdentificationActivity.class
            );

            intent.putExtra("language", selectedLanguage);

            startActivity(intent);
        });

        backButton.setOnClickListener(v -> finish());
    }

    private void selectLanguage(
            TextView selected,
            TextView other1,
            TextView other2,
            TextView other3) {

        selected.setSelected(true);
        other1.setSelected(false);
        other2.setSelected(false);
        other3.setSelected(false);
    }
}