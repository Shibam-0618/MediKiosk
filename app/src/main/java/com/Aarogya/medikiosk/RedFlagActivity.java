package com.Aarogya.medikiosk;

import android.content.Intent;
import android.media.AudioManager;
import android.media.ToneGenerator;
import android.os.Bundle;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.os.VibratorManager;
import android.content.Context;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;

public class RedFlagActivity extends AppCompatActivity {

    private ToneGenerator toneGenerator;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_red_flag);

        // =====================================================
        // FIND VIEWS
        // =====================================================

        TextView reasonsText =
                findViewById(R.id.txtRedFlagReasons);

        TextView alertStaffButton =
                findViewById(R.id.btnAlertStaff);

        TextView reviewButton =
                findViewById(R.id.btnContinueReview);

        // =====================================================
        // GET RED FLAG REASONS
        // =====================================================

        ArrayList<String> reasons =
                getIntent().getStringArrayListExtra(
                        "red_flag_reasons"
                );

        if (reasons != null && !reasons.isEmpty()) {

            StringBuilder text =
                    new StringBuilder();

            for (String reason : reasons) {

                text.append("• ")
                        .append(reason)
                        .append("\n");
            }

            reasonsText.setText(
                    text.toString()
            );

        } else {

            reasonsText.setText(
                    "Potentially serious symptoms were detected."
            );
        }

        // =====================================================
        // SOUND + VIBRATION
        // =====================================================

        playEmergencyAlert();

        // =====================================================
        // ALERT STAFF BUTTON
        // =====================================================

        alertStaffButton.setOnClickListener(v -> {

            stopAlertSound();

            openDashboard();
        });

        // =====================================================
        // CONTINUE REVIEW BUTTON
        // =====================================================

        reviewButton.setOnClickListener(v -> {

            stopAlertSound();

            openDashboard();
        });
    }

    // =========================================================
    // PLAY RED FLAG ALERT
    // =========================================================

    private void playEmergencyAlert() {

        // -----------------------------------------------------
        // VIBRATION
        // -----------------------------------------------------

        try {

            if (android.os.Build.VERSION.SDK_INT >=
                    android.os.Build.VERSION_CODES.S) {

                VibratorManager vibratorManager =
                        (VibratorManager)
                                getSystemService(
                                        Context.VIBRATOR_MANAGER_SERVICE
                                );

                if (vibratorManager != null) {

                    Vibrator vibrator =
                            vibratorManager.getDefaultVibrator();

                    long[] pattern = {
                            0,
                            500,
                            250,
                            500,
                            250,
                            800
                    };

                    vibrator.vibrate(
                            VibrationEffect.createWaveform(
                                    pattern,
                                    -1
                            )
                    );
                }

            } else {

                Vibrator vibrator =
                        (Vibrator)
                                getSystemService(
                                        Context.VIBRATOR_SERVICE
                                );

                if (vibrator != null) {

                    long[] pattern = {
                            0,
                            500,
                            250,
                            500,
                            250,
                            800
                    };

                    vibrator.vibrate(
                            VibrationEffect.createWaveform(
                                    pattern,
                                    -1
                            )
                    );
                }
            }

        } catch (Exception ignored) {
        }

        // -----------------------------------------------------
        // ALERT SOUND
        // -----------------------------------------------------

        try {

            toneGenerator =
                    new ToneGenerator(
                            AudioManager.STREAM_ALARM,
                            100
                    );

            toneGenerator.startTone(
                    ToneGenerator.TONE_CDMA_ALERT_CALL_GUARD,
                    1500
            );

        } catch (Exception ignored) {
        }
    }

    // =========================================================
    // STOP SOUND
    // =========================================================

    private void stopAlertSound() {

        if (toneGenerator != null) {

            try {

                toneGenerator.stopTone();
                toneGenerator.release();

            } catch (Exception ignored) {
            }

            toneGenerator = null;
        }
    }

    // =========================================================
    // OPEN DASHBOARD
    // =========================================================

    private void openDashboard() {

        String patientName =
                getIntent().getStringExtra(
                        "patient_name"
                );

        String patientId =
                getIntent().getStringExtra(
                        "patient_id"
                );

        String patientAge =
                getIntent().getStringExtra(
                        "patient_age"
                );

        String patientGender =
                getIntent().getStringExtra(
                        "patient_gender"
                );

        String patientPhone =
                getIntent().getStringExtra(
                        "patient_phone"
                );

        String patientAbha =
                getIntent().getStringExtra(
                        "patient_abha"
                );

        Intent intent =
                new Intent(
                        RedFlagActivity.this,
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

    // =========================================================
    // STOP ALERT WHEN ACTIVITY IS CLOSED
    // =========================================================

    @Override
    protected void onDestroy() {

        stopAlertSound();

        super.onDestroy();
    }
}