package com.mycards.flashcards.model;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

public final class AppData {
    private final Map<String, UserAccount> users = new LinkedHashMap<>();
    private final Map<String, List<Flashcard>> cardsByUser = new LinkedHashMap<>();

    public Optional<UserAccount> findUser(String username) {
        return Optional.ofNullable(users.get(normalize(username)));
    }

    public boolean usernameExists(String username) {
        return users.containsKey(normalize(username));
    }

    public void addUser(UserAccount userAccount) {
        String key = normalize(userAccount.username());
        users.put(key, userAccount);
        cardsByUser.computeIfAbsent(key, ignored -> new ArrayList<>());
    }

    public List<Flashcard> cardsFor(String username) {
        return cardsByUser.computeIfAbsent(normalize(username), ignored -> new ArrayList<>());
    }

    public Collection<UserAccount> users() {
        return users.values();
    }

    public static String normalize(String username) {
        return username == null ? "" : username.trim().toLowerCase(Locale.ROOT);
    }
}
