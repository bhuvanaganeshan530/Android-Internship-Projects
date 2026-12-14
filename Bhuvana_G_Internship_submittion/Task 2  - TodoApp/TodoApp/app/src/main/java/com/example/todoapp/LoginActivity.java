package com.example.todoapp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

/** Launcher screen. Skips straight to the task list if a session already exists. */
public class LoginActivity extends AppCompatActivity {

    private EditText editEmail;
    private EditText editPassword;
    private DatabaseHelper db;
    private SessionManager session;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        session = new SessionManager(this);
        if (session.isLoggedIn()) {
            openTaskList();
            return;
        }

        setContentView(R.layout.activity_login);
        db = new DatabaseHelper(this);

        editEmail = findViewById(R.id.editEmail);
        editPassword = findViewById(R.id.editPassword);
        Button buttonLogin = findViewById(R.id.buttonLogin);
        TextView linkSignUp = findViewById(R.id.textGoSignUp);

        buttonLogin.setOnClickListener(v -> attemptLogin());
        linkSignUp.setOnClickListener(v ->
                startActivity(new Intent(this, SignUpActivity.class)));
    }

    private void attemptLogin() {
        String email = editEmail.getText().toString().trim();
        String password = editPassword.getText().toString();

        editEmail.setError(null);
        editPassword.setError(null);

        if (email.isEmpty()) {
            editEmail.setError(getString(R.string.error_email_required));
            editEmail.requestFocus();
            return;
        }
        if (password.isEmpty()) {
            editPassword.setError(getString(R.string.error_password_required));
            editPassword.requestFocus();
            return;
        }

        User user = db.authenticate(email, password);
        if (user == null) {
            // One generic message, so the screen doesn't reveal which emails are registered
            Toast.makeText(this, R.string.error_login_failed, Toast.LENGTH_SHORT).show();
            return;
        }

        session.login(user);
        openTaskList();
    }

    private void openTaskList() {
        startActivity(new Intent(this, MainActivity.class));
        finish();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (db != null) {
            db.close();
        }
    }
}
