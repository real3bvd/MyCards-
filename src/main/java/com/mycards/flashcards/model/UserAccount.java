package com.mycards.flashcards.model;

import java.time.Instant;

public record UserAccount(String username, String salt, String passwordHash, Instant createdAt) {
}
