
package com.Aarogya.medikiosk;

import android.content.Intent;
import android.graphics.Typeface;
import android.os.Bundle;
import android.text.InputType;
import android.view.Gravity;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.Timestamp;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class MedicalHistoryActivity extends AppCompatActivity {

    private FirebaseFirestore firestore;

    private String patientId = "";
    private String patientName = "Patient";
    private String patientAge = "";
    private String patientGender = "";
    private String patientPhone = "";
    private String patientAbha = "";

    private final EditText[] answerFields = new EditText[8];

    private Button submitButton;
    private LinearLayout mainLayout;

    private final String[] questions = {
            "What brings you to the hospital today?",
            "When did this problem start?",
            "Can you describe your symptoms?",
            "Have you experienced this problem before?",
            "Are you currently taking any medicines?",
            "Do you have any known allergies?",
            "Do you have any existing medical conditions?",
            "Is there anything else you would like the doctor to know?"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        firestore = FirebaseFirestore.getInstance();

        getPatientInformation();
        createMedicalHistoryForm();
    }

    private void getPatientInformation() {

        Intent intent = getIntent();

        patientId = intent.getStringExtra("patient_id");
        patientName = intent.getStringExtra("patient_name");
        patientAge = intent.getStringExtra("patient_age");
        patientGender = intent.getStringExtra("patient_gender");
        patientPhone = intent.getStringExtra("patient_phone");
        patientAbha = intent.getStringExtra("patient_abha");

        if (patientId == null) patientId = "";
        if (patientName == null) patientName = "Patient";
        if (patientAge == null) patientAge = "";
        if (patientGender == null) patientGender = "";
        if (patientPhone == null) patientPhone = "";
        if (patientAbha == null) patientAbha = "";
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density);
    }

    private TextView createText(String value, int size, boolean bold) {

        TextView textView = new TextView(this);
        textView.setText(value);
        textView.setTextSize(size);
        textView.setTextColor(0xFF202124);
        textView.setPadding(0, dp(8), 0, dp(8));

        if (bold) {
            textView.setTypeface(null, Typeface.BOLD);
        }

        return textView;
    }

    private void createMedicalHistoryForm() {

        ScrollView scrollView = new ScrollView(this);

        mainLayout = new LinearLayout(this);
        mainLayout.setOrientation(LinearLayout.VERTICAL);
        mainLayout.setPadding(dp(20), dp(20), dp(20), dp(24));

        scrollView.addView(mainLayout);

        setContentView(scrollView);

        TextView title = createText(
                "Medical History",
                26,
                true
        );

        mainLayout.addView(title);

        TextView patientDetails = createText(
                "Patient: " + patientName +
                        "\nPatient ID: " +
                        (patientId.isEmpty() ? "Not available" : patientId),
                15,
                false
        );

        mainLayout.addView(patientDetails);

        TextView instruction = createText(
                "Please answer all questions as accurately as possible. " +
                        "Your responses will be saved for doctor review.",
                14,
                false
        );

        mainLayout.addView(instruction);

        for (int i = 0; i < questions.length; i++) {

            TextView question = createText(
                    (i + 1) + ". " + questions[i],
                    16,
                    true
            );

            mainLayout.addView(question);

            EditText answer = new EditText(this);

            answer.setHint("Enter your answer...");
            answer.setTextSize(15);
            answer.setGravity(Gravity.TOP | Gravity.START);
            answer.setMinLines(2);
            answer.setMaxLines(5);
            answer.setPadding(
                    dp(12),
                    dp(12),
                    dp(12),
                    dp(12)
            );

            answer.setInputType(
                    InputType.TYPE_CLASS_TEXT |
                            InputType.TYPE_TEXT_FLAG_MULTI_LINE |
                            InputType.TYPE_TEXT_FLAG_CAP_SENTENCES
            );

            LinearLayout.LayoutParams params =
                    new LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT,
                            LinearLayout.LayoutParams.WRAP_CONTENT
                    );

            params.bottomMargin = dp(12);

            mainLayout.addView(answer, params);

            answerFields[i] = answer;
        }

        submitButton = new Button(this);
        submitButton.setText("Submit Medical History");

        mainLayout.addView(submitButton);

        submitButton.setOnClickListener(v -> saveMedicalHistory());
    }

    private void saveMedicalHistory() {

        if (patientId.trim().isEmpty()) {
            Toast.makeText(
                    this,
                    "Patient ID is missing. Please reopen the patient record.",
                    Toast.LENGTH_LONG
            ).show();
            return;
        }

        Map<String, Object> medicalHistory = new HashMap<>();

        for (int i = 0; i < questions.length; i++) {

            String answer = answerFields[i].getText()
                    .toString()
                    .trim();

            if (answer.isEmpty()) {
                answerFields[i].setError("Please answer this question");
                answerFields[i].requestFocus();

                Toast.makeText(
                        this,
                        "Please answer all eight questions.",
                        Toast.LENGTH_SHORT
                ).show();

                return;
            }

            medicalHistory.put("question" + (i + 1), questions[i]);
            medicalHistory.put("answer" + (i + 1), answer);
        }

        medicalHistory.put(
                "completedAt",
                System.currentTimeMillis()
        );

        Map<String, Object> triage = performScreening();

        Map<String, Object> update = new HashMap<>();

        update.put("medicalHistory", medicalHistory);
        update.put("triage", triage);
        update.put("updatedAt", FieldValue.serverTimestamp());

        submitButton.setEnabled(false);
        submitButton.setText("Saving...");

        firestore.collection("patients")
                .document(patientId)
                .update(update)
                .addOnSuccessListener(unused -> {

                    Toast.makeText(
                            this,
                            "Medical history saved successfully.",
                            Toast.LENGTH_SHORT
                    ).show();

                    openNextScreen(triage);

                })
                .addOnFailureListener(error -> {

                    submitButton.setEnabled(true);
                    submitButton.setText("Submit Medical History");

                    Toast.makeText(
                            this,
                            "Unable to save medical history: " +
                                    error.getMessage(),
                            Toast.LENGTH_LONG
                    ).show();
                });
    }

    private Map<String, Object> performScreening() {

        String symptoms = (
                answerFields[0].getText().toString() + " " +
                        answerFields[2].getText().toString() + " " +
                        answerFields[7].getText().toString()
        ).toLowerCase(Locale.ROOT);

        String duration = answerFields[1].getText()
                .toString()
                .toLowerCase(Locale.ROOT);

        boolean redFlagDetected = containsAny(
                symptoms,
                "chest pain",
                "difficulty breathing",
                "can't breathe",
                "cannot breathe",
                "severe bleeding",
                "unconscious",
                "not responding",
                "seizure",
                "stroke",
                "sudden weakness",
                "suicidal"
        );

        boolean persistentProblem = containsAny(
                duration,
                "week",
                "month",
                "year",
                "long time",
                "several days"
        );

        List<String> healthConcerns = new ArrayList<>();

        if (containsAny(symptoms, "fever", "temperature")) {
            healthConcerns.add("Fever reported");
        }

        if (containsAny(symptoms, "pain", "ache")) {
            healthConcerns.add("Pain reported");
        }

        if (containsAny(symptoms, "cough")) {
            healthConcerns.add("Cough reported");
        }

        if (containsAny(symptoms, "vomiting")) {
            healthConcerns.add("Vomiting reported");
        }

        boolean doctorReviewRecommended =
                redFlagDetected ||
                        persistentProblem ||
                        !healthConcerns.isEmpty();

        String status;
        String recommendation;
        String suggestedDoctor;

        if (redFlagDetected) {

            status = "URGENT";
            recommendation =
                    "Potential emergency symptoms reported. " +
                            "Seek immediate clinical assessment. Do not rely on this automated screening.";

            suggestedDoctor = "Emergency Department";

        } else if (doctorReviewRecommended) {

            status = "DOCTOR_REVIEW_RECOMMENDED";
            recommendation =
                    "A healthcare professional should review the patient's reported symptoms and history.";

            suggestedDoctor = "General Physician";

        } else {

            status = "NO_CONCERN_DETECTED";
            recommendation =
                    "No configured screening keywords were detected. " +
                            "This does not rule out a medical condition. Clinical review is still appropriate.";

            suggestedDoctor = "General Physician";
        }

        List<String> reasons = new ArrayList<>();

        if (redFlagDetected) {
            reasons.add("Potential emergency symptom keyword detected in patient response.");
        }

        if (persistentProblem) {
            reasons.add("Patient reported a potentially prolonged symptom duration.");
        }

        if (!healthConcerns.isEmpty()) {
            reasons.add("Reported symptoms require clinical review.");
        }

        Map<String, Object> triage = new HashMap<>();

        triage.put("redFlagDetected", redFlagDetected);
        triage.put(
                "screeningType",
                "Rule-based symptom and duration screening"
        );
        triage.put("screenedAt", System.currentTimeMillis());
        triage.put("durationDays", 0);
        triage.put("persistentProblem", persistentProblem);
        triage.put("healthConcerns", healthConcerns);
        triage.put("doctorReviewRecommended", doctorReviewRecommended);
        triage.put("suggestedDoctor", suggestedDoctor);
        triage.put("status", status);
        triage.put("recommendation", recommendation);
        triage.put("reasons", reasons);

        return triage;
    }

    private boolean containsAny(String text, String... keywords) {

        for (String keyword : keywords) {
            if (text.contains(keyword)) {
                return true;
            }
        }

        return false;
    }

    private void openNextScreen(Map<String, Object> triage) {

        boolean redFlagDetected =
                Boolean.TRUE.equals(triage.get("redFlagDetected"));

        Intent intent;

        if (redFlagDetected) {

            intent = new Intent(
                    MedicalHistoryActivity.this,
                    RedFlagActivity.class
            );

        } else {

            intent = new Intent(
                    MedicalHistoryActivity.this,
                    DoctorRecommendationActivity.class
            );
        }

        intent.putExtra("patient_id", patientId);
        intent.putExtra("patient_name", patientName);
        intent.putExtra("patient_age", patientAge);
        intent.putExtra("patient_gender", patientGender);
        intent.putExtra("patient_phone", patientPhone);
        intent.putExtra("patient_abha", patientAbha);

        intent.putExtra(
                "suggested_doctor",
                String.valueOf(triage.get("suggestedDoctor"))
        );

        intent.putExtra(
                "doctor_review_recommended",
                Boolean.TRUE.equals(
                        triage.get("doctorReviewRecommended")
                )
        );

        intent.putExtra(
                "red_flag_detected",
                redFlagDetected
        );

        intent.putExtra(
                "recommendation",
                String.valueOf(triage.get("recommendation"))
        );

        startActivity(intent);
        finish();
    }
}
