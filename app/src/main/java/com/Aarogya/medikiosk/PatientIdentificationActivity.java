package com.Aarogya.medikiosk;

import android.content.Intent;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

public class PatientIdentificationActivity extends AppCompatActivity {

    private FirebaseAuth firebaseAuth;
    private FirebaseFirestore firestore;

    private EditText patientIdInput;
    private EditText mobileNumber;

    private TextView continuePatientIdButton;
    private TextView generateOtpButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_patient_identification);

        // =====================================================
        // FIND VIEWS
        // =====================================================

        TextView backButton =
                findViewById(R.id.btnBackPatient);

        continuePatientIdButton =
                findViewById(R.id.btnContinuePatientId);

        generateOtpButton =
                findViewById(R.id.btnGenerateOtp);

        TextView abhaButton =
                findViewById(R.id.btnContinuePatient);

        TextView newPatientButton =
                findViewById(R.id.btnNewPatient);

        patientIdInput =
                findViewById(R.id.edtPatientId);

        mobileNumber =
                findViewById(R.id.edtMobile);

        // =====================================================
        // FIREBASE
        // =====================================================

        firebaseAuth =
                FirebaseAuth.getInstance();

        firestore =
                FirebaseFirestore.getInstance();

        // =====================================================
        // BACK BUTTON
        // =====================================================

        backButton.setOnClickListener(v -> finish());

        // =====================================================
        // EXISTING PATIENT
        // PATIENT ID → FIREBASE → DASHBOARD
        // =====================================================

        continuePatientIdButton.setOnClickListener(v -> {

            String patientId =
                    patientIdInput
                            .getText()
                            .toString()
                            .trim()
                            .toUpperCase();

            // -------------------------------------------------
            // CHECK EMPTY
            // -------------------------------------------------

            if (patientId.isEmpty()) {

                patientIdInput.setError(
                        "Please enter your Patient ID"
                );

                patientIdInput.requestFocus();

                return;
            }

            // -------------------------------------------------
            // Disable button while checking
            // -------------------------------------------------

            continuePatientIdButton.setEnabled(false);
            continuePatientIdButton.setAlpha(0.5f);

            // -------------------------------------------------
            // Check Firebase authentication
            // -------------------------------------------------

            if (firebaseAuth.getCurrentUser() != null) {

                checkPatient(patientId);

            } else {

                firebaseAuth
                        .signInAnonymously()
                        .addOnSuccessListener(authResult -> {

                            checkPatient(patientId);

                        })
                        .addOnFailureListener(e -> {

                            resetPatientIdButton();

                            Toast.makeText(
                                    PatientIdentificationActivity.this,
                                    "Authentication failed: "
                                            + e.getMessage(),
                                    Toast.LENGTH_LONG
                            ).show();
                        });
            }
        });

        // =====================================================
        // MOBILE NUMBER → DEMO OTP
        // =====================================================

        generateOtpButton.setOnClickListener(v -> {

            String mobile =
                    mobileNumber
                            .getText()
                            .toString()
                            .trim();

            // -------------------------------------------------
            // Validate mobile
            // -------------------------------------------------

            if (mobile.isEmpty()) {

                mobileNumber.setError(
                        "Please enter your mobile number"
                );

                mobileNumber.requestFocus();

                return;
            }

            if (mobile.length() != 10) {

                mobileNumber.setError(
                        "Please enter a valid 10-digit mobile number"
                );

                mobileNumber.requestFocus();

                return;
            }

            // -------------------------------------------------
            // DEMO OTP
            // -------------------------------------------------

            Toast.makeText(
                    PatientIdentificationActivity.this,
                    "OTP sent to +91 " + mobile,
                    Toast.LENGTH_LONG
            ).show();

            Intent intent =
                    new Intent(
                            PatientIdentificationActivity.this,
                            OtpVerificationActivity.class
                    );

            intent.putExtra(
                    "mobile_number",
                    mobile
            );

            startActivity(intent);
        });

        // =====================================================
        // ABHA
        // =====================================================

        abhaButton.setOnClickListener(v -> {

            Toast.makeText(
                    PatientIdentificationActivity.this,
                    "ABHA verification will be connected later.",
                    Toast.LENGTH_SHORT
            ).show();
        });

        // =====================================================
        // NEW PATIENT
        // =====================================================

        newPatientButton.setOnClickListener(v -> {

            Intent intent =
                    new Intent(
                            PatientIdentificationActivity.this,
                            NewPatientActivity.class
                    );

            startActivity(intent);
        });
    }

    // =========================================================
    // CHECK PATIENT ID IN FIRESTORE
    // =========================================================

    private void checkPatient(String patientId) {

        firestore
                .collection("patients")
                .document(patientId)
                .get()
                .addOnSuccessListener(documentSnapshot -> {

                    resetPatientIdButton();

                    if (documentSnapshot.exists()) {

                        // =====================================
                        // PATIENT FOUND
                        // =====================================

                        Toast.makeText(
                                PatientIdentificationActivity.this,
                                "Patient found ✓",
                                Toast.LENGTH_SHORT
                        ).show();

                        openDashboard(
                                documentSnapshot,
                                patientId
                        );

                    } else {

                        // =====================================
                        // PATIENT NOT FOUND
                        // =====================================

                        patientIdInput.setError(
                                "Patient ID not found"
                        );

                        patientIdInput.requestFocus();

                        Toast.makeText(
                                PatientIdentificationActivity.this,
                                "Patient ID not found. Please check your ID or register as a new patient.",
                                Toast.LENGTH_LONG
                        ).show();
                    }
                })
                .addOnFailureListener(e -> {

                    resetPatientIdButton();

                    Toast.makeText(
                            PatientIdentificationActivity.this,
                            "Could not check Patient ID: "
                                    + e.getMessage(),
                            Toast.LENGTH_LONG
                    ).show();
                });
    }

    // =========================================================
    // OPEN DASHBOARD WITH EXISTING PATIENT DATA
    // =========================================================

    private void openDashboard(
            DocumentSnapshot patient,
            String enteredPatientId
    ) {

        String patientId =
                patient.getString("patientId");

        String name =
                patient.getString("name");

        String age =
                patient.getString("age");

        String gender =
                patient.getString("gender");

        String phone =
                patient.getString("phone");

        String abha =
                patient.getString("abha");

        // -----------------------------------------------------
        // Safety fallback
        // -----------------------------------------------------

        if (patientId == null || patientId.isEmpty()) {

            patientId = enteredPatientId;
        }

        // -----------------------------------------------------
        // Open Dashboard
        // -----------------------------------------------------

        Intent intent =
                new Intent(
                        PatientIdentificationActivity.this,
                        DashboardActivity.class
                );

        intent.putExtra(
                "patient_id",
                patientId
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

        startActivity(intent);

        finish();
    }

    // =========================================================
    // ENABLE PATIENT ID BUTTON
    // =========================================================

    private void resetPatientIdButton() {

        continuePatientIdButton.setEnabled(true);
        continuePatientIdButton.setAlpha(1.0f);
    }
}