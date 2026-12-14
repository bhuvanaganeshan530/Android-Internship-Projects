package com.example.quizapp;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** One multiple-choice question with its (already shuffled) options. */
public final class Question {

    public final String text;
    private final List<String> options;
    public final int correctIndex;

    public Question(String text, List<String> options, int correctIndex) {
        if (correctIndex < 0 || correctIndex >= options.size()) {
            throw new IllegalArgumentException("correctIndex out of range");
        }
        this.text = text;
        this.options = Collections.unmodifiableList(new ArrayList<>(options));
        this.correctIndex = correctIndex;
    }

    public int getOptionCount() {
        return options.size();
    }

    public String getOption(int index) {
        return options.get(index);
    }

    public String getCorrectAnswer() {
        return options.get(correctIndex);
    }
}
