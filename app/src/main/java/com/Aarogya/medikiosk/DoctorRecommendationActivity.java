package com.Aarogya.medikiosk;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;

public class DoctorRecommendationActivity
        extends AppCompatActivity {

    private String patientName;
    private String patientId;
    private String patientAge;
    private String patientGender;
    private String patientPhone;
    private String patientAbha;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(
                R.layout.activity_doctor_recommendation
        );

        TextView backButton =
                findViewById(
                        R.id.btnBackDoctorRecommendation
                );

        TextView doctorName =
                findViewById(
                        R.id.txtSuggestedDoctor
                );

        TextView concernText =
                findViewById(
                        R.id.txtDetectedConcern
                );

        TextView reviewText =
                findViewById(
                        R.id.txtDoctorReview
                );

        TextView continueButton =
                findViewById(
                        R.id.btnContinueDoctor
                );

        patientName =
                getIntent().getStringExtra(
                        "patient_name"
                );

        patientId =
                getIntent().getStringExtra(
                        "patient_id"
                );

        patientAge =
                getIntent().getStringExtra(
                        "patient_age"
                );

        patientGender =
                getIntent().getStringExtra(
                        "patient_gender"
                );

        patientPhone =
                getIntent().getStringExtra(
                        "patient_phone"
                );

        patientAbha =
                getIntent().getStringExtra(
                        "patient_abha"
                );

        String doctor =
                getIntent().getStringExtra(
                        "suggested_doctor"
                );

        boolean reviewRecommended =
                getIntent().getBooleanExtra(
                        "doctor_review_recommended",
                        false
                );

        ArrayList<String> concerns =
                getIntent().getStringArrayListExtra(
                        "health_concerns"
                );

        if (doctor == null || doctor.isEmpty()) {

            doctor =
                    "General Physician";
        }

        doctorName.setText(
                doctor
        );

        if (concerns != null
                && !concerns.isEmpty()) {

            StringBuilder builder =
                    new StringBuilder();

            for (String concern : concerns) {

                builder
                        .append("• ")
                        .append(concern)
                        .append("\n");
            }

            concernText.setText(
                    builder.toString().trim()
            );

        } else {

            concernText.setText(
                    "No specific symptom category was detected."
            );
        }

        if (reviewRecommended) {

            reviewText.setText(
                    "Based on the information you provided, " +
                            "medical evaluation is recommended."
            );

        } else {

            reviewText.setText(
                    "This is a screening-based suggestion " +
                            "for the appropriate type of doctor."
            );
        }

        backButton.setOnClickListener(v ->
                finish()
        );

        continueButton.setOnClickListener(v ->
                openDashboard()
        );
    }

    private void openDashboard() {

        Intent intent =
                new Intent(
                        DoctorRecommendationActivity.this,
                        DashboardActivity.class
                );

        intent.putExtra(
                "patient_name",
                patientName
        );

        intent.putExtra(
                "patient_id",
                patientId
        );

        intent.putExtra(
                "patient_age",
                patientAge
        );

        intent.putExtra(
                "patient_gender",
                patientGender
        );

        intent.putExtra(
                "patient_phone",
                patientPhone
        );

        intent.putExtra(
                "patient_abha",
                patientAbha
        );

        startActivity(intent);

        finish();
    }
}