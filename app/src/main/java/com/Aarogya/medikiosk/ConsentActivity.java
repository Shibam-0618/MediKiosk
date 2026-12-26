package com.Aarogya.medikiosk;

import android.content.Intent;
import android.os.Bundle;
import android.widget.CheckBox;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class ConsentActivity extends AppCompatActivity {

    private CheckBox consentCheck;
    private TextView continueButton;

    private FirebaseAuth firebaseAuth;
    private FirebaseFirestore firestore;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_consent);

        TextView backButton =
                findViewById(R.id.btnBackConsent);

        continueButton =
                findViewById(R.id.btnContinueConsent);

        consentCheck =
                findViewById(R.id.checkboxConsent);

        firebaseAuth = FirebaseAuth.getInstance();
        firestore = FirebaseFirestore.getInstance();

        // Get patient information
        String name =
                getIntent().getStringExtra("patient_name");

        String age =
                getIntent().getStringExtra("patient_age");

        String gender =
                getIntent().getStringExtra("patient_gender");

        String phone =
                getIntent().getStringExtra("patient_phone");

        String abha =
                getIntent().getStringExtra("patient_abha");

        String patientId =
                getIntent().getStringExtra("patient_id");

        // Back button
        backButton.setOnClickListener(v -> finish());

        // Continue button disabled initially
        continueButton.setEnabled(false);
        continueButton.setAlpha(0.5f);

        // Consent checkbox
        consentCheck.setOnCheckedChangeListener(
                (buttonView, isChecked) -> {

                    continueButton.setEnabled(isChecked);

                    if (isChecked) {
                        continueButton.setAlpha(1.0f);
                    } else {
                        continueButton.setAlpha(0.5f);
                    }
                }
        );

        // Continue button
        continueButton.setOnClickListener(v -> {

            if (!consentCheck.isChecked()) {

                Toast.makeText(
                        ConsentActivity.this,
                        "Please provide your consent first.",
                        Toast.LENGTH_SHORT
                ).show();

                return;
            }

            if (patientId == null || patientId.isEmpty()) {

                Toast.makeText(
                        ConsentActivity.this,
                        "Patient ID is missing.",
                        Toast.LENGTH_LONG
                ).show();

                return;
            }

            // Disable button while saving
            continueButton.setEnabled(false);
            continueButton.setAlpha(0.5f);

            /*
             * STEP 1:
             * Sign in anonymously to Firebase.
             */
            firebaseAuth.signInAnonymously()
                    .addOnSuccessListener(authResult -> {

                        /*
                         * STEP 2:
                         * Create patient data.
                         */
                        Map<String, Object> patient =
                                new HashMap<>();

                        patient.put(
                                "patientId",
                                patientId
                        );

                        patient.put(
                                "name",
                                name
                        );

                        patient.put(
                                "age",
                                age
                        );

                        patient.put(
                                "gender",
                                gender
                        );

                        patient.put(
                                "phone",
                                phone
                        );

                        patient.put(
                                "abha",
                                abha
                        );

                        patient.put(
                                "consentGiven",
                                true
                        );

                        patient.put(
                                "createdAt",
                                System.currentTimeMillis()
                        );

                        /*
                         * STEP 3:
                         * Save patient to Firestore.
                         */
                        firestore
                                .collection("patients")
                                .document(patientId)
                                .set(patient)
                                .addOnSuccessListener(unused -> {

                                    Toast.makeText(
                                            ConsentActivity.this,
                                            "Patient registered successfully ✓",
                                            Toast.LENGTH_SHORT
                                    ).show();

                                    /*
                                     * STEP 4:
                                     * Open Dashboard.
                                     */
                                    Intent intent =
                                            new Intent(
                                                    ConsentActivity.this,
                                                    DashboardActivity.class
                                            );

                                    intent.putExtra(
                                            "patient_name",
                                            name
                                    );

                                    intent.putExtra(
                                            "patient_age",
                                            age
                                    );

                                    intent.putExtra(
                                            "patient_gender",
                                            gender
                                    );

                                    intent.putExtra(
                                            "patient_phone",
                                            phone
                                    );

                                    intent.putExtra(
                                            "patient_abha",
                                            abha
                                    );

                                    intent.putExtra(
                                            "patient_id",
                                            patientId
                                    );

                                    startActivity(intent);

                                    finish();
                                })
                                .addOnFailureListener(e -> {

                                    continueButton.setEnabled(true);
                                    continueButton.setAlpha(1.0f);

                                    Toast.makeText(
                                            ConsentActivity.this,
                                            "Could not save patient: "
                                                    + e.getMessage(),
                                            Toast.LENGTH_LONG
                                    ).show();
                                });

                    })
                    .addOnFailureListener(e -> {

                        continueButton.setEnabled(true);
                        continueButton.setAlpha(1.0f);

                        Toast.makeText(
                                ConsentActivity.this,
                                "Firebase authentication failed: "
                                        + e.getMessage(),
                                Toast.LENGTH_LONG
                        ).show();
                    });
        });
    }
}