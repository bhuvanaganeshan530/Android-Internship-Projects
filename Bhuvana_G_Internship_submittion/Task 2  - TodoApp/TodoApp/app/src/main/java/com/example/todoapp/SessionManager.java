package com.example.todoapp;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * Remembers who is logged in, so the app opens straight to the task list next time.
 * Only the user id and name are kept; the password is never stored here.
 */
public class SessionManager {

    private static final String PREFS = "session";
    private static final String KEY_USER_ID = "user_id";
    private static final String KEY_USER_NAME = "user_name";

    private final SharedPreferences prefs;

    public SessionManager(Context context) {
        prefs = context.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    public void login(User user) {
        prefs.edit()
                .putLong(KEY_USER_ID, user.id)
                .putString(KEY_USER_NAME, user.name)
                .apply();
    }

    public boolean isLoggedIn() {
        return prefs.getLong(KEY_USER_ID, -1) != -1;
    }

    public long getUserId() {
        return prefs.getLong(KEY_USER_ID, -1);
    }

    public String getUserName() {
        return prefs.getString(KEY_USER_NAME, "");
    }

    /** Clears the session completely. */
    public void logout() {
        prefs.edit().clear().apply();
    }
}
