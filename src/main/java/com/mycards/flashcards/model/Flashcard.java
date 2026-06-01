package com.mycards.flashcards.model;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

public final class Flashcard {
    private final String id;
    private final Instant createdAt;
    private String question;
    private String answer;

    public Flashcard(String question, String answer) {
        this(UUID.randomUUID().toString(), question, answer, Instant.now());
    }

    public Flashcard(String id, String question, String answer, Instant createdAt) {
        this.id = Objects.requireNonNull(id);
        this.question = Objects.requireNonNull(question);
        this.answer = Objects.requireNonNull(answer);
        this.createdAt = Objects.requireNonNull(createdAt);
    }

    public String id() {
        return id;
    }

    public String question() {
        return question;
    }

    public void setQuestion(String question) {
        this.question = Objects.requireNonNull(question);
    }

    public String answer() {
        return answer;
    }

    public void setAnswer(String answer) {
        this.answer = Objects.requireNonNull(answer);
    }

    public Instant createdAt() {
        return createdAt;
    }

    public String preview() {
        String singleLine = question.replaceAll("\\s+", " ").trim();
        if (singleLine.length() <= 52) {
            return singleLine;
        }
        return singleLine.substring(0, 49) + "...";
    }

    @Override
    public String toString() {
        return preview();
    }
}
