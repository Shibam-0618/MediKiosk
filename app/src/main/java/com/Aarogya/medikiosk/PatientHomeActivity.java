
package com.Aarogya.medikiosk;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class PatientHomeActivity extends AppCompatActivity {

    private static final String TAG = "PatientHomeActivity";

    private TextView btnBackHome;
    private LinearLayout btnStartHistory;
    private LinearLayout btnScanDocuments;
    private LinearLayout btnViewSummary;

    private String patientId = "";
    private String patientName = "";
    private String patientAge = "";
    private String patientGender = "";
    private String patientPhone = "";
    private String patientAbha = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_patient_home);

        getPatientInformation();
        initializeViews();
        setupListeners();

        Log.d(TAG, "Patient Home initialized successfully");
    }

    private void getPatientInformation() {
        Intent intent = getIntent();

        patientId = getExtra(intent, "patient_id");
        patientName = getExtra(intent, "patient_name");
        patientAge = getExtra(intent, "patient_age");
        patientGender = getExtra(intent, "patient_gender");
        patientPhone = getExtra(intent, "patient_phone");
        patientAbha = getExtra(intent, "patient_abha");
    }

    private String getExtra(Intent intent, String key) {
        String value = intent.getStringExtra(key);
        return value == null ? "" : value;
    }

    private void initializeViews() {
        btnBackHome = findViewById(R.id.btnBackHome);
        btnStartHistory = findViewById(R.id.btnStartHistory);
        btnScanDocuments = findViewById(R.id.btnScanDocuments);
        btnViewSummary = findViewById(R.id.btnViewSummary);

        if (btnBackHome == null ||
                btnStartHistory == null ||
                btnScanDocuments == null ||
                btnViewSummary == null) {

            Toast.makeText(
                    this,
                    "Patient Home layout error: required view not found.",
                    Toast.LENGTH_LONG
            ).show();

            finish();
        }
    }

    private void setupListeners() {
        btnBackHome.setOnClickListener(v -> finish());

        btnStartHistory.setOnClickListener(v ->
                openActivity(MedicalHistoryActivity.class)
        );

        btnScanDocuments.setOnClickListener(v ->
                openActivity(DocumentScanActivity.class)
        );

        btnViewSummary.setOnClickListener(v -> openSummary());
    }

    private void openSummary() {
        Log.d(TAG, "View Summary clicked");

        try {
            Intent intent = new Intent(
                    PatientHomeActivity.this,
                    SummaryActivity.class
            );

            passPatientInformation(intent);

            Log.d(TAG, "Launching SummaryActivity");

            startActivity(intent);

            Log.d(TAG, "startActivity() executed");

        } catch (Exception e) {
            Log.e(TAG, "Failed to launch SummaryActivity", e);

            Toast.makeText(
                    this,
                    "Summary launch error: " + e.getMessage(),
                    Toast.LENGTH_LONG
            ).show();
        }
    }

    private void openActivity(Class<?> activityClass) {
        Intent intent = new Intent(
                PatientHomeActivity.this,
                activityClass
        );

        passPatientInformation(intent);
        startActivity(intent);
    }

    private void passPatientInformation(Intent intent) {
        intent.putExtra("patient_id", patientId);
        intent.putExtra("patient_name", patientName);
        intent.putExtra("patient_age", patientAge);
        intent.putExtra("patient_gender", patientGender);
        intent.putExtra("patient_phone", patientPhone);
        intent.putExtra("patient_abha", patientAbha);
    }
}
