package com.example.quizapp;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * The hardcoded question pool (general knowledge).
 *
 * Each row is: question, CORRECT answer, wrong answer, wrong answer, wrong answer.
 * The correct answer is written first only to keep this list easy to edit; the options are
 * shuffled every time a quiz is built, so the correct answer lands in a random position.
 *
 * To add a question, add one more row. The pool is larger than QUIZ_LENGTH, so each run gets a
 * different selection of questions in a different order.
 */
public final class QuestionBank {

    /** How many questions one quiz contains. */
    public static final int QUIZ_LENGTH = 10;

    private static final String[][] POOL = {
            {"What is the capital city of Australia?",
                    "Canberra", "Sydney", "Melbourne", "Perth"},
            {"Which planet is known as the Red Planet?",
                    "Mars", "Venus", "Jupiter", "Mercury"},
            {"What is the chemical symbol for gold?",
                    "Au", "Ag", "Gd", "Go"},
            {"How many continents are there on Earth?",
                    "7", "5", "6", "8"},
            {"Who painted the Mona Lisa?",
                    "Leonardo da Vinci", "Michelangelo", "Raphael", "Vincent van Gogh"},
            {"Which is the largest ocean on Earth?",
                    "Pacific Ocean", "Atlantic Ocean", "Indian Ocean", "Arctic Ocean"},
            {"Which gas do plants absorb from the air for photosynthesis?",
                    "Carbon dioxide", "Oxygen", "Nitrogen", "Hydrogen"},
            {"In which year did World War II end?",
                    "1945", "1918", "1939", "1950"},
            {"What is the hardest natural substance on Earth?",
                    "Diamond", "Quartz", "Granite", "Iron"},
            {"Who wrote the play \"Romeo and Juliet\"?",
                    "William Shakespeare", "Charles Dickens", "Jane Austen", "Mark Twain"},
            {"Which organ pumps blood around the human body?",
                    "Heart", "Liver", "Lungs", "Kidney"},
            {"Which is the largest planet in our Solar System?",
                    "Jupiter", "Saturn", "Neptune", "Earth"},
            {"What is the national animal of India?",
                    "Bengal tiger", "Asiatic lion", "Indian elephant", "Snow leopard"},
            {"Who was the first Prime Minister of India?",
                    "Jawaharlal Nehru", "Mahatma Gandhi", "Sardar Vallabhbhai Patel", "B. R. Ambedkar"},
            {"Which Indian city is nicknamed the \"Pink City\"?",
                    "Jaipur", "Jodhpur", "Udaipur", "Jaisalmer"},
    };

    private QuestionBank() {
    }

    /** Number of questions available in the pool. */
    public static int poolSize() {
        return POOL.length;
    }

    /**
     * Builds a fresh quiz: a random selection of QUIZ_LENGTH questions in random order,
     * each with its options in random order.
     */
    public static List<Question> buildQuiz(Random random) {
        List<String[]> rows = new ArrayList<>(Arrays.asList(POOL));
        Collections.shuffle(rows, random);

        int count = Math.min(QUIZ_LENGTH, rows.size());
        List<Question> quiz = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            String[] row = rows.get(i);
            String correct = row[1];

            List<String> options = new ArrayList<>(Arrays.asList(row).subList(1, row.length));
            Collections.shuffle(options, random);

            quiz.add(new Question(row[0], options, options.indexOf(correct)));
        }
        return quiz;
    }
}
