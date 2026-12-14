package com.example.quizapp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

/** Launcher screen: title and a Start button. */
public class WelcomeActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_welcome);

        TextView textInfo = findViewById(R.id.textInfo);
        textInfo.setText(getString(R.string.welcome_info, QuestionBank.QUIZ_LENGTH));

        Button buttonStart = findViewById(R.id.buttonStart);
        buttonStart.setOnClickListener(v ->
                startActivity(new Intent(this, QuizActivity.class)));
    }
}
