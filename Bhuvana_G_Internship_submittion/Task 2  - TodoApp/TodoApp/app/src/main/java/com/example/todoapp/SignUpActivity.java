package com.example.todoapp;

import android.os.Bundle;
import android.util.Patterns;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class SignUpActivity extends AppCompatActivity {

    private static final int MIN_PASSWORD_LENGTH = 6;

    private EditText editName;
    private EditText editEmail;
    private EditText editPassword;
    private DatabaseHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_signup);
        db = new DatabaseHelper(this);

        editName = findViewById(R.id.editName);
        editEmail = findViewById(R.id.editEmail);
        editPassword = findViewById(R.id.editPassword);
        Button buttonRegister = findViewById(R.id.buttonRegister);
        TextView linkLogin = findViewById(R.id.textGoLogin);

        buttonRegister.setOnClickListener(v -> attemptRegister());
        linkLogin.setOnClickListener(v -> finish());
    }

    private void attemptRegister() {
        String name = editName.getText().toString().trim();
        String email = editEmail.getText().toString().trim();
        String password = editPassword.getText().toString();

        editName.setError(null);
        editEmail.setError(null);
        editPassword.setError(null);

        if (name.isEmpty()) {
            editName.setError(getString(R.string.error_name_required));
            editName.requestFocus();
            return;
        }
        if (email.isEmpty() || !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            editEmail.setError(getString(R.string.error_email_invalid));
            editEmail.requestFocus();
            return;
        }
        if (password.length() < MIN_PASSWORD_LENGTH) {
            editPassword.setError(getString(R.string.error_password_short, MIN_PASSWORD_LENGTH));
            editPassword.requestFocus();
            return;
        }

        long id = db.registerUser(name, email, password);
        if (id == -1) {
            editEmail.setError(getString(R.string.error_email_taken));
            editEmail.requestFocus();
            return;
        }

        Toast.makeText(this, R.string.message_account_created, Toast.LENGTH_LONG).show();
        finish(); // back to the login screen
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        db.close();
    }
}
