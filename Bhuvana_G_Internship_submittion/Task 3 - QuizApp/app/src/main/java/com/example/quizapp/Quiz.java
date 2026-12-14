package com.example.quizapp;

import java.util.ArrayList;
import java.util.List;

/**
 * The state of one quiz run: which question we are on, what was chosen, and the score.
 * Pure Java (no Android classes), so it is easy to test.
 *
 * Rules that make rapid or repeated taps harmless:
 *  - a question can be answered only once (later taps on options are ignored)
 *  - next() only works after the current question has been answered
 */
public final class Quiz {

    public static final int NO_SELECTION = -1;

    private final List<Question> questions;
    private int index = 0;
    private int score = 0;
    private int selectedIndex = NO_SELECTION;

    public Quiz(List<Question> questions) {
        if (questions == null || questions.isEmpty()) {
            throw new IllegalArgumentException("A quiz needs at least one question");
        }
        this.questions = new ArrayList<>(questions);
    }

    public Question getCurrentQuestion() {
        return questions.get(index);
    }

    /** 1-based number of the current question, for "Question 3 of 10". */
    public int getQuestionNumber() {
        return index + 1;
    }

    public int getTotalQuestions() {
        return questions.size();
    }

    public boolean isLastQuestion() {
        return index == questions.size() - 1;
    }

    public boolean isAnswered() {
        return selectedIndex != NO_SELECTION;
    }

    /** The option the user picked for the current question, or NO_SELECTION. */
    public int getSelectedIndex() {
        return selectedIndex;
    }

    public boolean isSelectedCorrect() {
        return isAnswered() && selectedIndex == getCurrentQuestion().correctIndex;
    }

    /**
     * Records the user's choice for the current question.
     *
     * @return true if the answer was accepted; false if the question was already answered or
     * the index is invalid (in which case nothing changes)
     */
    public boolean submitAnswer(int optionIndex) {
        if (isAnswered() || optionIndex < 0 || optionIndex >= getCurrentQuestion().getOptionCount()) {
            return false;
        }
        selectedIndex = optionIndex;
        if (optionIndex == getCurrentQuestion().correctIndex) {
            score++;
        }
        return true;
    }

    /**
     * Moves to the next question.
     *
     * @return true if it moved; false if the current question is unanswered or is the last one
     */
    public boolean next() {
        if (!isAnswered() || isLastQuestion()) {
            return false;
        }
        index++;
        selectedIndex = NO_SELECTION;
        return true;
    }

    /** Number of correct answers so far. */
    public int getScore() {
        return score;
    }

    /** Number of questions answered so far (including the current one if answered). */
    public int getAnsweredCount() {
        return index + (isAnswered() ? 1 : 0);
    }

    public int getIncorrectCount() {
        return getAnsweredCount() - score;
    }
}
