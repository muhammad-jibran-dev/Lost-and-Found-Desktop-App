package com.example.finialprojectcode;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

// An item that somebody has found.
// It implements Claimable, so it must have canBeClaimed() and checkAnswers().
public class FoundItem extends Item implements Claimable {

    public static final int QUESTION_COUNT = 3;     // the finder writes 3 questions
    public static final int REQUIRED_CORRECT = 2;   // 2 correct answers are enough

    private String keptAt;         // example: Security Office
    private String[] questions;    // example: "What is the phone wallpaper?"
    private String[] answers;      // private: never shown to any user

    public FoundItem(String name, String category, String description,
                     String location, LocalDate date, String postedBy,
                     String keptAt, String[] questions, String[] answers) {
        super(name, category, description, location, date, postedBy);
        this.keptAt = keptAt;
        this.questions = questions.clone();   // keep our own copy
        this.answers = answers.clone();
        setStatus(STATUS_FOUND);              // a new found item starts as FOUND
    }

    public String getKeptAt() {
        return keptAt;
    }

    // the questions are shown to the person who wants to claim
    public String[] getQuestions() {
        return questions.clone();
    }

    // Only the database code should use this method to save the answers.
    // Never show these answers on any screen.
    public String[] getAnswersForStorage() {
        return answers.clone();
    }

    // counts how many of the given answers are correct
    // (answer 1 is compared with question 1, answer 2 with question 2, ...)
    public int countCorrect(String[] given) {
        if (given == null) {
            return 0;
        }
        int correct = 0;
        for (int i = 0; i < answers.length && i < given.length; i++) {
            if (given[i] == null || answers[i] == null) {
                continue;
            }
            String typed = clean(given[i]);
            if (!typed.isEmpty() && isSimilarEasy(typed, clean(answers[i]))) {
                correct++;
            }
        }
        return correct;
    }

    // true if the item is FOUND and the given days (for example 30) have passed
    public boolean isUnclaimedFor(int days) {
        long daysPassed = ChronoUnit.DAYS.between(getDate(), LocalDate.now());
        return getStatus().equals(STATUS_FOUND) && daysPassed >= days;
    }
    private boolean isSimilarEasy(String typed, String real) {
        String a = typed.trim().toLowerCase();
        String b = real.trim().toLowerCase();

        int allowed;
        if (b.length() <= 3) {
            allowed = 0;
        } else if (b.length() <= 7) {
            allowed = 1;
        } else {
            allowed = 2;
        }

        return hasAtMostMistakes(a, b, allowed);
    }

    private boolean hasAtMostMistakes(String a, String b, int maxMistakes) {
        // Length ka farq agar allowed mistakes se zyada hai to seedha false
        if (Math.abs(a.length() - b.length()) > maxMistakes) {
            return false;
        }

        int i = 0; // pointer for 'a'
        int j = 0; // pointer for 'b'
        int mistakes = 0;

        while (i < a.length() && j < b.length()) {
            if (a.charAt(i) == b.charAt(j)) {
                i++;
                j++;
            } else {
                mistakes++;
                if (mistakes > maxMistakes) {
                    return false;
                }

                if (a.length() > b.length()) {
                    // 'a' mein extra letter hai -> skip letter in 'a'
                    i++;
                } else if (b.length() > a.length()) {
                    // 'a' mein letter missing hai -> skip letter in 'b'
                    j++;
                } else {
                    // Dono ki length barabar hai -> letter replace hua hai
                    i++;
                    j++;
                }
            }
        }

        // Agar kisi string ke aakhir mein bache hue letters hain
        mistakes += (a.length() - i) + (b.length() - j);
        return mistakes <= maxMistakes;
    }

    @Override
    public boolean canBeClaimed() {
        return getStatus().equals(STATUS_FOUND);
    }

    // true if at least 2 out of 3 answers are correct
    @Override
    public boolean checkAnswers(String[] given) {
        return countCorrect(given) >= REQUIRED_CORRECT;
    }

    // removes spaces from the start and end, and makes many spaces into one
    private String clean(String text) {
        return text.trim().replaceAll("\\s+", " ");
    }

    @Override
    public String getType() {
        return "FOUND";
    }

    @Override
    public String getDetails() {
        return "FOUND: " + getName()
                + " | Category: " + getCategory()
                + " | Place found: " + getLocation()
                + " | Date: " + getDate()
                + " | Kept at: " + keptAt;
    }
}