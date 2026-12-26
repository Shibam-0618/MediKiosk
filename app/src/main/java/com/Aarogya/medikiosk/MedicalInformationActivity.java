
package com.Aarogya.medikiosk;

import android.content.Intent;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MedicalInformationActivity extends AppCompatActivity {

    private TextView txtMedicalPatientName;
    private TextView txtMedicalPatientId;
    private TextView txtDocumentCount;
    private TextView txtHistoryCount;
    private TextView txtMedicalStatus;

    private ProgressBar medicalProgress;

    private LinearLayout documentsContainer;
    private LinearLayout historyContainer;

    private Button btnMedicalBack;
    private Button btnRefreshMedical;

    private String patientId = "";
    private String patientName = "";
    private volatile String accessToken = "";

    private final ExecutorService executor =
            Executors.newSingleThreadExecutor();

    private volatile boolean isLoading = false;

    private SupabaseAuthManager authManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_medical_information);

        initializeViews();
        getPatientInformation();
        setupClickListeners();

        // FIXED: Constructor requires Context.
        authManager = new SupabaseAuthManager(this);

        authenticateAndLoad();
    }

    private void initializeViews() {

        btnMedicalBack = findViewById(R.id.btnMedicalBack);
        btnRefreshMedical = findViewById(R.id.btnRefreshMedical);

        txtMedicalPatientName =
                findViewById(R.id.txtMedicalPatientName);

        txtMedicalPatientId =
                findViewById(R.id.txtMedicalPatientId);

        txtDocumentCount =
                findViewById(R.id.txtDocumentCount);

        txtHistoryCount =
                findViewById(R.id.txtHistoryCount);

        txtMedicalStatus =
                findViewById(R.id.txtMedicalStatus);

        medicalProgress =
                findViewById(R.id.medicalProgress);

        documentsContainer =
                findViewById(R.id.documentsContainer);

        historyContainer =
                findViewById(R.id.historyContainer);
    }

    private void getPatientInformation() {

        patientId = getIntent().getStringExtra("patient_id");
        patientName = getIntent().getStringExtra("patient_name");

        if (patientId == null) {
            patientId = "";
        }

        if (patientName == null) {
            patientName = "Patient";
        }

        txtMedicalPatientName.setText(patientName);
        txtMedicalPatientId.setText("Patient ID: " + patientId);
    }

    private void setupClickListeners() {

        btnMedicalBack.setOnClickListener(v -> finish());

        btnRefreshMedical.setOnClickListener(v -> {

            if (!accessToken.isEmpty()) {
                loadMedicalInformation();
            } else {
                authenticateAndLoad();
            }
        });
    }

    private void authenticateAndLoad() {

        if (patientId.trim().isEmpty()) {
            showStatus("Patient ID is missing.");
            return;
        }

        showLoading(true);
        showStatus("Connecting to medical records...");

        authManager.signInAnonymously(
                new SupabaseAuthManager.AuthCallback() {

                    @Override
                    public void onSuccess(
                            String token,
                            String userId
                    ) {

                        accessToken = token;

                        runOnUiThread(
                                () -> loadMedicalInformation()
                        );
                    }

                    @Override
                    public void onError(String error) {

                        runOnUiThread(() -> {
                            showLoading(false);
                            showStatus(
                                    "Authentication failed: " + error
                            );
                        });
                    }
                }
        );
    }

    private void loadMedicalInformation() {

        if (isLoading) {
            return;
        }

        isLoading = true;

        showLoading(true);
        showStatus("Loading medical information...");

        documentsContainer.removeAllViews();
        historyContainer.removeAllViews();

        executor.execute(() -> {

            try {

                JSONArray documents = fetchDocuments();
                JSONArray history = fetchPatientHistory();

                runOnUiThread(() -> {

                    displayDocuments(documents);
                    displayHistory(history);

                    txtDocumentCount.setText(
                            String.valueOf(documents.length())
                    );

                    txtHistoryCount.setText(
                            String.valueOf(history.length())
                    );

                    if (documents.length() == 0 &&
                            history.length() == 0) {

                        showStatus("No medical records found.");

                    } else {

                        showStatus(
                                "Medical information loaded successfully."
                        );
                    }

                    showLoading(false);
                    isLoading = false;
                });

            } catch (Exception e) {

                runOnUiThread(() -> {

                    showLoading(false);
                    isLoading = false;

                    showStatus(
                            "Unable to load records: " + e.getMessage()
                    );
                });
            }
        });
    }

    private JSONArray fetchDocuments() throws Exception {

        String endpoint =
                SupabaseConfig.SUPABASE_URL
                        + "/rest/v1/medical_documents"
                        + "?patient_id=eq."
                        + encode(patientId)
                        + "&select=*"
                        + "&order=uploaded_at.desc";

        String response = sendRequest(
                endpoint,
                "GET",
                null
        );

        return new JSONArray(response);
    }

    private JSONArray fetchPatientHistory() throws Exception {

        String endpoint =
                SupabaseConfig.SUPABASE_URL
                        + "/rest/v1/patient_history"
                        + "?patient_id=eq."
                        + encode(patientId)
                        + "&select=*"
                        + "&order=event_date.desc";

        String response = sendRequest(
                endpoint,
                "GET",
                null
        );

        return new JSONArray(response);
    }

    private String sendRequest(
            String endpoint,
            String method,
            JSONObject body
    ) throws Exception {

        HttpURLConnection connection = null;

        try {

            URL url = new URL(endpoint);

            connection = (HttpURLConnection) url.openConnection();

            connection.setRequestMethod(method);
            connection.setConnectTimeout(15000);
            connection.setReadTimeout(20000);

            connection.setRequestProperty(
                    "apikey",
                    SupabaseConfig.SUPABASE_PUBLISHABLE_KEY
            );

            connection.setRequestProperty(
                    "Authorization",
                    "Bearer " + accessToken
            );

            connection.setRequestProperty(
                    "Content-Type",
                    "application/json"
            );

            connection.setRequestProperty(
                    "Accept",
                    "application/json"
            );

            if (body != null) {

                connection.setDoOutput(true);

                try (OutputStream output =
                             connection.getOutputStream()) {

                    output.write(
                            body.toString().getBytes(
                                    StandardCharsets.UTF_8
                            )
                    );
                }
            }

            int responseCode = connection.getResponseCode();

            InputStream stream;

            if (responseCode >= 200 && responseCode < 300) {
                stream = connection.getInputStream();
            } else {
                stream = connection.getErrorStream();
            }

            String response = readStream(stream);

            if (responseCode < 200 || responseCode >= 300) {

                throw new Exception(
                        "HTTP " + responseCode + ": " + response
                );
            }

            return response;

        } finally {

            if (connection != null) {
                connection.disconnect();
            }
        }
    }

    private String readStream(InputStream stream) throws Exception {

        if (stream == null) {
            return "";
        }

        StringBuilder result = new StringBuilder();

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(
                        stream,
                        StandardCharsets.UTF_8
                ))) {

            String line;

            while ((line = reader.readLine()) != null) {
                result.append(line);
            }
        }

        return result.toString();
    }

    private void displayDocuments(JSONArray documents) {

        documentsContainer.removeAllViews();

        if (documents.length() == 0) {

            addEmptyMessage(
                    documentsContainer,
                    "No uploaded medical documents."
            );

            return;
        }

        for (int i = 0; i < documents.length(); i++) {

            JSONObject document = documents.optJSONObject(i);

            if (document != null) {
                addDocumentCard(document);
            }
        }
    }

    private void addDocumentCard(JSONObject document) {

        String documentType =
                document.optString(
                        "document_type",
                        "Medical Document"
                );

        String fileName =
                document.optString(
                        "file_name",
                        "Unknown file"
                );

        String storagePath =
                document.optString("storage_path", "");

        String uploadedAt =
                document.optString(
                        "uploaded_at",
                        "Unknown date"
                );

        String extractedText =
                document.optString("extracted_text", "");

        String ocrStatus =
                document.optString("ocr_status", "pending");

        LinearLayout card = createCard();

        addText(card, documentType, 19, true);
        addText(card, "File: " + fileName, 14, false);
        addText(card, "Uploaded: " + uploadedAt, 12, false);
        addText(card, "OCR Status: " + ocrStatus, 13, true);

        if (!extractedText.trim().isEmpty()) {

            addText(card, "Extracted OCR Text", 15, true);

            TextView ocrText = createText(
                    extractedText,
                    14,
                    false
            );

            ocrText.setVisibility(View.GONE);
            card.addView(ocrText);

            Button toggleButton = new Button(this);
            toggleButton.setText("Show OCR Text");

            toggleButton.setOnClickListener(v -> {

                if (ocrText.getVisibility() == View.GONE) {

                    ocrText.setVisibility(View.VISIBLE);
                    toggleButton.setText("Hide OCR Text");

                } else {

                    ocrText.setVisibility(View.GONE);
                    toggleButton.setText("Show OCR Text");
                }
            });

            card.addView(toggleButton);

        } else {

            addText(
                    card,
                    "OCR text is not available.",
                    13,
                    false
            );
        }

        Button viewButton = new Button(this);
        viewButton.setText("View Original Document");

        viewButton.setOnClickListener(v -> {

            if (storagePath.trim().isEmpty()) {

                showToast("Storage path is missing.");
                return;
            }

            createSignedUrl(storagePath);
        });

        card.addView(viewButton);

        documentsContainer.addView(card);
    }

    private void createSignedUrl(String storagePath) {

        showToast("Preparing document...");

        executor.execute(() -> {

            try {

                String encodedPath = encodeStoragePath(storagePath);

                String endpoint =
                        SupabaseConfig.SUPABASE_URL
                                + "/storage/v1/object/sign/"
                                + encode(
                                SupabaseConfig.STORAGE_BUCKET
                        )
                                + "/"
                                + encodedPath;

                JSONObject requestBody = new JSONObject();
                requestBody.put("expiresIn", 3600);

                String response = sendRequest(
                        endpoint,
                        "POST",
                        requestBody
                );

                JSONObject result = new JSONObject(response);

                String signedUrl =
                        result.optString("signedURL", "");

                if (signedUrl.isEmpty()) {
                    signedUrl = result.optString("signedUrl", "");
                }

                if (signedUrl.isEmpty()) {
                    throw new Exception(
                            "Signed URL was not returned."
                    );
                }

                if (signedUrl.startsWith("/")) {

                    signedUrl =
                            SupabaseConfig.SUPABASE_URL + signedUrl;
                }

                String finalSignedUrl = signedUrl;

                runOnUiThread(
                        () -> openDocument(finalSignedUrl)
                );

            } catch (Exception e) {

                runOnUiThread(() ->
                        showToast(
                                "Unable to open document: "
                                        + e.getMessage()
                        )
                );
            }
        });
    }

    private String encodeStoragePath(String path) throws Exception {

        String[] parts = path.split("/");

        StringBuilder encoded = new StringBuilder();

        for (String part : parts) {

            if (encoded.length() > 0) {
                encoded.append("/");
            }

            encoded.append(encode(part));
        }

        return encoded.toString();
    }

    private void openDocument(String url) {

        try {

            Intent intent = new Intent(
                    Intent.ACTION_VIEW,
                    Uri.parse(url)
            );

            startActivity(
                    Intent.createChooser(
                            intent,
                            "Open Medical Document"
                    )
            );

        } catch (Exception e) {

            showToast(
                    "No application available to open this document."
            );
        }
    }

    private void displayHistory(JSONArray history) {

        historyContainer.removeAllViews();

        if (history.length() == 0) {

            addEmptyMessage(
                    historyContainer,
                    "No patient history available."
            );

            return;
        }

        for (int i = 0; i < history.length(); i++) {

            JSONObject event = history.optJSONObject(i);

            if (event != null) {
                addHistoryCard(event);
            }
        }
    }

    private void addHistoryCard(JSONObject event) {

        String title =
                event.optString("title", "Medical Event");

        String eventType =
                event.optString("event_type", "General");

        String description =
                event.optString("description", "");

        String eventDate =
                event.optString("event_date", "Unknown date");

        LinearLayout card = createCard();

        addText(card, title, 17, true);
        addText(card, "Type: " + eventType, 13, true);
        addText(card, "Date: " + eventDate, 12, false);

        if (!description.trim().isEmpty()) {
            addText(card, description, 14, false);
        }

        historyContainer.addView(card);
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

        TextView textView = new TextView(this);

        textView.setText(value);
        textView.setTextSize(size);
        textView.setTextColor(
                getResources().getColor(
                        android.R.color.black
                )
        );

        textView.setPadding(
                0,
                dp(5),
                0,
                dp(5)
        );

        if (bold) {
            textView.setTypeface(null, Typeface.BOLD);
        }

        return textView;
    }

    private void addText(
            LinearLayout parent,
            String value,
            int size,
            boolean bold
    ) {

        parent.addView(
                createText(value, size, bold)
        );
    }

    private void addEmptyMessage(
            LinearLayout parent,
            String message
    ) {

        TextView text = createText(
                message,
                14,
                false
        );

        text.setGravity(Gravity.CENTER);

        text.setPadding(
                dp(12),
                dp(24),
                dp(12),
                dp(24)
        );

        parent.addView(text);
    }

    private void showLoading(boolean loading) {

        medicalProgress.setVisibility(
                loading ? View.VISIBLE : View.GONE
        );

        btnRefreshMedical.setEnabled(!loading);
    }

    private void showStatus(String message) {
        txtMedicalStatus.setText(message);
    }

    private void showToast(String message) {

        Toast.makeText(
                this,
                message,
                Toast.LENGTH_LONG
        ).show();
    }

    private String encode(String value) {

        try {

            return URLEncoder.encode(
                    value,
                    "UTF-8"
            ).replace("+", "%20");

        } catch (Exception e) {

            return value;
        }
    }

    private int dp(int value) {

        return (int) (
                value * getResources()
                        .getDisplayMetrics()
                        .density
        );
    }

    @Override
    protected void onDestroy() {

        super.onDestroy();
        executor.shutdown();
    }
}
