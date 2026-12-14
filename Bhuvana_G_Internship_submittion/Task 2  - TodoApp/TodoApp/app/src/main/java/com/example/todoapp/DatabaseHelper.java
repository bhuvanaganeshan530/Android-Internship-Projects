package com.example.todoapp;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

/**
 * SQLite storage for users and their tasks.
 *
 * users(_id, name, email UNIQUE, password_hash, salt)
 * tasks(_id, user_id -> users._id, title, notes, completed, created_at)
 *
 * Every task query includes user_id, so one account can never read or change another's tasks.
 */
public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "todo.db";
    private static final int DB_VERSION = 1;

    private static final String T_USERS = "users";
    private static final String T_TASKS = "tasks";

    public DatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        // Needed so the FOREIGN KEY below is actually enforced (and tasks cascade on user delete)
        db.setForeignKeyConstraintsEnabled(true);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + T_USERS + " ("
                + "_id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "name TEXT NOT NULL, "
                + "email TEXT NOT NULL UNIQUE, "
                + "password_hash TEXT NOT NULL, "
                + "salt TEXT NOT NULL)");

        db.execSQL("CREATE TABLE " + T_TASKS + " ("
                + "_id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "user_id INTEGER NOT NULL, "
                + "title TEXT NOT NULL, "
                + "notes TEXT, "
                + "completed INTEGER NOT NULL DEFAULT 0, "
                + "created_at INTEGER NOT NULL, "
                + "FOREIGN KEY (user_id) REFERENCES " + T_USERS + "(_id) ON DELETE CASCADE)");

        db.execSQL("CREATE INDEX idx_tasks_user ON " + T_TASKS + "(user_id)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Version 1 only. Add migrations here when the schema changes.
    }

    // ------------------------------------------------------------------ users

    /** Emails are compared case-insensitively, so they are always stored trimmed and lower-case. */
    public static String normalizeEmail(String email) {
        return email.trim().toLowerCase(java.util.Locale.ROOT);
    }

    public boolean emailExists(String email) {
        SQLiteDatabase db = getReadableDatabase();
        try (Cursor c = db.query(T_USERS, new String[]{"_id"}, "email = ?",
                new String[]{normalizeEmail(email)}, null, null, null)) {
            return c.moveToFirst();
        }
    }

    /**
     * Creates an account. The password is salted and hashed before it is stored.
     *
     * @return the new user id, or -1 if the email is already registered
     */
    public long registerUser(String name, String email, String password) {
        if (emailExists(email)) {
            return -1;
        }
        String salt = PasswordUtils.generateSalt();
        ContentValues values = new ContentValues();
        values.put("name", name.trim());
        values.put("email", normalizeEmail(email));
        values.put("salt", salt);
        values.put("password_hash", PasswordUtils.hash(password, salt));
        return getWritableDatabase().insert(T_USERS, null, values);
    }

    /** @return the user if the email and password match, otherwise null */
    public User authenticate(String email, String password) {
        SQLiteDatabase db = getReadableDatabase();
        try (Cursor c = db.query(T_USERS,
                new String[]{"_id", "name", "password_hash", "salt"},
                "email = ?", new String[]{normalizeEmail(email)}, null, null, null)) {
            if (!c.moveToFirst()) {
                return null;
            }
            String storedHash = c.getString(c.getColumnIndexOrThrow("password_hash"));
            String salt = c.getString(c.getColumnIndexOrThrow("salt"));
            if (PasswordUtils.verify(password, salt, storedHash)) {
                return new User(c.getLong(c.getColumnIndexOrThrow("_id")),
                        c.getString(c.getColumnIndexOrThrow("name")));
            }
            return null;
        }
    }

    // ------------------------------------------------------------------ tasks

    /** Adds a task for the given user. Notes are optional (may be empty). */
    public long addTask(long userId, String title, String notes) {
        ContentValues values = new ContentValues();
        values.put("user_id", userId);
        values.put("title", title.trim());
        values.put("notes", notes == null ? "" : notes.trim());
        values.put("completed", 0);
        values.put("created_at", System.currentTimeMillis());
        return getWritableDatabase().insert(T_TASKS, null, values);
    }

    /** All tasks of one user: open tasks first (newest first), then completed ones. */
    public List<Task> getTasks(long userId) {
        List<Task> tasks = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        try (Cursor c = db.query(T_TASKS,
                new String[]{"_id", "title", "notes", "completed", "created_at"},
                "user_id = ?", new String[]{String.valueOf(userId)},
                null, null, "completed ASC, created_at DESC, _id DESC")) {
            while (c.moveToNext()) {
                tasks.add(new Task(
                        c.getLong(c.getColumnIndexOrThrow("_id")),
                        c.getString(c.getColumnIndexOrThrow("title")),
                        c.getString(c.getColumnIndexOrThrow("notes")),
                        c.getInt(c.getColumnIndexOrThrow("completed")) == 1,
                        c.getLong(c.getColumnIndexOrThrow("created_at"))));
            }
        }
        return tasks;
    }

    public void setTaskCompleted(long userId, long taskId, boolean completed) {
        ContentValues values = new ContentValues();
        values.put("completed", completed ? 1 : 0);
        getWritableDatabase().update(T_TASKS, values, "_id = ? AND user_id = ?",
                new String[]{String.valueOf(taskId), String.valueOf(userId)});
    }

    public void deleteTask(long userId, long taskId) {
        getWritableDatabase().delete(T_TASKS, "_id = ? AND user_id = ?",
                new String[]{String.valueOf(taskId), String.valueOf(userId)});
    }
}
