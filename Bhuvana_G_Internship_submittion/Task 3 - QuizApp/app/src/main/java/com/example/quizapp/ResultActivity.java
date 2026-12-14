package com.example.quizapp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

/** Final screen: total score, correct, incorrect, and a Restart Quiz button. */
public class ResultActivity extends AppCompatActivity {

    /** Keys for the values QuizActivity passes in the Intent (an Intent carries a Bundle of extras). */
    public static final String EXTRA_SCORE = "com.example.quizapp.EXTRA_SCORE";
    public static final String EXTRA_TOTAL = "com.example.quizapp.EXTRA_TOTAL";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_result);

        int total = Math.max(getIntent().getIntExtra(EXTRA_TOTAL, 0), 0);
        int correct = Math.min(Math.max(getIntent().getIntExtra(EXTRA_SCORE, 0), 0), total);
        int incorrect = total - correct;
        int percent = total == 0 ? 0 : Math.round(correct * 100f / total);

        ((TextView) findViewById(R.id.textScore)).setText(getString(R.string.result_score, correct, total));
        ((TextView) findViewById(R.id.textMessage)).setText(messageFor(percent));
        ((TextView) findViewById(R.id.textCorrect)).setText(getString(R.string.result_correct, correct));
        ((TextView) findViewById(R.id.textIncorrect)).setText(getString(R.string.result_incorrect, incorrect));
        ((TextView) findViewById(R.id.textPercent)).setText(getString(R.string.result_percent, percent));

        Button buttonRestart = findViewById(R.id.buttonRestart);
        buttonRestart.setOnClickListener(v -> {
            buttonRestart.setEnabled(false); // guard against a double tap opening two quizzes
            startActivity(new Intent(this, QuizActivity.class));
            finish();
        });
    }

    private int messageFor(int percent) {
        if (percent >= 90) {
            return R.string.message_outstanding;
        } else if (percent >= 70) {
            return R.string.message_great;
        } else if (percent >= 50) {
            return R.string.message_good;
        }
        return R.string.message_keep_going;
    }
}
