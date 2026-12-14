package com.example.quizapp;

import androidx.lifecycle.ViewModel;

import java.util.Random;

/**
 * Holds the running quiz so it survives screen rotation. (If the Activity were rebuilt without
 * this, the quiz would restart with new questions.) A new QuizViewModel, and therefore a new
 * shuffled quiz, is created each time QuizActivity is opened.
 */
public class QuizViewModel extends ViewModel {

    private final Quiz quiz = new Quiz(QuestionBank.buildQuiz(new Random()));

    public Quiz getQuiz() {
        return quiz;
    }
}
