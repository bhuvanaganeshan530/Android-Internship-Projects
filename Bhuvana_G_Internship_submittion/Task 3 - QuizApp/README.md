# Quiz App (Android, Java + XML)

A multiple-choice general-knowledge quiz: welcome screen, 10 questions one at a time with instant
green/red feedback, and a results screen.

## How to run
1. Unzip, then in Android Studio choose **File > Open** and select the `QuizApp` folder.
2. Let Gradle sync finish (downloads Gradle 8.7 and the Android Gradle Plugin on first run; needs internet).
3. Run on an emulator or phone.

Requires a recent Android Studio (Koala or newer) and JDK 17 (bundled).

## Feature checklist
| Requirement | Where |
|---|---|
| Welcome screen with Start button | `WelcomeActivity`, `activity_welcome.xml` |
| Question text, 4 styled Button options, "Question 3 of 10" counter | `QuizActivity`, `activity_quiz.xml` |
| At least 10 hardcoded questions | `QuestionBank.POOL` (15 questions; each quiz uses 10) |
| Correct answer green, wrong answer red | `QuizActivity.render()`, `option_correct.xml` / `option_wrong.xml` |
| Next button | `buttonNext` (shown after answering; reads "See results" on the last question) |
| Score tracking | `Quiz.getScore()`, shown live as "Score: N" and a progress bar |
| Results screen: score, correct, incorrect, Restart Quiz | `ResultActivity`, `activity_result.xml` |
| Shuffled every time | `QuestionBank.buildQuiz()` shuffles which questions, their order, and the option order |

## How it works
- `Question`, `QuestionBank` and `Quiz` are plain Java (no Android classes).
- `QuizViewModel` keeps the running `Quiz`, so rotating the phone doesn't restart it or reshuffle.
- `QuizActivity` redraws everything from the `Quiz` state in `render()`.
- The score reaches the results screen through an `Intent` extra (`ResultActivity.EXTRA_SCORE`).
- A question can only be answered once, and Next only works after answering, so rapid taps are harmless.

## Adding or changing questions
Add a row to `QuestionBank.POOL`: question, correct answer, then three wrong answers. The correct
answer is listed first only for easy editing; options are shuffled when the quiz is built.
To change how many questions a quiz has, change `QUIZ_LENGTH` (keep it at or below the pool size).

## About the question source
The brief offers OpenTriviaDB (opentdb.com) or hardcoded questions. This app hardcodes them, so it
works offline and needs no INTERNET permission or network code.
