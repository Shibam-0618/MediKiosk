
package com.Aarogya.medikiosk;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class DoctorPatientSearchActivity extends AppCompatActivity {

    private EditText edtPatientId;
    private Button btnSearchPatient;
    private TextView txtSearchStatus;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_doctor_patient_search);

        edtPatientId = findViewById(R.id.edtPatientId);
        btnSearchPatient = findViewById(R.id.btnSearchPatient);
        txtSearchStatus = findViewById(R.id.txtSearchStatus);

        btnSearchPatient.setOnClickListener(v -> searchPatient());
    }

    private void searchPatient() {

        String patientId = edtPatientId.getText()
                .toString()
                .trim();

        txtSearchStatus.setText("");

        if (patientId.isEmpty()) {
            txtSearchStatus.setText("Please enter Patient ID.");
            return;
        }

        if (!patientId.matches("[A-Za-z0-9-]{3,50}")) {
            txtSearchStatus.setText("Invalid Patient ID format.");
            return;
        }

        // Supabase patient lookup will be connected in the next step.
        Toast.makeText(
                this,
                "Patient ID entered: " + patientId,
                Toast.LENGTH_SHORT
        ).show();
    }
}
