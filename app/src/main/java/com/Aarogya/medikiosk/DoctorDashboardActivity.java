
package com.Aarogya.medikiosk;

import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class DoctorDashboardActivity extends AppCompatActivity {

    private DoctorAuthManager authManager;
    private LinearLayout appointmentContainer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_doctor_dashboard);

        authManager = new DoctorAuthManager(this);

        String doctorId =
                getIntent().getStringExtra("doctor_id");

        if (doctorId == null) {
            doctorId = authManager.getLoggedDoctorId();
        }

        if (doctorId == null) {
            openLogin();
            return;
        }

        try {

            Doctor doctor =
                    new DoctorRepository(this).findById(doctorId);

            if (doctor == null) {
                openLogin();
                return;
            }

            bindDoctor(doctor);
            showDemoAppointments(doctor.getId());

        } catch (Exception e) {

            Toast.makeText(
                    this,
                    "Could not load doctor profile",
                    Toast.LENGTH_LONG
            ).show();

            openLogin();
        }

        Button logout = findViewById(R.id.btnDoctorLogout);

        logout.setOnClickListener(v -> {
            authManager.logout();
            openLogin();
        });
    }

    private void bindDoctor(Doctor doctor) {

        TextView name = findViewById(R.id.txtDoctorName);
        TextView specialization =
                findViewById(R.id.txtDoctorSpecialization);
        TextView hospital = findViewById(R.id.txtDoctorHospital);

        name.setText(doctor.getName());

        specialization.setText(
                doctor.getSpecialization()
                        + " | " + doctor.getExperience()
        );

        hospital.setText(doctor.getHospital());

        appointmentContainer =
                findViewById(R.id.demoAppointmentContainer);
    }

    private void showDemoAppointments(String doctorId) {

        String[][] appointments = {
                {"P001", "Aarav Demo Patient", "10:00 AM", "Pending"},
                {"P002", "Ananya Demo Patient", "11:30 AM", "Confirmed"},
                {"P003", "Rohan Demo Patient", "02:00 PM", "Completed"}
        };

        int count = 0;

        for (String[] appointment : appointments) {

            if (!appointmentBelongsToDoctor(
                    doctorId,
                    appointment[0]
            )) {
                continue;
            }

            count++;

            LinearLayout card = new LinearLayout(this);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setPadding(dp(16), dp(14), dp(16), dp(14));

            GradientDrawable background = new GradientDrawable();
            background.setColor(Color.WHITE);
            background.setCornerRadius(dp(12));
            background.setStroke(dp(1), 0xFFE0EBE8);

            card.setBackground(background);

            LinearLayout.LayoutParams params =
                    new LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT,
                            LinearLayout.LayoutParams.WRAP_CONTENT
                    );

            params.bottomMargin = dp(12);
            card.setLayoutParams(params);

            TextView patient = createText(
                    appointment[1],
                    16,
                    true
            );

            TextView details = createText(
                    "Patient ID: " + appointment[0]
                            + "\nTime: " + appointment[2]
                            + "\nStatus: " + appointment[3],
                    13,
                    false
            );

            card.addView(patient);
            card.addView(details);

            appointmentContainer.addView(card);
        }

        TextView countView =
                findViewById(R.id.txtDemoAppointmentCount);

        countView.setText(count + " sample appointments");
    }

    private boolean appointmentBelongsToDoctor(
            String doctorId,
            String patientId
    ) {
        // Static demonstration assignment.
        if ("DOC001".equals(doctorId)) {
            return "P001".equals(patientId);
        }

        if ("DOC002".equals(doctorId)) {
            return "P002".equals(patientId);
        }

        if ("DOC003".equals(doctorId)) {
            return "P003".equals(patientId);
        }

        return false;
    }

    private TextView createText(
            String value,
            int size,
            boolean bold
    ) {

        TextView text = new TextView(this);
        text.setText(value);
        text.setTextColor(0xFF173D39);
        text.setTextSize(size);
        text.setPadding(0, dp(4), 0, dp(4));

        if (bold) {
            text.setTypeface(null, Typeface.BOLD);
        }

        return text;
    }

    private int dp(int value) {
        return (int) (
                value * getResources()
                        .getDisplayMetrics().density
        );
    }

    private void openLogin() {

        Intent intent = new Intent(
                this,
                DoctorLoginActivity.class
        );

        startActivity(intent);
        finish();
    }
}
