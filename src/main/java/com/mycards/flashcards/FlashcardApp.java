package com.mycards.flashcards;

import com.mycards.flashcards.model.AppData;
import com.mycards.flashcards.model.Flashcard;
import com.mycards.flashcards.model.UserAccount;
import com.mycards.flashcards.persistence.DataStore;
import com.mycards.flashcards.persistence.PasswordService;
import com.mycards.flashcards.ui.AuthView;
import com.mycards.flashcards.ui.MainView;

import java.io.IOException;
import java.time.Instant;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.regex.Pattern;

import javafx.application.Application;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonBar.ButtonData;
import javafx.scene.control.ButtonType;
import javafx.stage.Stage;

public final class FlashcardApp extends Application {
    private static final Pattern USERNAME_PATTERN = Pattern.compile("[A-Za-z0-9_]{3,20}");

    private final DataStore dataStore = new DataStore();
    private AppData appData = new AppData();
    private UserAccount currentUser;
    private List<Flashcard> currentCards = List.of();
    private int studyIndex = -1;
    private boolean showingAnswer;

    private Stage primaryStage;
    private MainView mainView;

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage stage) {
        primaryStage = stage;
        primaryStage.setTitle("Flashcard Study Hub");

        try {
            appData = dataStore.load();
        } catch (IOException exception) {
            showError("Data could not be loaded", exception.getMessage());
        }

        showAuthView("");
    }

    private void showAuthView(String message) {
        AuthView authView = new AuthView(message, this::attemptLogin, this::attemptRegistration);
        setScene(authView.getRoot(), 980, 640);
    }

    private String attemptLogin(String username, String password) {
        Optional<UserAccount> userAccount = appData.findUser(username);
        if (userAccount.isEmpty() || !PasswordService.verifyPassword(password, userAccount.get())) {
            return "Username or password is incorrect.";
        }

        currentUser = userAccount.get();
        currentCards = appData.cardsFor(currentUser.username());
        studyIndex = currentCards.isEmpty() ? -1 : 0;
        showingAnswer = false;
        showMainView();
        return null;
    }

    private String attemptRegistration(String username, String password, String confirmation) {
        String cleanUsername = username == null ? "" : username.trim();
        if (!USERNAME_PATTERN.matcher(cleanUsername).matches()) {
            return "Use 3-20 letters, numbers, or underscore.";
        }

        if (password == null || password.length() < 6) {
            return "Password must be at least 6 characters.";
        }

        if (!password.equals(confirmation)) {
            return "Passwords do not match.";
        }

        if (appData.usernameExists(cleanUsername)) {
            return "That username is already registered.";
        }

        PasswordService.PasswordCredential credential = PasswordService.hashPassword(password);
        UserAccount userAccount = new UserAccount(cleanUsername, credential.salt(), credential.hash(), Instant.now());
        appData.addUser(userAccount);

        try {
            dataStore.save(appData);
            showAuthView("Account created. You can log in now.");
            return null;
        } catch (IOException exception) {
            showError("Save failed", exception.getMessage());
            return "Account could not be saved.";
        }
    }

    private void showMainView() {
        mainView = new MainView(
                currentUser,
                this::logout,
                this::addCard,
                this::updateSelectedCard,
                this::deleteSelectedCard,
                this::clearForm,
                () -> moveStudyIndex(-1),
                this::revealAnswer,
                () -> moveStudyIndex(1),
                this::shuffleCards,
                this::selectStudyCard
        );

        setScene(mainView.getRoot(), 1080, 700);
        refreshCards(null);
        refreshStudyCard();
        updateStatus("Ready to study.");
    }

    private void logout() {
        currentUser = null;
        currentCards = List.of();
        studyIndex = -1;
        showingAnswer = false;
        mainView = null;
        showAuthView("Logged out successfully.");
    }

    private void selectStudyCard(Flashcard selectedCard) {
        if (selectedCard == null) {
            return;
        }
        studyIndex = currentCards.indexOf(selectedCard);
        showingAnswer = false;
        refreshStudyCard();
    }

    private void addCard() {
        String question = mainView.questionText();
        String answer = mainView.answerText();
        if (question.isEmpty() || answer.isEmpty()) {
            updateStatus("Add both a question and an answer before saving a card.");
            return;
        }

        Flashcard card = new Flashcard(question, answer);
        currentCards.add(card);
        studyIndex = currentCards.size() - 1;
        showingAnswer = false;
        persistAndRefresh("Card added.");
        mainView.selectCard(card);
    }

    private void updateSelectedCard() {
        Flashcard selectedCard = mainView.selectedCard();
        if (selectedCard == null) {
            updateStatus("Choose a card to update.");
            return;
        }

        String question = mainView.questionText();
        String answer = mainView.answerText();
        if (question.isEmpty() || answer.isEmpty()) {
            updateStatus("Question and answer cannot be empty.");
            return;
        }

        selectedCard.setQuestion(question);
        selectedCard.setAnswer(answer);
        showingAnswer = false;
        persistAndRefresh("Card updated.");
        mainView.selectCard(selectedCard);
    }

    private void deleteSelectedCard() {
        Flashcard selectedCard = mainView.selectedCard();
        if (selectedCard == null) {
            updateStatus("Choose a card to delete.");
            return;
        }

        ButtonType deleteType = new ButtonType("Delete", ButtonData.OK_DONE);
        Alert confirm = new Alert(
                Alert.AlertType.CONFIRMATION,
                "Delete this flashcard?",
                deleteType,
                ButtonType.CANCEL
        );
        confirm.setTitle("Delete card");
        confirm.setHeaderText(selectedCard.preview());
        Optional<ButtonType> result = confirm.showAndWait();
        if (result.isEmpty() || result.get() != deleteType) {
            return;
        }

        int removedIndex = currentCards.indexOf(selectedCard);
        currentCards.remove(selectedCard);
        studyIndex = currentCards.isEmpty() ? -1 : Math.min(removedIndex, currentCards.size() - 1);
        clearForm();
        persistAndRefresh("Card deleted.");
    }

    private void clearForm() {
        mainView.clearForm();
        refreshStudyCard();
    }

    private void moveStudyIndex(int direction) {
        if (currentCards.isEmpty()) {
            return;
        }

        studyIndex = Math.floorMod(studyIndex + direction, currentCards.size());
        showingAnswer = false;
        mainView.selectCard(currentCards.get(studyIndex));
        refreshStudyCard();
    }

    private void revealAnswer() {
        if (currentCards.isEmpty()) {
            return;
        }
        showingAnswer = true;
        refreshStudyCard();
    }

    private void shuffleCards() {
        if (currentCards.size() < 2) {
            updateStatus("Add at least two cards before shuffling.");
            return;
        }

        Collections.shuffle(currentCards);
        studyIndex = 0;
        showingAnswer = false;
        persistAndRefresh("Cards shuffled into a new study order.");
        mainView.selectCard(currentCards.get(studyIndex));
    }

    private void persistAndRefresh(String successMessage) {
        try {
            dataStore.save(appData);
            refreshCards(successMessage);
        } catch (IOException exception) {
            updateStatus("Could not save changes: " + exception.getMessage());
            showError("Save failed", exception.getMessage());
        }
    }

    private void refreshCards(String statusMessage) {
        mainView.showCards(currentCards);
        if (studyIndex >= currentCards.size()) {
            studyIndex = currentCards.isEmpty() ? -1 : currentCards.size() - 1;
        }
        refreshStudyCard();
        if (statusMessage != null) {
            updateStatus(statusMessage);
        }
    }

    private void refreshStudyCard() {
        if (mainView == null) {
            return;
        }

        if (currentCards.isEmpty()) {
            mainView.showStudyCard(null, -1, 0, false);
            return;
        }

        if (studyIndex < 0 || studyIndex >= currentCards.size()) {
            studyIndex = 0;
        }

        mainView.showStudyCard(currentCards.get(studyIndex), studyIndex, currentCards.size(), showingAnswer);
    }

    private void updateStatus(String message) {
        if (mainView != null) {
            mainView.showStatus(message);
        }
    }

    private void setScene(Parent root, int width, int height) {
        Scene scene = new Scene(root, width, height);
        primaryStage.setScene(scene);
        primaryStage.setMinWidth(860);
        primaryStage.setMinHeight(620);
        primaryStage.show();
    }

    private void showError(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(title);
        alert.setContentText(message == null ? "Unknown error." : message);
        alert.showAndWait();
    }
}
