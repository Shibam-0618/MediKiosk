
package com.Aarogya.medikiosk;

import android.content.Context;
import android.content.SharedPreferences;

public class DoctorAuthManager {

    private static final String PREFS = "MediKioskDemoDoctor";
    private static final String KEY_DOCTOR_ID = "doctor_id";

    private final Context context;
    private final SharedPreferences preferences;

    public DoctorAuthManager(Context context) {
        this.context = context.getApplicationContext();

        preferences = this.context.getSharedPreferences(
                PREFS,
                Context.MODE_PRIVATE
        );
    }

    public Doctor authenticate(
            String doctorId,
            String password
    ) throws Exception {

        if (doctorId == null || password == null) {
            return null;
        }

        String expectedPassword;

        switch (doctorId.trim().toUpperCase()) {
            case "DOC001":
            case "DOC002":
            case "DOC003":
                expectedPassword = "Demo@123";
                break;

            default:
                return null;
        }

        if (!expectedPassword.equals(password)) {
            return null;
        }

        DoctorRepository repository =
                new DoctorRepository(context);

        return repository.findById(doctorId.trim());
    }

    public void saveLogin(String doctorId) {
        preferences.edit()
                .putString(KEY_DOCTOR_ID, doctorId)
                .apply();
    }

    public String getLoggedDoctorId() {
        return preferences.getString(KEY_DOCTOR_ID, null);
    }

    public void logout() {
        preferences.edit().clear().apply();
    }
}
