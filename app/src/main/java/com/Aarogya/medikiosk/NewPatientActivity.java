package com.Aarogya.medikiosk;

import android.content.Intent;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class NewPatientActivity extends AppCompatActivity {

    private EditText fullName;
    private EditText age;
    private EditText gender;
    private EditText phone;
    private EditText abhaId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_new_patient);

        fullName = findViewById(R.id.edtFullName);
        age = findViewById(R.id.edtAge);
        gender = findViewById(R.id.edtGender);
        phone = findViewById(R.id.edtPhone);
        abhaId = findViewById(R.id.edtAbhaOptional);

        TextView backButton = findViewById(R.id.btnBackNewPatient);
        TextView continueButton = findViewById(R.id.btnContinueNewPatient);

        // Back
        backButton.setOnClickListener(v -> finish());

        // Register & Continue
        continueButton.setOnClickListener(v -> {

            String name = fullName.getText().toString().trim();
            String ageValue = age.getText().toString().trim();
            String genderValue = gender.getText().toString().trim();
            String phoneValue = phone.getText().toString().trim();
            String abhaValue = abhaId.getText().toString().trim();

            // Validate name
            if (name.isEmpty()) {
                fullName.setError("Please enter your full name");
                fullName.requestFocus();
                return;
            }

            // Validate age
            if (ageValue.isEmpty()) {
                age.setError("Please enter your age");
                age.requestFocus();
                return;
            }

            int ageNumber;

            try {
                ageNumber = Integer.parseInt(ageValue);
            } catch (NumberFormatException e) {
                age.setError("Please enter a valid age");
                age.requestFocus();
                return;
            }

            if (ageNumber < 1 || ageNumber > 120) {
                age.setError("Please enter an age between 1 and 120");
                age.requestFocus();
                return;
            }

            // Validate gender
            if (genderValue.isEmpty()) {
                gender.setError("Please enter your gender");
                gender.requestFocus();
                return;
            }

            // Validate phone
            if (phoneValue.isEmpty()) {
                phone.setError("Please enter your phone number");
                phone.requestFocus();
                return;
            }

            // Clean phone number
            String cleanPhone = phoneValue
                    .replace(" ", "")
                    .replace("-", "");

            if (cleanPhone.startsWith("+91")) {
                cleanPhone = cleanPhone.substring(3);
            }

            if (cleanPhone.length() != 10) {
                phone.setError("Please enter a valid 10-digit phone number");
                phone.requestFocus();
                return;
            }

            // Generate patient ID
            // IMPORTANT: A11111 → A11112 → ... → A99999 → AA11111
            String patientId = PatientIdGenerator.generate(this);

            Toast.makeText(
                    NewPatientActivity.this,
                    "Patient ID: " + patientId,
                    Toast.LENGTH_LONG
            ).show();

            // Open Consent
            Intent intent = new Intent(
                    NewPatientActivity.this,
                    ConsentActivity.class
            );

            // Pass patient information
            intent.putExtra("patient_name", name);
            intent.putExtra("patient_age", ageValue);
            intent.putExtra("patient_gender", genderValue);
            intent.putExtra("patient_phone", phoneValue);
            intent.putExtra("patient_abha", abhaValue);
            intent.putExtra("patient_id", patientId);

            startActivity(intent);
        });
    }
}