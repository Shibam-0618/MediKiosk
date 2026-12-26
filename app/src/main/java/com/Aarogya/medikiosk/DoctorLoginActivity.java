
package com.Aarogya.medikiosk;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class DoctorLoginActivity extends AppCompatActivity {

    private EditText edtDoctorId;
    private EditText edtDoctorPassword;
    private DoctorAuthManager authManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_doctor_login);

        authManager = new DoctorAuthManager(this);

        edtDoctorId = findViewById(R.id.edtDoctorId);
        edtDoctorPassword =
                findViewById(R.id.edtDoctorPassword);

        Button loginButton =
                findViewById(R.id.btnDoctorLogin);

        loginButton.setOnClickListener(v -> loginDoctor());
    }

    private void loginDoctor() {

        String id = edtDoctorId.getText().toString().trim();
        String password =
                edtDoctorPassword.getText().toString();

        if (id.isEmpty() || password.isEmpty()) {
            Toast.makeText(
                    this,
                    "Enter Doctor ID and password",
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }

        try {

            Doctor doctor = authManager.authenticate(id, password);

            if (doctor == null) {
                Toast.makeText(
                        this,
                        "Invalid demo credentials",
                        Toast.LENGTH_SHORT
                ).show();
                return;
            }

            authManager.saveLogin(doctor.getId());

            Intent intent = new Intent(
                    this,
                    DoctorDashboardActivity.class
            );

            intent.putExtra("doctor_id", doctor.getId());

            startActivity(intent);
            finish();

        } catch (Exception e) {

            Toast.makeText(
                    this,
                    "Login error: " + e.getMessage(),
                    Toast.LENGTH_LONG
            ).show();
        }
    }
}
