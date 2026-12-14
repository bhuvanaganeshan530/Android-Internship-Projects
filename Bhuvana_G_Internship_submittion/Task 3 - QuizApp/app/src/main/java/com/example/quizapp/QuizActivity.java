package com.example.quizapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.lifecycle.ViewModelProvider;

/**
 * The question screen. The screen is always drawn from the Quiz state (render()), so rotating
 * the phone or tapping rapidly can't leave the UI out of step with the score.
 */
public class QuizActivity extends AppCompatActivity {

    private static final int[] OPTION_IDS = {
            R.id.buttonOption0, R.id.buttonOption1, R.id.buttonOption2, R.id.buttonOption3
    };

    private Quiz quiz;
    private final Button[] optionButtons = new Button[OPTION_IDS.length];

    private TextView textCounter;
    private TextView textScore;
    private TextView textQuestion;
    private TextView textFeedback;
    private ProgressBar progressBar;
    private Button buttonNext;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_quiz);

        quiz = new ViewModelProvider(this).get(QuizViewModel.class).getQuiz();

        textCounter = findViewById(R.id.textCounter);
        textScore = findViewById(R.id.textScore);
        textQuestion = findViewById(R.id.textQuestion);
        textFeedback = findViewById(R.id.textFeedback);
        progressBar = findViewById(R.id.progressBar);
        buttonNext = findViewById(R.id.buttonNext);

        progressBar.setMax(quiz.getTotalQuestions());

        for (int i = 0; i < OPTION_IDS.length; i++) {
            final int optionIndex = i;
            optionButtons[i] = findViewById(OPTION_IDS[i]);
            optionButtons[i].setOnClickListener(v -> onOptionClicked(optionIndex));
        }
        buttonNext.setOnClickListener(v -> onNextClicked());

        render();
    }

    private void onOptionClicked(int optionIndex) {
        quiz.submitAnswer(optionIndex); // ignored if this question was already answered
        render();
    }

    private void onNextClicked() {
        if (!quiz.isAnswered()) {
            return;
        }
        if (quiz.isLastQuestion()) {
            if (isFinishing()) {
                return; // a second tap while we are already leaving
            }
            buttonNext.setEnabled(false);
            Intent intent = new Intent(this, ResultActivity.class);
            intent.putExtra(ResultActivity.EXTRA_SCORE, quiz.getScore());
            intent.putExtra(ResultActivity.EXTRA_TOTAL, quiz.getTotalQuestions());
            startActivity(intent);
            finish();
        } else {
            quiz.next();
            render();
        }
    }

    /** Draws the current question, the answer feedback and the Next button from the quiz state. */
    private void render() {
        Question question = quiz.getCurrentQuestion();
        boolean answered = quiz.isAnswered();

        textCounter.setText(getString(R.string.question_counter,
                quiz.getQuestionNumber(), quiz.getTotalQuestions()));
        textScore.setText(getString(R.string.score_so_far, quiz.getScore()));
        progressBar.setProgress(quiz.getAnsweredCount());
        textQuestion.setText(question.text);

        for (int i = 0; i < optionButtons.length; i++) {
            Button button = optionButtons[i];
            button.setText(question.getOption(i));

            if (answered && i == question.correctIndex) {
                // The right answer is always shown in green
                button.setBackgroundResource(R.drawable.option_correct);
                button.setTextColor(ContextCompat.getColor(this, R.color.option_result_text));
            } else if (answered && i == quiz.getSelectedIndex()) {
                // A wrong choice is shown in red
                button.setBackgroundResource(R.drawable.option_wrong);
                button.setTextColor(ContextCompat.getColor(this, R.color.option_result_text));
            } else {
                button.setBackgroundResource(R.drawable.option_default);
                button.setTextColor(ContextCompat.getColor(this, R.color.option_text));
            }
        }

        // Feedback text too, so the result doesn't depend on colour alone
        if (answered) {
            if (quiz.isSelectedCorrect()) {
                textFeedback.setText(R.string.feedback_correct);
                textFeedback.setTextColor(ContextCompat.getColor(this, R.color.correct));
            } else {
                textFeedback.setText(getString(R.string.feedback_wrong, question.getCorrectAnswer()));
                textFeedback.setTextColor(ContextCompat.getColor(this, R.color.wrong));
            }
            textFeedback.setVisibility(View.VISIBLE);
        } else {
            textFeedback.setVisibility(View.INVISIBLE); // keep the space so nothing jumps
        }

        buttonNext.setText(quiz.isLastQuestion() ? R.string.button_see_results : R.string.button_next);
        buttonNext.setVisibility(answered ? View.VISIBLE : View.INVISIBLE);
    }
}
