package com.Aarogya.medikiosk;

import android.content.Context;
import android.content.SharedPreferences;

public class PatientIdGenerator {

    private static final String PREF_NAME = "MediKioskPatientIds";
    private static final String KEY_NUMBER = "patient_number";
    private static final String KEY_PREFIX = "patient_prefix";

    private static final int START_NUMBER = 11111;
    private static final int MAX_NUMBER = 99999;

    public static String generate(Context context) {

        SharedPreferences preferences = context.getSharedPreferences(
                PREF_NAME,
                Context.MODE_PRIVATE
        );

        int number = preferences.getInt(KEY_NUMBER, START_NUMBER);
        String prefix = preferences.getString(KEY_PREFIX, "A");

        String patientId = prefix + number;

        // Prepare the next ID
        if (number < MAX_NUMBER) {

            number++;

        } else {

            number = START_NUMBER;
            prefix = nextPrefix(prefix);
        }

        preferences.edit()
                .putInt(KEY_NUMBER, number)
                .putString(KEY_PREFIX, prefix)
                .apply();

        return patientId;
    }

    private static String nextPrefix(String prefix) {

        char[] chars = prefix.toCharArray();

        int position = chars.length - 1;

        while (position >= 0 && chars[position] == 'Z') {
            chars[position] = 'A';
            position--;
        }

        if (position < 0) {

            char[] newChars = new char[chars.length + 1];

            for (int i = 0; i < newChars.length; i++) {
                newChars[i] = 'A';
            }

            return new String(newChars);
        }

        chars[position]++;

        return new String(chars);
    }
}