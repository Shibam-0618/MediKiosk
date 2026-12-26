package com.Aarogya.medikiosk;

import android.content.Intent;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class OtpVerificationActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_otp_verification);

        TextView backButton = findViewById(R.id.btnBackOtp);
        TextView verifyButton = findViewById(R.id.btnVerifyOtp);
        TextView resendButton = findViewById(R.id.btnResendOtp);

        TextView description = findViewById(R.id.txtOtpDescription);
        EditText otpInput = findViewById(R.id.edtOtp);

        // Receive mobile number
        String mobile = getIntent()
                .getStringExtra("mobile_number");

        if (mobile != null && !mobile.isEmpty()) {
            description.setText(
                    "We've sent a 6-digit OTP to +91 " + mobile
            );
        }

        // Back
        backButton.setOnClickListener(v -> finish());

        // Verify OTP
        verifyButton.setOnClickListener(v -> {

            String otp = otpInput.getText()
                    .toString()
                    .trim();

            if (otp.isEmpty()) {

                otpInput.setError("Please enter the OTP");
                otpInput.requestFocus();
                return;
            }

            if (otp.length() != 6) {

                otpInput.setError(
                        "OTP must contain 6 digits"
                );
                otpInput.requestFocus();
                return;
            }

            /*
             * DEMO OTP VERIFICATION
             *
             * Real SMS OTP will be connected
             * through Firebase later.
             */

            Toast.makeText(
                    OtpVerificationActivity.this,
                    "Mobile number verified ✓",
                    Toast.LENGTH_SHORT
            ).show();

            // Continue to New Patient
            Intent intent = new Intent(
                    OtpVerificationActivity.this,
                    NewPatientActivity.class
            );

            intent.putExtra("mobile_number", mobile);

            startActivity(intent);

            finish();
        });

        // Resend OTP
        resendButton.setOnClickListener(v -> {

            Toast.makeText(
                    OtpVerificationActivity.this,
                    "A new OTP has been sent.",
                    Toast.LENGTH_SHORT
            ).show();
        });
    }
}