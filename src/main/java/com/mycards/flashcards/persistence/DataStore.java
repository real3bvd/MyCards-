package com.mycards.flashcards.persistence;

import com.mycards.flashcards.model.AppData;
import com.mycards.flashcards.model.Flashcard;
import com.mycards.flashcards.model.UserAccount;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

public final class DataStore {
    private static final String USER_COUNT = "users.count";
    private final Path filePath;

    public DataStore() {
        this(defaultFilePath());
    }

    public DataStore(Path filePath) {
        this.filePath = filePath;
    }

    public Path filePath() {
        return filePath;
    }

    public AppData load() throws IOException {
        AppData appData = new AppData();
        if (!Files.exists(filePath)) {
            return appData;
        }

        Properties properties = new Properties();
        try (InputStream inputStream = Files.newInputStream(filePath)) {
            properties.load(inputStream);
        }

        int userCount = parseInt(properties.getProperty(USER_COUNT), 0);
        for (int index = 0; index < userCount; index++) {
            String prefix = "users." + index + ".";
            String username = properties.getProperty(prefix + "username", "").trim();
            String salt = properties.getProperty(prefix + "salt", "");
            String passwordHash = properties.getProperty(prefix + "passwordHash", "");
            Instant createdAt = parseInstant(properties.getProperty(prefix + "createdAt"), Instant.now());

            if (username.isEmpty() || salt.isEmpty() || passwordHash.isEmpty()) {
                continue;
            }

            UserAccount userAccount = new UserAccount(username, salt, passwordHash, createdAt);
            appData.addUser(userAccount);
            loadCards(properties, appData.cardsFor(username), username);
        }

        return appData;
    }

    public void save(AppData appData) throws IOException {
        Files.createDirectories(filePath.getParent());

        Properties properties = new Properties();
        List<UserAccount> users = new ArrayList<>(appData.users());
        properties.setProperty(USER_COUNT, String.valueOf(users.size()));

        for (int userIndex = 0; userIndex < users.size(); userIndex++) {
            UserAccount userAccount = users.get(userIndex);
            String userPrefix = "users." + userIndex + ".";
            properties.setProperty(userPrefix + "username", userAccount.username());
            properties.setProperty(userPrefix + "salt", userAccount.salt());
            properties.setProperty(userPrefix + "passwordHash", userAccount.passwordHash());
            properties.setProperty(userPrefix + "createdAt", userAccount.createdAt().toString());
            saveCards(properties, appData.cardsFor(userAccount.username()), userAccount.username());
        }

        try (OutputStream outputStream = Files.newOutputStream(filePath)) {
            properties.store(outputStream, "Flashcard Study Hub local data");
        }
    }

    private static void loadCards(Properties properties, List<Flashcard> cards, String username) {
        String cardPrefix = "cards." + safeUserKey(username) + ".";
        int cardCount = parseInt(properties.getProperty(cardPrefix + "count"), 0);

        for (int cardIndex = 0; cardIndex < cardCount; cardIndex++) {
            String prefix = cardPrefix + cardIndex + ".";
            String id = properties.getProperty(prefix + "id", "");
            String question = properties.getProperty(prefix + "question", "");
            String answer = properties.getProperty(prefix + "answer", "");
            Instant createdAt = parseInstant(properties.getProperty(prefix + "createdAt"), Instant.now());

            if (!id.isEmpty() && !question.isEmpty() && !answer.isEmpty()) {
                cards.add(new Flashcard(id, question, answer, createdAt));
            }
        }
    }

    private static void saveCards(Properties properties, List<Flashcard> cards, String username) {
        String cardPrefix = "cards." + safeUserKey(username) + ".";
        properties.setProperty(cardPrefix + "count", String.valueOf(cards.size()));

        for (int cardIndex = 0; cardIndex < cards.size(); cardIndex++) {
            Flashcard card = cards.get(cardIndex);
            String prefix = cardPrefix + cardIndex + ".";
            properties.setProperty(prefix + "id", card.id());
            properties.setProperty(prefix + "question", card.question());
            properties.setProperty(prefix + "answer", card.answer());
            properties.setProperty(prefix + "createdAt", card.createdAt().toString());
        }
    }

    private static Path defaultFilePath() {
        return Path.of(System.getProperty("user.home"), ".flashcard-study-hub", "data.properties");
    }

    private static String safeUserKey(String username) {
        return URLEncoder.encode(AppData.normalize(username), StandardCharsets.UTF_8);
    }

    private static int parseInt(String value, int fallback) {
        if (value == null) {
            return fallback;
        }

        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException exception) {
            return fallback;
        }
    }

    private static Instant parseInstant(String value, Instant fallback) {
        if (value == null || value.isBlank()) {
            return fallback;
        }

        try {
            return Instant.parse(value);
        } catch (RuntimeException exception) {
            return fallback;
        }
    }
}
