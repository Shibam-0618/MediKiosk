package com.Aarogya.medikiosk;

import android.content.Intent;
import android.os.Bundle;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class DashboardActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_dashboard);

        // Patient information
        TextView patientName =
                findViewById(R.id.txtDashboardPatientName);

        TextView patientId =
                findViewById(R.id.txtDashboardPatientId);

        TextView ageGender =
                findViewById(R.id.txtDashboardAgeGender);

        TextView abha =
                findViewById(R.id.txtDashboardAbha);

        // Receive patient information
        String name =
                getIntent().getStringExtra("patient_name");

        String id =
                getIntent().getStringExtra("patient_id");

        String age =
                getIntent().getStringExtra("patient_age");

        String gender =
                getIntent().getStringExtra("patient_gender");

        String abhaValue =
                getIntent().getStringExtra("patient_abha");

        // Patient name
        if (name != null && !name.isEmpty()) {
            patientName.setText(name);
        } else {
            patientName.setText("Patient");
        }

        // Patient ID
        if (id != null && !id.isEmpty()) {
            patientId.setText("Patient ID: " + id);
        } else {
            patientId.setText("Patient ID: Not available");
        }

        // Age + Gender
        if (age != null && !age.isEmpty()
                && gender != null && !gender.isEmpty()) {

            ageGender.setText(
                    age + " Yrs  •  " + gender
            );

        } else if (age != null && !age.isEmpty()) {

            ageGender.setText(age + " Yrs");

        } else if (gender != null && !gender.isEmpty()) {

            ageGender.setText(gender);

        } else {

            ageGender.setText("Patient details");
        }

        // ABHA
        if (abhaValue != null && !abhaValue.isEmpty()) {

            abha.setText("ABHA: " + abhaValue);

        } else {

            abha.setText("ABHA: Not linked");
        }

        // Dashboard buttons
        LinearLayout historyButton =
                findViewById(R.id.btnDashboardHistory);

        LinearLayout documentsButton =
                findViewById(R.id.btnDashboardDocuments);

        TextView backButton =
                findViewById(R.id.btnDashboardBack);

        // Back
        backButton.setOnClickListener(v -> finish());

        // Medical History
        historyButton.setOnClickListener(v -> {

            Intent intent = new Intent(
                    DashboardActivity.this,
                    MedicalHistoryActivity.class
            );

            intent.putExtra("patient_name", name);
            intent.putExtra("patient_id", id);

            startActivity(intent);
        });

        // Medical Documents
        documentsButton.setOnClickListener(v -> {

            Intent intent = new Intent(
                    DashboardActivity.this,
                    DocumentScanActivity.class
            );

            intent.putExtra("patient_name", name);
            intent.putExtra("patient_id", id);

            startActivity(intent);
        });
    }
}