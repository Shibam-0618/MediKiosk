package com.Aarogya.medikiosk;

import android.content.Context;
import android.widget.Toast;

import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class PatientRepository {

    private final FirebaseFirestore db;
    private final Context context;

    public PatientRepository(Context context) {
        this.context = context;
        db = FirebaseFirestore.getInstance();
    }

    public void savePatient(
            String patientId,
            String name,
            String age,
            String gender,
            String phone,
            String abha,
            boolean consentGiven
    ) {

        Map<String, Object> patient = new HashMap<>();

        patient.put("patientId", patientId);
        patient.put("name", name);
        patient.put("age", age);
        patient.put("gender", gender);
        patient.put("phone", phone);
        patient.put("abha", abha);
        patient.put("consentGiven", consentGiven);
        patient.put(
                "createdAt",
                System.currentTimeMillis()
        );

        db.collection("patients")
                .document(patientId)
                .set(patient)
                .addOnSuccessListener(unused -> {

                    Toast.makeText(
                            context,
                            "Patient saved successfully ✓",
                            Toast.LENGTH_SHORT
                    ).show();

                })
                .addOnFailureListener(e -> {

                    Toast.makeText(
                            context,
                            "Failed to save patient: "
                                    + e.getMessage(),
                            Toast.LENGTH_LONG
                    ).show();

                });
    }
}