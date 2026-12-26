
package com.Aarogya.medikiosk;

import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.List;
import java.util.Map;

public class SummaryActivity extends AppCompatActivity {

    private TextView txtPatientName;
    private TextView txtPatientId;
    private TextView txtPatientAge;
    private TextView txtPatientGender;
    private TextView txtPatientPhone;
    private TextView txtPatientAbha;
    private TextView txtSummaryStatus;

    private TextView btnSummaryBack;

    private Button btnOpenMedicalInformation;
    private Button btnRefreshSummary;

    private LinearLayout answersContainer;
    private LinearLayout triageContainer;

    private ProgressBar progressBar;

    private FirebaseFirestore firestore;

    private String patientId = "";
    private String patientName = "Patient";
    private String patientAge = "";
    private String patientGender = "";
    private String patientPhone = "";
    private String patientAbha = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_summary);

        firestore = FirebaseFirestore.getInstance();

        initializeViews();
        getPatientInformation();
        setupListeners();

        loadSummary();
    }

    private void initializeViews() {

        txtPatientName = findViewById(R.id.txtSummaryPatientName);
        txtPatientId = findViewById(R.id.txtSummaryPatientId);
        txtPatientAge = findViewById(R.id.txtSummaryPatientAge);
        txtPatientGender = findViewById(R.id.txtSummaryPatientGender);
        txtPatientPhone = findViewById(R.id.txtSummaryPatientPhone);
        txtPatientAbha = findViewById(R.id.txtSummaryPatientAbha);

        txtSummaryStatus = findViewById(R.id.txtSummaryStatus);

        answersContainer = findViewById(R.id.answersContainer);
        triageContainer = findViewById(R.id.triageContainer);

        progressBar = findViewById(R.id.summaryProgress);

        // XML defines this as TextView, not Button.
        btnSummaryBack = findViewById(R.id.btnSummaryBack);

        btnOpenMedicalInformation =
                findViewById(R.id.btnOpenMedicalInformation);

        btnRefreshSummary =
                findViewById(R.id.btnRefreshSummary);

        if (txtPatientName == null ||
                txtPatientId == null ||
                txtPatientAge == null ||
                txtPatientGender == null ||
                txtPatientPhone == null ||
                txtPatientAbha == null ||
                txtSummaryStatus == null ||
                answersContainer == null ||
                triageContainer == null ||
                progressBar == null ||
                btnSummaryBack == null ||
                btnOpenMedicalInformation == null ||
                btnRefreshSummary == null) {

            Toast.makeText(
                    this,
                    "Summary layout is missing required views.",
                    Toast.LENGTH_LONG
            ).show();

            finish();
        }
    }

    private void getPatientInformation() {

        Intent intent = getIntent();

        patientId = getExtra(intent, "patient_id");
        patientName = getExtra(intent, "patient_name");
        patientAge = getExtra(intent, "patient_age");
        patientGender = getExtra(intent, "patient_gender");
        patientPhone = getExtra(intent, "patient_phone");
        patientAbha = getExtra(intent, "patient_abha");

        if (patientName.isEmpty()) {
            patientName = "Patient";
        }

        txtPatientName.setText(patientName);
        txtPatientId.setText("Patient ID: " + displayValue(patientId));
        txtPatientAge.setText("Age: " + displayValue(patientAge));
        txtPatientGender.setText("Gender: " + displayValue(patientGender));
        txtPatientPhone.setText("Phone: " + displayValue(patientPhone));
        txtPatientAbha.setText("ABHA: " + displayValue(patientAbha));
    }

    private String getExtra(Intent intent, String key) {

        String value = intent.getStringExtra(key);

        return value == null ? "" : value.trim();
    }

    private void setupListeners() {

        btnSummaryBack.setOnClickListener(v -> finish());

        btnRefreshSummary.setOnClickListener(v -> loadSummary());

        btnOpenMedicalInformation.setOnClickListener(v -> {

            if (patientId.isEmpty()) {

                Toast.makeText(
                        this,
                        "Patient ID is missing.",
                        Toast.LENGTH_SHORT
                ).show();

                return;
            }

            Intent intent = new Intent(
                    SummaryActivity.this,
                    MedicalInformationActivity.class
            );

            passPatientInformation(intent);

            startActivity(intent);
        });
    }

    private void loadSummary() {

        if (patientId.isEmpty()) {

            progressBar.setVisibility(View.GONE);

            showStatus(
                    "Patient ID is missing. Please return and identify the patient again."
            );

            addMessage(
                    answersContainer,
                    "Unable to load the summary without a patient ID."
            );

            return;
        }

        progressBar.setVisibility(View.VISIBLE);

        txtSummaryStatus.setText("Loading patient summary...");

        answersContainer.removeAllViews();
        triageContainer.removeAllViews();

        firestore.collection("patients")
                .document(patientId)
                .get()
                .addOnSuccessListener(this::displaySummary)
                .addOnFailureListener(e -> {

                    progressBar.setVisibility(View.GONE);

                    showStatus(
                            "Unable to load summary: " + e.getMessage()
                    );

                    addMessage(
                            answersContainer,
                            "Could not retrieve medical history. Please check your internet connection and Firestore permissions."
                    );

                    Toast.makeText(
                            SummaryActivity.this,
                            "Failed to load patient summary.",
                            Toast.LENGTH_LONG
                    ).show();
                });
    }

    private void displaySummary(DocumentSnapshot document) {

        progressBar.setVisibility(View.GONE);

        answersContainer.removeAllViews();
        triageContainer.removeAllViews();

        if (!document.exists()) {

            showStatus(
                    "No saved patient record found in Firestore."
            );

            addMessage(
                    answersContainer,
                    "No patient record was found for ID: " + patientId
            );

            addMessage(
                    triageContainer,
                    "Screening information is not available."
            );

            return;
        }

        Map<String, Object> medicalHistory =
                getMap(document.get("medicalHistory"));

        Map<String, Object> triage =
                getMap(document.get("triage"));

        if (medicalHistory == null) {

            showStatus(
                    "Patient record found. Medical history has not been completed."
            );

            addMessage(
                    answersContainer,
                    "No medical history answers are available yet. Complete the health interview first."
            );

        } else {

            displayAnswers(medicalHistory);

            showStatus(
                    "Patient summary loaded successfully."
            );
        }

        if (triage != null) {

            displayTriage(triage);

        } else {

            addMessage(
                    triageContainer,
                    "Screening information is not available yet."
            );
        }
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> getMap(Object value) {

        if (value instanceof Map<?, ?>) {
            return (Map<String, Object>) value;
        }

        return null;
    }

    private void displayAnswers(Map<String, Object> history) {

        answersContainer.removeAllViews();

        boolean foundAnswer = false;

        for (int i = 1; i <= 8; i++) {

            String question = getMapString(
                    history,
                    "question" + i
            );

            String answer = getMapString(
                    history,
                    "answer" + i
            );

            if (question.isEmpty() && answer.isEmpty()) {
                continue;
            }

            foundAnswer = true;

            LinearLayout card = createCard();

            addText(
                    card,
                    "Question " + i,
                    13,
                    true
            );

            if (!question.isEmpty()) {

                addText(
                        card,
                        question,
                        16,
                        true
                );
            }

            addText(
                    card,
                    answer.isEmpty()
                            ? "No answer available."
                            : answer,
                    15,
                    false
            );

            answersContainer.addView(card);
        }

        if (!foundAnswer) {

            addMessage(
                    answersContainer,
                    "The medical history document exists, but no question answers were found."
            );
        }
    }

    private void displayTriage(Map<String, Object> triage) {

        triageContainer.removeAllViews();

        String status = getMapString(
                triage,
                "status"
        );

        String recommendation = getMapString(
                triage,
                "recommendation"
        );

        String suggestedDoctor = getMapString(
                triage,
                "suggestedDoctor"
        );

        boolean redFlag = Boolean.TRUE.equals(
                triage.get("redFlagDetected")
        );

        LinearLayout card = createCard();

        addText(
                card,
                "Screening Status",
                15,
                true
        );

        TextView statusView = createText(
                status.isEmpty()
                        ? "Not available"
                        : status,
                17,
                true
        );

        statusView.setTextColor(
                redFlag
                        ? Color.RED
                        : Color.rgb(0, 105, 92)
        );

        card.addView(statusView);

        addText(
                card,
                "Suggested doctor: "
                        + displayValue(suggestedDoctor),
                15,
                true
        );

        addText(
                card,
                "Recommendation: "
                        + displayValue(recommendation),
                14,
                false
        );

        addText(
                card,
                "Screening method: "
                        + displayValue(
                        getMapString(triage, "screeningType")
                ),
                12,
                false
        );

        Object concernsObject = triage.get("healthConcerns");

        if (concernsObject instanceof List<?>) {

            addText(
                    card,
                    "Reported health concerns",
                    15,
                    true
            );

            for (Object concern : (List<?>) concernsObject) {

                addText(
                        card,
                        "• " + String.valueOf(concern),
                        14,
                        false
                );
            }
        }

        Object reasonsObject = triage.get("reasons");

        if (reasonsObject instanceof List<?>) {

            addText(
                    card,
                    "Screening reasons",
                    15,
                    true
            );

            for (Object reason : (List<?>) reasonsObject) {

                addText(
                        card,
                        "• " + String.valueOf(reason),
                        14,
                        false
                );
            }
        }

        triageContainer.addView(card);

        addText(
                triageContainer,
                "Important: This is preliminary rule-based screening, not a medical diagnosis. A qualified clinician must review the information.",
                12,
                false
        );
    }

    private String getMapString(
            Map<String, Object> map,
            String key
    ) {

        Object value = map.get(key);

        return value == null
                ? ""
                : String.valueOf(value);
    }

    private String displayValue(String value) {

        return value == null || value.trim().isEmpty()
                ? "Not provided"
                : value;
    }

    private LinearLayout createCard() {

        LinearLayout card = new LinearLayout(this);

        card.setOrientation(LinearLayout.VERTICAL);

        card.setPadding(
                dp(16),
                dp(16),
                dp(16),
                dp(16)
        );

        card.setBackgroundResource(
                android.R.drawable.dialog_holo_light_frame
        );

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        params.setMargins(
                0,
                dp(8),
                0,
                dp(8)
        );

        card.setLayoutParams(params);

        return card;
    }

    private TextView createText(
            String value,
            int size,
            boolean bold
    ) {

        TextView text = new TextView(this);

        text.setText(value);
        text.setTextSize(size);
        text.setTextColor(Color.rgb(30, 55, 50));

        text.setPadding(
                0,
                dp(5),
                0,
                dp(5)
        );

        if (bold) {
            text.setTypeface(
                    null,
                    Typeface.BOLD
            );
        }

        return text;
    }

    private void addText(
            LinearLayout parent,
            String value,
            int size,
            boolean bold
    ) {

        parent.addView(
                createText(
                        value,
                        size,
                        bold
                )
        );
    }

    private void addMessage(
            LinearLayout parent,
            String message
    ) {

        TextView text = createText(
                message,
                14,
                false
        );

        text.setGravity(Gravity.CENTER);

        parent.addView(text);
    }

    private void showStatus(String message) {

        txtSummaryStatus.setText(message);
    }

    private void passPatientInformation(Intent intent) {

        intent.putExtra("patient_id", patientId);
        intent.putExtra("patient_name", patientName);
        intent.putExtra("patient_age", patientAge);
        intent.putExtra("patient_gender", patientGender);
        intent.putExtra("patient_phone", patientPhone);
        intent.putExtra("patient_abha", patientAbha);
    }

    private int dp(int value) {

        return (int) (
                value * getResources()
                        .getDisplayMetrics()
                        .density
        );
    }
}
