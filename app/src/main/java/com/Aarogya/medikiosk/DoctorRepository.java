
package com.Aarogya.medikiosk;

import android.content.Context;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class DoctorRepository {

    private final Context context;

    public DoctorRepository(Context context) {
        this.context = context.getApplicationContext();
    }

    public List<Doctor> getAllDoctors() throws Exception {

        List<Doctor> doctors = new ArrayList<>();

        InputStream inputStream =
                context.getAssets().open("doctors.json");

        StringBuilder builder = new StringBuilder();

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(
                        inputStream,
                        StandardCharsets.UTF_8
                )
        )) {
            String line;

            while ((line = reader.readLine()) != null) {
                builder.append(line);
            }
        }

        JSONArray array = new JSONArray(builder.toString());

        for (int i = 0; i < array.length(); i++) {

            JSONObject object = array.getJSONObject(i);

            doctors.add(new Doctor(
                    object.getString("id"),
                    object.getString("name"),
                    object.getString("specialization"),
                    object.getString("hospital"),
                    object.getString("experience"),
                    object.getString("qualification"),
                    object.getString("email")
            ));
        }

        return doctors;
    }

    public Doctor findById(String doctorId) throws Exception {

        for (Doctor doctor : getAllDoctors()) {

            if (doctor.getId().equalsIgnoreCase(doctorId)) {
                return doctor;
            }
        }

        return null;
    }
}
