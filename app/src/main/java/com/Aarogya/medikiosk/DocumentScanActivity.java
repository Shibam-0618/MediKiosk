
package com.Aarogya.medikiosk;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.database.Cursor;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.mlkit.vision.common.InputImage;
import com.google.mlkit.vision.text.TextRecognition;
import com.google.mlkit.vision.text.TextRecognizer;
import com.google.mlkit.vision.text.latin.TextRecognizerOptions;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.UUID;

import org.json.JSONArray;
import org.json.JSONObject;

public class DocumentScanActivity extends AppCompatActivity {

    private TextView selectedFileName;
    private LinearLayout selectedFileCard;
    private TextView processOcrButton;

    private String patientId;
    private String patientName;
    private String selectedDocumentType = "Prescription";
    private Uri selectedFileUri;

    private SupabaseAuthManager supabaseAuthManager;

    private boolean ocrFinished = false;
    private boolean uploadFinished = false;
    private boolean processing = false;

    private String latestOcrText = "";

    private String currentAccessToken = "";
    private String uploadedFileName = "";
    private String uploadedStoragePath = "";

    private boolean uploadSucceeded = false;
    private boolean ocrSucceeded = false;
    private boolean databaseSaveStarted = false;

    private final ActivityResultLauncher<String> filePickerLauncher =
            registerForActivityResult(
                    new ActivityResultContracts.GetContent(),
                    uri -> {
                        if (uri != null) {
                            selectedFileUri = uri;
                            showSelectedFile(getFileName(uri));

                            Toast.makeText(
                                    this,
                                    "Document selected successfully",
                                    Toast.LENGTH_SHORT
                            ).show();
                        }
                    }
            );

    private final ActivityResultLauncher<Void> cameraLauncher =
            registerForActivityResult(
                    new ActivityResultContracts.TakePicturePreview(),
                    bitmap -> {
                        if (bitmap != null) {
                            try {
                                selectedFileUri = saveBitmapToCache(bitmap);

                                showSelectedFile(
                                        "Camera_Document_"
                                                + new SimpleDateFormat(
                                                "yyyyMMdd_HHmmss",
                                                Locale.getDefault()
                                        ).format(new Date())
                                                + ".jpg"
                                );

                                Toast.makeText(
                                        this,
                                        "Photo captured successfully",
                                        Toast.LENGTH_SHORT
                                ).show();

                            } catch (Exception e) {
                                showToast("Could not save captured photo.");
                            }
                        }
                    }
            );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_document_scan);

        supabaseAuthManager = new SupabaseAuthManager(this);

        patientId = getIntent().getStringExtra("patient_id");
        patientName = getIntent().getStringExtra("patient_name");

        TextView backButton = findViewById(R.id.btnBackScan);
        TextView patientNameText = findViewById(R.id.txtDocumentPatientName);
        TextView patientIdText = findViewById(R.id.txtDocumentPatientId);

        TextView prescriptionButton = findViewById(R.id.btnTypePrescription);
        TextView laboratoryButton = findViewById(R.id.btnTypeLaboratory);
        TextView dischargeButton = findViewById(R.id.btnTypeDischarge);
        TextView investigationButton = findViewById(R.id.btnTypeInvestigation);

        TextView takePhotoButton = findViewById(R.id.btnTakePhoto);
        TextView uploadFileButton = findViewById(R.id.btnUploadFile);

        selectedFileCard = findViewById(R.id.selectedFileCard);
        selectedFileName = findViewById(R.id.txtSelectedFileName);
        processOcrButton = findViewById(R.id.btnProcessOcr);

        patientNameText.setText(
                patientName != null && !patientName.isEmpty()
                        ? patientName
                        : "Patient"
        );

        patientIdText.setText(
                patientId != null && !patientId.isEmpty()
                        ? "Patient ID: " + patientId
                        : "Patient ID: Not available"
        );

        backButton.setOnClickListener(v -> finish());

        prescriptionButton.setOnClickListener(v -> {
            selectedDocumentType = "Prescription";
            updateDocumentTypeButtons(
                    prescriptionButton,
                    laboratoryButton,
                    dischargeButton,
                    investigationButton
            );
        });

        laboratoryButton.setOnClickListener(v -> {
            selectedDocumentType = "Laboratory Report";
            updateDocumentTypeButtons(
                    laboratoryButton,
                    prescriptionButton,
                    dischargeButton,
                    investigationButton
            );
        });

        dischargeButton.setOnClickListener(v -> {
            selectedDocumentType = "Discharge Summary";
            updateDocumentTypeButtons(
                    dischargeButton,
                    prescriptionButton,
                    laboratoryButton,
                    investigationButton
            );
        });

        investigationButton.setOnClickListener(v -> {
            selectedDocumentType = "Scan / Investigation";
            updateDocumentTypeButtons(
                    investigationButton,
                    prescriptionButton,
                    laboratoryButton,
                    dischargeButton
            );
        });

        takePhotoButton.setOnClickListener(v ->
                cameraLauncher.launch(null)
        );

        uploadFileButton.setOnClickListener(v ->
                filePickerLauncher.launch("image/*")
        );

        processOcrButton.setOnClickListener(v -> {

            if (selectedFileUri == null) {
                showToast("Please select or capture a document first.");
                return;
            }

            if (patientId == null || patientId.trim().isEmpty()) {
                showToast("Patient ID is missing.");
                return;
            }

            if (processing) {
                showToast("Document is already processing.");
                return;
            }

            processing = true;
            ocrFinished = false;
            uploadFinished = false;
            uploadSucceeded = false;
            ocrSucceeded = false;
            databaseSaveStarted = false;

            latestOcrText = "";
            uploadedFileName = "";
            uploadedStoragePath = "";

            setProcessButtonEnabled(false);

            processOcrButton.setText("Processing OCR and Uploading...");

            processImageWithOcr(selectedFileUri);
            startUpload();
        });
    }

    // ==========================================
    // GOOGLE ML KIT OCR
    // ==========================================

    private void processImageWithOcr(Uri imageUri) {

        TextRecognizer recognizer =
                TextRecognition.getClient(
                        TextRecognizerOptions.DEFAULT_OPTIONS
                );

        try {
            InputImage image =
                    InputImage.fromFilePath(this, imageUri);

            recognizer.process(image)
                    .addOnSuccessListener(visionText -> {

                        recognizer.close();

                        String extractedText = visionText.getText();

                        if (extractedText == null
                                || extractedText.trim().isEmpty()) {

                            latestOcrText = "";
                            ocrSucceeded = false;

                            showToast(
                                    "No readable text found in document."
                            );

                        } else {

                            latestOcrText = extractedText.trim();
                            ocrSucceeded = true;

                            showOcrResult(latestOcrText);
                        }

                        ocrFinished = true;
                        checkProcessingComplete();
                    })
                    .addOnFailureListener(error -> {

                        recognizer.close();

                        ocrSucceeded = false;

                        showToast(
                                "OCR failed: " + error.getMessage()
                        );

                        ocrFinished = true;
                        checkProcessingComplete();
                    });

        } catch (Exception e) {

            recognizer.close();

            ocrSucceeded = false;

            showToast(
                    "Cannot process image: " + e.getMessage()
            );

            ocrFinished = true;
            checkProcessingComplete();
        }
    }

    // ==========================================
    // OCR RESULT DIALOG
    // ==========================================

    private void showOcrResult(String extractedText) {

        ScrollView scrollView = new ScrollView(this);

        TextView resultText = new TextView(this);

        int padding = (int) (16 * getResources()
                .getDisplayMetrics().density);

        resultText.setPadding(
                padding,
                padding,
                padding,
                padding
        );

        resultText.setTextSize(14);
        resultText.setTextColor(0xFF163B37);
        resultText.setTextIsSelectable(true);
        resultText.setText(extractedText);

        scrollView.addView(resultText);

        new AlertDialog.Builder(this)
                .setTitle("OCR Extraction Results")
                .setView(scrollView)
                .setPositiveButton(
                        "Close",
                        (dialog, which) -> dialog.dismiss()
                )
                .setNeutralButton(
                        "Copy Text",
                        (dialog, which) -> copyOcrText(extractedText)
                )
                .show();
    }

    private void copyOcrText(String text) {

        ClipboardManager clipboard =
                (ClipboardManager) getSystemService(CLIPBOARD_SERVICE);

        if (clipboard != null) {

            ClipData clip =
                    ClipData.newPlainText(
                            "MediKiosk OCR Results",
                            text
                    );

            clipboard.setPrimaryClip(clip);

            showToast("OCR text copied successfully.");
        }
    }

    // ==========================================
    // SUPABASE AUTHENTICATION
    // ==========================================

    private void startUpload() {

        supabaseAuthManager.signInAnonymously(
                new SupabaseAuthManager.AuthCallback() {

                    @Override
                    public void onSuccess(
                            String accessToken,
                            String userId
                    ) {

                        currentAccessToken = accessToken;

                        uploadFileToSupabase(
                                accessToken,
                                userId
                        );
                    }

                    @Override
                    public void onError(String error) {

                        showToast(
                                "Supabase authentication failed: " + error
                        );

                        uploadFinished = true;
                        checkProcessingComplete();
                    }
                }
        );
    }

    // ==========================================
    // UPLOAD DOCUMENT TO SUPABASE STORAGE
    // ==========================================

    private void uploadFileToSupabase(
            String accessToken,
            String userId
    ) {

        new Thread(() -> {

            HttpURLConnection connection = null;

            try {

                byte[] fileBytes = readUriBytes(selectedFileUri);

                if (fileBytes == null || fileBytes.length == 0) {
                    throw new IOException("Document is empty.");
                }

                String extension = getFileExtension(selectedFileUri);

                String safePatientId =
                        patientId.replaceAll("[^A-Za-z0-9]", "");

                String safeUserId =
                        userId.replaceAll("[^A-Za-z0-9-]", "");

                String timestamp =
                        new SimpleDateFormat(
                                "yyyyMMdd_HHmmss",
                                Locale.getDefault()
                        ).format(new Date());

                String uniqueId =
                        UUID.randomUUID().toString().substring(0, 8);

                String fileName =
                        selectedDocumentType
                                .replace(" ", "_")
                                .replace("/", "_")
                                + "_"
                                + timestamp
                                + "_"
                                + uniqueId
                                + "."
                                + extension;

                String storagePath =
                        safeUserId
                                + "/"
                                + safePatientId
                                + "/"
                                + fileName;

                String encodedPath = encodeStoragePath(storagePath);

                URL url = new URL(
                        SupabaseConfig.SUPABASE_URL
                                + "/storage/v1/object/"
                                + SupabaseConfig.STORAGE_BUCKET
                                + "/"
                                + encodedPath
                );

                connection = (HttpURLConnection) url.openConnection();

                connection.setRequestMethod("POST");
                connection.setConnectTimeout(20000);
                connection.setReadTimeout(30000);
                connection.setDoOutput(true);

                connection.setRequestProperty(
                        "Authorization",
                        "Bearer " + accessToken
                );

                connection.setRequestProperty(
                        "apikey",
                        SupabaseConfig.SUPABASE_PUBLISHABLE_KEY
                );

                connection.setRequestProperty(
                        "Content-Type",
                        getMimeType(extension)
                );

                connection.setRequestProperty("x-upsert", "false");

                try (OutputStream output = connection.getOutputStream()) {
                    output.write(fileBytes);
                    output.flush();
                }

                int responseCode = connection.getResponseCode();

                String response =
                        readConnectionResponse(connection, responseCode);

                if (responseCode >= 200 && responseCode < 300) {

                    uploadedFileName = fileName;
                    uploadedStoragePath = storagePath;
                    uploadSucceeded = true;

                    runOnUiThread(() -> {

                        showUploadedFile(fileName);

                        showToast("Document uploaded successfully.");
                    });

                } else {

                    uploadSucceeded = false;

                    runOnUiThread(() ->
                            showToast(
                                    "Upload failed (HTTP "
                                            + responseCode
                                            + "): "
                                            + response
                            )
                    );
                }

            } catch (Exception e) {

                uploadSucceeded = false;

                runOnUiThread(() ->
                        showToast("Upload error: " + e.getMessage())
                );

            } finally {

                if (connection != null) {
                    connection.disconnect();
                }

                runOnUiThread(() -> {

                    uploadFinished = true;
                    checkProcessingComplete();
                });
            }

        }).start();
    }

    // ==========================================
    // SAVE DATABASE RECORD AFTER OCR + UPLOAD
    // ==========================================

    private void checkProcessingComplete() {

        if (!ocrFinished || !uploadFinished) {
            return;
        }

        if (uploadSucceeded && !databaseSaveStarted) {

            databaseSaveStarted = true;

            saveDocumentMetadata();

            return;
        }

        if (databaseSaveStarted) {
            return;
        }

        finishProcessing();
    }

    private void saveDocumentMetadata() {

        new Thread(() -> {

            HttpURLConnection connection = null;

            try {

                JSONObject document = new JSONObject();

                document.put("patient_id", patientId);
                document.put(
                        "patient_name",
                        patientName == null ? "Patient" : patientName
                );

                document.put("document_type", selectedDocumentType);
                document.put("file_name", uploadedFileName);
                document.put("storage_path", uploadedStoragePath);
                document.put("extracted_text", latestOcrText);

                document.put(
                        "ocr_status",
                        ocrSucceeded ? "completed" : "failed"
                );

                URL url = new URL(
                        SupabaseConfig.SUPABASE_URL
                                + "/rest/v1/medical_documents"
                );

                connection = (HttpURLConnection) url.openConnection();

                connection.setRequestMethod("POST");
                connection.setConnectTimeout(20000);
                connection.setReadTimeout(30000);
                connection.setDoOutput(true);

                connection.setRequestProperty(
                        "Authorization",
                        "Bearer " + currentAccessToken
                );

                connection.setRequestProperty(
                        "apikey",
                        SupabaseConfig.SUPABASE_PUBLISHABLE_KEY
                );

                connection.setRequestProperty(
                        "Content-Type",
                        "application/json"
                );

                connection.setRequestProperty(
                        "Prefer",
                        "return=representation"
                );

                try (OutputStream output = connection.getOutputStream()) {
                    output.write(
                            document.toString().getBytes(StandardCharsets.UTF_8)
                    );
                    output.flush();
                }

                int responseCode = connection.getResponseCode();

                String response =
                        readConnectionResponse(connection, responseCode);

                if (responseCode >= 200 && responseCode < 300) {

                    String documentId = null;

                    try {

                        JSONArray array = new JSONArray(response);

                        if (array.length() > 0) {
                            documentId =
                                    array.getJSONObject(0).optString("id", null);
                        }

                    } catch (Exception ignored) {
                    }

                    savePatientHistory(documentId);

                } else {

                    runOnUiThread(() -> {

                        showToast(
                                "Database save failed (HTTP "
                                        + responseCode
                                        + "): "
                                        + response
                        );

                        finishProcessing();
                    });
                }

            } catch (Exception e) {

                runOnUiThread(() -> {

                    showToast(
                            "Database error: " + e.getMessage()
                    );

                    finishProcessing();
                });

            } finally {

                if (connection != null) {
                    connection.disconnect();
                }
            }

        }).start();
    }

    // ==========================================
    // SAVE PATIENT HISTORY EVENT
    // ==========================================

    private void savePatientHistory(String documentId) {

        new Thread(() -> {

            HttpURLConnection connection = null;

            try {

                JSONObject history = new JSONObject();

                history.put("patient_id", patientId);
                history.put("event_type", "document_upload");

                history.put(
                        "title",
                        selectedDocumentType + " uploaded"
                );

                history.put(
                        "description",
                        "File: " + uploadedFileName
                                + ". OCR status: "
                                + (ocrSucceeded ? "completed" : "failed")
                );

                history.put(
                        "event_date",
                        new SimpleDateFormat(
                                "yyyy-MM-dd'T'HH:mm:ssXXX",
                                Locale.US
                        ).format(new Date())
                );

                if (documentId != null && !documentId.isEmpty()) {
                    history.put("document_id", documentId);
                }

                URL url = new URL(
                        SupabaseConfig.SUPABASE_URL
                                + "/rest/v1/patient_history"
                );

                connection = (HttpURLConnection) url.openConnection();

                connection.setRequestMethod("POST");
                connection.setConnectTimeout(20000);
                connection.setReadTimeout(30000);
                connection.setDoOutput(true);

                connection.setRequestProperty(
                        "Authorization",
                        "Bearer " + currentAccessToken
                );

                connection.setRequestProperty(
                        "apikey",
                        SupabaseConfig.SUPABASE_PUBLISHABLE_KEY
                );

                connection.setRequestProperty(
                        "Content-Type",
                        "application/json"
                );

                connection.setRequestProperty(
                        "Prefer",
                        "return=minimal"
                );

                try (OutputStream output = connection.getOutputStream()) {
                    output.write(
                            history.toString().getBytes(StandardCharsets.UTF_8)
                    );
                    output.flush();
                }

                int responseCode = connection.getResponseCode();

                String response =
                        readConnectionResponse(connection, responseCode);

                if (responseCode >= 200 && responseCode < 300) {

                    runOnUiThread(() -> {

                        showToast(
                                "Document and patient history saved successfully."
                        );

                        finishProcessing();
                    });

                } else {

                    runOnUiThread(() -> {

                        showToast(
                                "Document saved, but history save failed (HTTP "
                                        + responseCode
                                        + "): "
                                        + response
                        );

                        finishProcessing();
                    });
                }

            } catch (Exception e) {

                runOnUiThread(() -> {

                    showToast(
                            "History save error: " + e.getMessage()
                    );

                    finishProcessing();
                });

            } finally {

                if (connection != null) {
                    connection.disconnect();
                }
            }

        }).start();
    }

    private void finishProcessing() {

        processing = false;

        setProcessButtonEnabled(true);

        processOcrButton.setText(
                "🔍 Process OCR & View Extracted Data"
        );
    }

    // ==========================================
    // READ URI BYTES
    // ==========================================

    private byte[] readUriBytes(Uri uri) throws IOException {

        try (
                InputStream input =
                        getContentResolver().openInputStream(uri);

                ByteArrayOutputStream output =
                        new ByteArrayOutputStream()
        ) {

            if (input == null) {
                throw new IOException(
                        "Cannot open selected document."
                );
            }

            byte[] buffer = new byte[8192];

            int bytesRead;

            while ((bytesRead = input.read(buffer)) != -1) {
                output.write(buffer, 0, bytesRead);
            }

            return output.toByteArray();
        }
    }

    // ==========================================
    // SAVE CAMERA IMAGE
    // ==========================================

    private Uri saveBitmapToCache(Bitmap bitmap) throws IOException {

        String fileName =
                "camera_document_"
                        + System.currentTimeMillis()
                        + ".jpg";

        java.io.File file =
                new java.io.File(getCacheDir(), fileName);

        try (
                java.io.FileOutputStream output =
                        new java.io.FileOutputStream(file)
        ) {

            bitmap.compress(
                    Bitmap.CompressFormat.JPEG,
                    95,
                    output
            );

            output.flush();
        }

        return Uri.fromFile(file);
    }

    // ==========================================
    // GET FILE EXTENSION
    // ==========================================

    private String getFileExtension(Uri uri) {

        String mimeType = getContentResolver().getType(uri);

        if (mimeType != null) {

            if (mimeType.equals("image/png")) {
                return "png";
            }

            if (mimeType.equals("image/webp")) {
                return "webp";
            }

            if (mimeType.equals("image/jpeg")
                    || mimeType.equals("image/jpg")) {
                return "jpg";
            }
        }

        String fileName = getFileName(uri);

        int dot = fileName.lastIndexOf(".");

        if (dot >= 0 && dot < fileName.length() - 1) {
            return fileName.substring(dot + 1)
                    .toLowerCase(Locale.ROOT);
        }

        return "jpg";
    }

    // ==========================================
    // MIME TYPE
    // ==========================================

    private String getMimeType(String extension) {

        if ("png".equalsIgnoreCase(extension)) {
            return "image/png";
        }

        if ("webp".equalsIgnoreCase(extension)) {
            return "image/webp";
        }

        return "image/jpeg";
    }

    // ==========================================
    // ENCODE STORAGE PATH
    // ==========================================

    private String encodeStoragePath(String path) throws Exception {

        String[] parts = path.split("/");

        StringBuilder result = new StringBuilder();

        for (int i = 0; i < parts.length; i++) {

            if (i > 0) {
                result.append("/");
            }

            result.append(
                    URLEncoder.encode(parts[i], "UTF-8")
                            .replace("+", "%20")
            );
        }

        return result.toString();
    }

    // ==========================================
    // READ SUPABASE RESPONSE
    // ==========================================

    private String readConnectionResponse(
            HttpURLConnection connection,
            int responseCode
    ) {

        try {

            InputStream inputStream =
                    responseCode >= 200 && responseCode < 300
                            ? connection.getInputStream()
                            : connection.getErrorStream();

            if (inputStream == null) {
                return "No response from Supabase.";
            }

            StringBuilder result = new StringBuilder();

            try (
                    java.io.BufferedReader reader =
                            new java.io.BufferedReader(
                                    new java.io.InputStreamReader(
                                            inputStream,
                                            StandardCharsets.UTF_8
                                    )
                            )
            ) {

                String line;

                while ((line = reader.readLine()) != null) {
                    result.append(line);
                }
            }

            return result.toString();

        } catch (Exception e) {

            return e.getMessage() != null
                    ? e.getMessage()
                    : "Unknown server response.";
        }
    }

    // ==========================================
    // SHOW SELECTED FILE
    // ==========================================

    private void showSelectedFile(String fileName) {

        selectedFileCard.setVisibility(LinearLayout.VISIBLE);
        selectedFileName.setText(fileName);
    }

    // ==========================================
    // SHOW UPLOADED FILE
    // ==========================================

    private void showUploadedFile(String fileName) {

        LinearLayout uploadedFilesContainer =
                findViewById(R.id.uploadedFilesContainer);

        TextView noUploadedFiles =
                findViewById(R.id.txtNoUploadedFiles);

        if (noUploadedFiles != null) {
            noUploadedFiles.setVisibility(TextView.GONE);
        }

        if (uploadedFilesContainer == null) {
            return;
        }

        TextView uploadedFile = new TextView(this);

        uploadedFile.setText(
                "✓  "
                        + selectedDocumentType
                        + "\n"
                        + fileName
        );

        uploadedFile.setTextColor(0xFF163B37);
        uploadedFile.setTextSize(14);

        uploadedFile.setPadding(
                18,
                18,
                18,
                18
        );

        uploadedFile.setBackgroundResource(
                R.drawable.bg_document_option
        );

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        params.setMargins(0, 0, 0, 12);

        uploadedFile.setLayoutParams(params);

        uploadedFilesContainer.addView(uploadedFile);
    }

    // ==========================================
    // BUTTON STATE
    // ==========================================

    private void setProcessButtonEnabled(boolean enabled) {

        processOcrButton.setEnabled(enabled);

        processOcrButton.setAlpha(
                enabled ? 1.0f : 0.5f
        );
    }

    // ==========================================
    // UPDATE DOCUMENT TYPE BUTTONS
    // ==========================================

    private void updateDocumentTypeButtons(
            TextView selected,
            TextView... others
    ) {

        selected.setBackgroundResource(
                R.drawable.bg_primary_button
        );

        selected.setTextColor(0xFFFFFFFF);

        for (TextView button : others) {

            button.setBackgroundResource(
                    R.drawable.bg_document_option
            );

            button.setTextColor(0xFF00695C);
        }
    }

    // ==========================================
    // GET FILE NAME
    // ==========================================

    private String getFileName(Uri uri) {

        String result = null;

        if ("content".equals(uri.getScheme())) {

            try (
                    Cursor cursor =
                            getContentResolver().query(
                                    uri,
                                    null,
                                    null,
                                    null,
                                    null
                            )
            ) {

                if (cursor != null && cursor.moveToFirst()) {

                    int nameIndex =
                            cursor.getColumnIndex(
                                    MediaStore.Images.Media.DISPLAY_NAME
                            );

                    if (nameIndex >= 0) {
                        result = cursor.getString(nameIndex);
                    }
                }

            } catch (Exception ignored) {
            }
        }

        if (result == null) {
            result = uri.getLastPathSegment();
        }

        if (result == null || result.isEmpty()) {
            result = "Selected document";
        }

        return result;
    }

    // ==========================================
    // TOAST
    // ==========================================

    private void showToast(String message) {

        runOnUiThread(() -> {

            Toast.makeText(
                    DocumentScanActivity.this,
                    message,
                    Toast.LENGTH_LONG
            ).show();
        });
    }
}
