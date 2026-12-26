
package com.Aarogya.medikiosk;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Base64;
import android.os.Handler;
import android.os.Looper;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

public class SupabaseAuthManager {

    private static final String PREF_NAME =
            "MediKioskSupabaseAuth";

    private static final String KEY_ACCESS_TOKEN =
            "access_token";

    private static final String KEY_REFRESH_TOKEN =
            "refresh_token";

    private static final String KEY_USER_ID =
            "user_id";

    private static final long TOKEN_BUFFER_SECONDS = 120;

    private final Context context;
    private final Handler mainHandler;

    public SupabaseAuthManager(Context context) {

        this.context = context.getApplicationContext();
        this.mainHandler = new Handler(Looper.getMainLooper());
    }

    // ==========================================
    // GET SAVED ACCESS TOKEN
    // ==========================================

    public String getAccessToken() {

        return getPreferences().getString(
                KEY_ACCESS_TOKEN,
                null
        );
    }

    // ==========================================
    // GET SAVED USER ID
    // ==========================================

    public String getUserId() {

        return getPreferences().getString(
                KEY_USER_ID,
                null
        );
    }

    // ==========================================
    // GET SAVED REFRESH TOKEN
    // ==========================================

    private String getRefreshToken() {

        return getPreferences().getString(
                KEY_REFRESH_TOKEN,
                null
        );
    }

    private SharedPreferences getPreferences() {

        return context.getSharedPreferences(
                PREF_NAME,
                Context.MODE_PRIVATE
        );
    }

    // ==========================================
    // AUTHENTICATION ENTRY POINT
    // ==========================================

    public void signInAnonymously(AuthCallback callback) {

        new Thread(() -> {

            try {

                String accessToken = getAccessToken();
                String refreshToken = getRefreshToken();
                String userId = getUserId();

                // Reuse valid saved session.
                if (accessToken != null
                        && !accessToken.isEmpty()
                        && userId != null
                        && !userId.isEmpty()
                        && isTokenValid(accessToken)) {

                    postSuccess(
                            callback,
                            accessToken,
                            userId
                    );

                    return;
                }

                // Refresh expired access token.
                if (refreshToken != null
                        && !refreshToken.isEmpty()) {

                    try {

                        JSONObject refreshed =
                                refreshSession(refreshToken);

                        String newAccessToken =
                                refreshed.optString(
                                        "access_token",
                                        ""
                                );

                        String newRefreshToken =
                                refreshed.optString(
                                        "refresh_token",
                                        refreshToken
                                );

                        if (!newAccessToken.isEmpty()
                                && userId != null
                                && !userId.isEmpty()) {

                            saveSession(
                                    newAccessToken,
                                    newRefreshToken,
                                    userId
                            );

                            postSuccess(
                                    callback,
                                    newAccessToken,
                                    userId
                            );

                            return;
                        }

                    } catch (Exception ignored) {

                        // Refresh failed.
                        // Start a fresh anonymous session.
                    }
                }

                clearSession();

                // Create fresh anonymous session.
                JSONObject response =
                        createAnonymousSession();

                String newAccessToken =
                        response.optString(
                                "access_token",
                                ""
                        );

                String newRefreshToken =
                        response.optString(
                                "refresh_token",
                                ""
                        );

                JSONObject user =
                        response.optJSONObject("user");

                String newUserId = "";

                if (user != null) {

                    newUserId = user.optString(
                            "id",
                            ""
                    );
                }

                if (newAccessToken.isEmpty()
                        || newUserId.isEmpty()) {

                    throw new Exception(
                            "Invalid anonymous session response."
                    );
                }

                saveSession(
                        newAccessToken,
                        newRefreshToken,
                        newUserId
                );

                postSuccess(
                        callback,
                        newAccessToken,
                        newUserId
                );

            } catch (Exception e) {

                postError(
                        callback,
                        "Supabase authentication failed: "
                                + safeMessage(e)
                );
            }

        }).start();
    }

    // ==========================================
    // CREATE ANONYMOUS SESSION
    // ==========================================

    private JSONObject createAnonymousSession()
            throws Exception {

        HttpURLConnection connection = null;

        try {

            URL url = new URL(
                    SupabaseConfig.SUPABASE_URL
                            + "/auth/v1/signup"
            );

            connection =
                    (HttpURLConnection) url.openConnection();

            connection.setRequestMethod("POST");

            connection.setConnectTimeout(15000);
            connection.setReadTimeout(15000);

            connection.setRequestProperty(
                    "apikey",
                    SupabaseConfig.SUPABASE_PUBLISHABLE_KEY
            );

            connection.setRequestProperty(
                    "Content-Type",
                    "application/json"
            );

            connection.setRequestProperty(
                    "Accept",
                    "application/json"
            );

            connection.setDoOutput(true);

            try (OutputStream output =
                         connection.getOutputStream()) {

                output.write(
                        "{}".getBytes(StandardCharsets.UTF_8)
                );
            }

            int code = connection.getResponseCode();

            String body = readResponse(connection, code);

            if (code < 200 || code >= 300) {

                throw new Exception(
                        "Anonymous signup HTTP "
                                + code
                                + ": "
                                + body
                );
            }

            return new JSONObject(body);

        } finally {

            if (connection != null) {
                connection.disconnect();
            }
        }
    }

    // ==========================================
    // REFRESH ACCESS TOKEN
    // ==========================================

    private JSONObject refreshSession(String refreshToken)
            throws Exception {

        HttpURLConnection connection = null;

        try {

            URL url = new URL(
                    SupabaseConfig.SUPABASE_URL
                            + "/auth/v1/token?grant_type=refresh_token"
            );

            connection =
                    (HttpURLConnection) url.openConnection();

            connection.setRequestMethod("POST");

            connection.setConnectTimeout(15000);
            connection.setReadTimeout(15000);

            connection.setRequestProperty(
                    "apikey",
                    SupabaseConfig.SUPABASE_PUBLISHABLE_KEY
            );

            connection.setRequestProperty(
                    "Content-Type",
                    "application/json"
            );

            connection.setRequestProperty(
                    "Accept",
                    "application/json"
            );

            connection.setDoOutput(true);

            JSONObject request = new JSONObject();

            request.put(
                    "refresh_token",
                    refreshToken
            );

            try (OutputStream output =
                         connection.getOutputStream()) {

                output.write(
                        request.toString().getBytes(
                                StandardCharsets.UTF_8
                        )
                );
            }

            int code = connection.getResponseCode();

            String body = readResponse(connection, code);

            if (code < 200 || code >= 300) {

                throw new Exception(
                        "Token refresh HTTP "
                                + code
                                + ": "
                                + body
                );
            }

            return new JSONObject(body);

        } finally {

            if (connection != null) {
                connection.disconnect();
            }
        }
    }

    // ==========================================
    // CHECK JWT EXPIRATION
    // ==========================================

    private boolean isTokenValid(String token) {

        try {

            String[] parts = token.split("\\.");

            if (parts.length != 3) {
                return false;
            }

            byte[] decoded = Base64.decode(
                    parts[1],
                    Base64.URL_SAFE | Base64.NO_WRAP
            );

            JSONObject payload = new JSONObject(
                    new String(
                            decoded,
                            StandardCharsets.UTF_8
                    )
            );

            long expiry = payload.optLong("exp", 0);

            long currentTime =
                    System.currentTimeMillis() / 1000;

            return expiry > currentTime + TOKEN_BUFFER_SECONDS;

        } catch (Exception e) {

            return false;
        }
    }

    // ==========================================
    // SAVE SESSION
    // ==========================================

    private void saveSession(
            String accessToken,
            String refreshToken,
            String userId
    ) {

        getPreferences().edit()
                .putString(KEY_ACCESS_TOKEN, accessToken)
                .putString(KEY_REFRESH_TOKEN, refreshToken)
                .putString(KEY_USER_ID, userId)
                .apply();
    }

    // ==========================================
    // CLEAR INVALID SESSION
    // ==========================================

    private void clearSession() {

        getPreferences().edit()
                .remove(KEY_ACCESS_TOKEN)
                .remove(KEY_REFRESH_TOKEN)
                .remove(KEY_USER_ID)
                .apply();
    }

    // ==========================================
    // READ HTTP RESPONSE
    // ==========================================

    private String readResponse(
            HttpURLConnection connection,
            int code
    ) throws Exception {

        InputStream stream;

        if (code >= 200 && code < 300) {

            stream = connection.getInputStream();

        } else {

            stream = connection.getErrorStream();
        }

        if (stream == null) {
            return "No response from Supabase.";
        }

        StringBuilder result = new StringBuilder();

        try (BufferedReader reader =
                     new BufferedReader(
                             new InputStreamReader(
                                     stream,
                                     StandardCharsets.UTF_8
                             )
                     )) {

            String line;

            while ((line = reader.readLine()) != null) {
                result.append(line);
            }
        }

        return result.toString();
    }

    // ==========================================
    // SAFE ERROR MESSAGE
    // ==========================================

    private String safeMessage(Exception e) {

        if (e.getMessage() == null) {
            return "Unknown error.";
        }

        return e.getMessage();
    }

    // ==========================================
    // CALLBACK SUCCESS
    // ==========================================

    private void postSuccess(
            AuthCallback callback,
            String accessToken,
            String userId
    ) {

        mainHandler.post(() ->
                callback.onSuccess(
                        accessToken,
                        userId
                )
        );
    }

    // ==========================================
    // CALLBACK ERROR
    // ==========================================

    private void postError(
            AuthCallback callback,
            String error
    ) {

        mainHandler.post(() ->
                callback.onError(error)
        );
    }

    // ==========================================
    // CALLBACK INTERFACE
    // ==========================================

    public interface AuthCallback {

        void onSuccess(
                String accessToken,
                String userId
        );

        void onError(String error);
    }
}
