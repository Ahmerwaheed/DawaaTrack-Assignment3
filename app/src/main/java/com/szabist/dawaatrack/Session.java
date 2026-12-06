package com.szabist.dawaatrack;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Base64;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Locale;

/**
 * Local session / account store backed by SharedPreferences.
 * The password is stored as a salted SHA-256 hash, never in plain text.
 */
public class Session {

    public static final String DEFAULT_NAME = "Ahmer";
    public static final String DEFAULT_EMAIL = "ahmerwaheed0@gmail.com";

    private static final String PREFS_NAME = "dawaatrack_session";
    private static final String KEY_NAME = "name";
    private static final String KEY_EMAIL = "email";
    private static final String KEY_SALT = "salt";
    private static final String KEY_PASSWORD_HASH = "password_hash";
    private static final String KEY_LOGGED_IN = "logged_in";

    private final SharedPreferences prefs;

    public Session(Context context) {
        prefs = context.getApplicationContext()
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    /** True once an account has been registered on this device. */
    public boolean hasUser() {
        return prefs.contains(KEY_PASSWORD_HASH);
    }

    public void saveUser(String name, String email, String password) {
        String salt = newSalt();
        prefs.edit()
                .putString(KEY_NAME, name.trim())
                .putString(KEY_EMAIL, email.trim().toLowerCase(Locale.ROOT))
                .putString(KEY_SALT, salt)
                .putString(KEY_PASSWORD_HASH, hash(salt, password))
                .putBoolean(KEY_LOGGED_IN, false)
                .apply();
    }

    public void updatePassword(String newPassword) {
        String salt = newSalt();
        prefs.edit()
                .putString(KEY_SALT, salt)
                .putString(KEY_PASSWORD_HASH, hash(salt, newPassword))
                .apply();
    }

    /** Accepts the registered email or full name (case-insensitive) plus the password. */
    public boolean matchesCredentials(String identifier, String password) {
        if (!hasUser()) {
            return false;
        }
        String id = identifier.trim();
        boolean idMatches = id.equalsIgnoreCase(getEmail()) || id.equalsIgnoreCase(getName());
        if (!idMatches) {
            return false;
        }
        String salt = prefs.getString(KEY_SALT, "");
        String expected = prefs.getString(KEY_PASSWORD_HASH, "");
        return MessageDigest.isEqual(
                expected.getBytes(StandardCharsets.UTF_8),
                hash(salt, password).getBytes(StandardCharsets.UTF_8));
    }

    public String getName() {
        return prefs.getString(KEY_NAME, DEFAULT_NAME);
    }

    public String getFirstName() {
        String name = getName().trim();
        if (name.isEmpty()) {
            return DEFAULT_NAME;
        }
        int space = name.indexOf(' ');
        return space > 0 ? name.substring(0, space) : name;
    }

    public String getEmail() {
        return prefs.getString(KEY_EMAIL, DEFAULT_EMAIL);
    }

    public boolean isLoggedIn() {
        return prefs.getBoolean(KEY_LOGGED_IN, false);
    }

    /** Only flips the flag; saved credentials are never wiped. */
    public void setLoggedIn(boolean loggedIn) {
        prefs.edit().putBoolean(KEY_LOGGED_IN, loggedIn).apply();
    }

    private static String newSalt() {
        byte[] salt = new byte[16];
        new SecureRandom().nextBytes(salt);
        return Base64.encodeToString(salt, Base64.NO_WRAP);
    }

    private static String hash(String salt, String password) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            digest.update(salt.getBytes(StandardCharsets.UTF_8));
            byte[] bytes = digest.digest(password.getBytes(StandardCharsets.UTF_8));
            StringBuilder builder = new StringBuilder(bytes.length * 2);
            for (byte b : bytes) {
                builder.append(String.format(Locale.ROOT, "%02x", b));
            }
            return builder.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 is not available", e);
        }
    }
}
