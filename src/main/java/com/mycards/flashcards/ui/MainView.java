package com.mycards.flashcards.ui;

import com.mycards.flashcards.model.Flashcard;
import com.mycards.flashcards.model.UserAccount;

import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.function.Consumer;

import javafx.animation.FadeTransition;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.Separator;
import javafx.scene.control.TextArea;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

public final class MainView {
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("MMM d, yyyy HH:mm")
            .withZone(ZoneId.systemDefault());

    private final BorderPane root;
    private final ObservableList<Flashcard> cardItems = FXCollections.observableArrayList();
    private final ListView<Flashcard> cardListView;
    private final TextArea questionInput;
    private final TextArea answerInput;
    private final Button updateButton;
    private final Button deleteButton;
    private final Button previousButton;
    private final Button revealButton;
    private final Button nextButton;
    private final Button shuffleButton;
    private final Label countLabel;
    private final Label questionLabel;
    private final Label answerLabel;
    private final Label dateLabel;
    private final Label statusLabel;
    private final VBox studyCardSurface;

    private String lastAnimatedCardId = "";

    public MainView(
            UserAccount user,
            Runnable logoutHandler,
            Runnable addHandler,
            Runnable updateHandler,
            Runnable deleteHandler,
            Runnable clearHandler,
            Runnable previousHandler,
            Runnable revealHandler,
            Runnable nextHandler,
            Runnable shuffleHandler,
            Consumer<Flashcard> selectionHandler
    ) {
        root = new BorderPane();
        root.setStyle(UiStyles.appBackgroundStyle());
        root.setTop(createHeader(user, logoutHandler));

        countLabel = new Label();
        UiStyles.muted(countLabel);
        cardListView = new ListView<>(cardItems);
        questionInput = new TextArea();
        answerInput = new TextArea();
        updateButton = new Button("Update");
        deleteButton = new Button("Delete");
        root.setLeft(createLibraryPanel(addHandler, updateHandler, deleteHandler, clearHandler, selectionHandler));

        questionLabel = new Label();
        answerLabel = new Label();
        dateLabel = new Label();
        previousButton = new Button("Previous");
        revealButton = new Button("Show Answer");
        nextButton = new Button("Next");
        shuffleButton = new Button("Shuffle");
        statusLabel = new Label();
        studyCardSurface = new VBox(16);
        root.setCenter(createStudyPanel(previousHandler, revealHandler, nextHandler, shuffleHandler));
    }

    public Parent getRoot() {
        return root;
    }

    public Flashcard selectedCard() {
        return cardListView.getSelectionModel().getSelectedItem();
    }

    public String questionText() {
        return questionInput.getText() == null ? "" : questionInput.getText().trim();
    }

    public String answerText() {
        return answerInput.getText() == null ? "" : answerInput.getText().trim();
    }

    public void showCards(List<Flashcard> cards) {
        cardItems.setAll(cards);
        countLabel.setText(cards.size() + (cards.size() == 1 ? " card" : " cards"));
        updateFormButtons();
    }

    public void selectCard(Flashcard card) {
        cardListView.getSelectionModel().select(card);
    }

    public void clearForm() {
        cardListView.getSelectionModel().clearSelection();
        questionInput.clear();
        answerInput.clear();
        updateFormButtons();
    }

    public void showStatus(String message) {
        statusLabel.setText(message);
    }

    public void showStudyCard(Flashcard card, int index, int total, boolean showingAnswer) {
        boolean hasCards = card != null;
        previousButton.setDisable(!hasCards);
        revealButton.setDisable(!hasCards);
        nextButton.setDisable(!hasCards);
        shuffleButton.setDisable(total < 2);

        if (!hasCards) {
            questionLabel.setText("No cards yet. Add a question and answer to begin.");
            answerLabel.setText("");
            dateLabel.setText("");
            revealButton.setText("Show Answer");
            lastAnimatedCardId = "";
            return;
        }

        questionLabel.setText(card.question());
        answerLabel.setText(showingAnswer ? card.answer() : "Hidden");
        dateLabel.setText("Card " + (index + 1) + " of " + total + " - created "
                + DATE_FORMATTER.format(card.createdAt()));
        revealButton.setText(showingAnswer ? "Answer Shown" : "Show Answer");

        if (!card.id().equals(lastAnimatedCardId)) {
            animateStudyCard(card.id());
        }
    }

    private HBox createHeader(UserAccount user, Runnable logoutHandler) {
        HBox header = new HBox(18);
        header.setStyle("-fx-background-color: white; -fx-border-color: transparent transparent #dbe4df transparent;");
        header.setPadding(new Insets(16, 22, 16, 22));
        header.setAlignment(Pos.CENTER_LEFT);

        Label title = new Label("Flashcards");
        UiStyles.heading(title, 26);
        Label username = new Label("Signed in as " + user.username());
        username.setStyle("-fx-background-color: #e7f0ec; -fx-background-radius: 999; -fx-padding: 7 12; "
                + "-fx-text-fill: #315247; -fx-font-weight: bold;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button logoutButton = new Button("Logout");
        UiStyles.button(logoutButton, "#e8efec", "#22372f");
        logoutButton.setOnAction(event -> logoutHandler.run());

        header.getChildren().addAll(title, username, spacer, logoutButton);
        return header;
    }

    private VBox createLibraryPanel(
            Runnable addHandler,
            Runnable updateHandler,
            Runnable deleteHandler,
            Runnable clearHandler,
            Consumer<Flashcard> selectionHandler
    ) {
        VBox panel = new VBox(14);
        panel.setStyle("-fx-background-color: white; -fx-border-color: transparent #dbe4df transparent transparent;");
        panel.setPadding(new Insets(20));
        panel.setPrefWidth(360);

        Label libraryTitle = new Label("My Cards");
        UiStyles.heading(libraryTitle, 21);

        cardListView.setStyle("-fx-background-color: #fbfdfc; -fx-border-color: #ccd9d3; "
                + "-fx-border-radius: 7; -fx-background-radius: 7;");
        cardListView.setCellFactory(list -> new ListCell<>() {
            @Override
            protected void updateItem(Flashcard card, boolean empty) {
                super.updateItem(card, empty);
                setText(empty || card == null ? null : card.preview());
                setStyle("-fx-padding: 11 10;");
            }
        });
        cardListView.getSelectionModel().selectedItemProperty().addListener((observable, oldCard, selectedCard) -> {
            if (selectedCard != null) {
                questionInput.setText(selectedCard.question());
                answerInput.setText(selectedCard.answer());
                selectionHandler.accept(selectedCard);
            }
            updateFormButtons();
        });

        questionInput.setPromptText("Question");
        questionInput.setWrapText(true);
        questionInput.setPrefRowCount(3);
        UiStyles.textArea(questionInput);

        answerInput.setPromptText("Answer");
        answerInput.setWrapText(true);
        answerInput.setPrefRowCount(4);
        UiStyles.textArea(answerInput);

        Button addButton = new Button("Add");
        UiStyles.button(addButton, "#206b51", "white");
        addButton.setMaxWidth(Double.MAX_VALUE);
        addButton.setOnAction(event -> addHandler.run());

        UiStyles.button(updateButton, "#e8efec", "#22372f");
        updateButton.setMaxWidth(Double.MAX_VALUE);
        updateButton.setOnAction(event -> updateHandler.run());

        UiStyles.button(deleteButton, "#f1dddd", "#8a2828");
        deleteButton.setMaxWidth(Double.MAX_VALUE);
        deleteButton.setOnAction(event -> deleteHandler.run());

        Button clearButton = new Button("Clear");
        UiStyles.button(clearButton, "#e8efec", "#22372f");
        clearButton.setMaxWidth(Double.MAX_VALUE);
        clearButton.setOnAction(event -> clearHandler.run());

        HBox editButtons = new HBox(8, updateButton, deleteButton);
        HBox.setHgrow(updateButton, Priority.ALWAYS);
        HBox.setHgrow(deleteButton, Priority.ALWAYS);

        panel.getChildren().addAll(
                libraryTitle,
                countLabel,
                cardListView,
                labeledField("Question", questionInput),
                labeledField("Answer", answerInput),
                addButton,
                editButtons,
                clearButton
        );
        VBox.setVgrow(cardListView, Priority.ALWAYS);
        updateFormButtons();
        return panel;
    }

    private VBox createStudyPanel(Runnable previousHandler, Runnable revealHandler, Runnable nextHandler, Runnable shuffleHandler) {
        VBox panel = new VBox(18);
        panel.setPadding(new Insets(26));

        Label title = new Label("Study Mode");
        UiStyles.heading(title, 21);

        studyCardSurface.setStyle(UiStyles.cardBoxStyle());
        studyCardSurface.setPadding(new Insets(30));
        studyCardSurface.setMinHeight(420);
        studyCardSurface.setAlignment(Pos.CENTER_LEFT);
        studyCardSurface.setOnMouseClicked(event -> revealHandler.run());

        Label questionCaption = new Label("Question");
        UiStyles.caption(questionCaption);
        questionLabel.setStyle("-fx-font-size: 32px; -fx-font-weight: bold; -fx-text-fill: #1d392f;");
        questionLabel.setWrapText(true);

        Label answerCaption = new Label("Answer");
        UiStyles.caption(answerCaption);
        answerLabel.setStyle("-fx-font-size: 23px; -fx-text-fill: #2d5145;");
        answerLabel.setWrapText(true);

        UiStyles.muted(dateLabel);
        studyCardSurface.getChildren().addAll(questionCaption, questionLabel, new Separator(), answerCaption, answerLabel, dateLabel);
        VBox.setVgrow(studyCardSurface, Priority.ALWAYS);

        UiStyles.button(previousButton, "#e8efec", "#22372f");
        previousButton.setOnAction(event -> previousHandler.run());
        UiStyles.button(revealButton, "#206b51", "white");
        revealButton.setOnAction(event -> revealHandler.run());
        UiStyles.button(nextButton, "#e8efec", "#22372f");
        nextButton.setOnAction(event -> nextHandler.run());
        UiStyles.button(shuffleButton, "#d99545", "#1f1b15");
        shuffleButton.setOnAction(event -> shuffleHandler.run());

        HBox studyControls = new HBox(10, previousButton, revealButton, nextButton, shuffleButton);
        studyControls.setAlignment(Pos.CENTER);
        studyControls.getChildren().forEach(control -> HBox.setHgrow(control, Priority.ALWAYS));

        UiStyles.muted(statusLabel);
        statusLabel.setWrapText(true);
        panel.getChildren().addAll(title, studyCardSurface, studyControls, statusLabel);
        return panel;
    }

    private VBox labeledField(String labelText, TextArea textArea) {
        VBox box = new VBox(6);
        Label label = new Label(labelText);
        UiStyles.caption(label);
        box.getChildren().addAll(label, textArea);
        return box;
    }

    private void updateFormButtons() {
        boolean selected = selectedCard() != null;
        updateButton.setDisable(!selected);
        deleteButton.setDisable(!selected);
    }

    private void animateStudyCard(String cardId) {
        lastAnimatedCardId = cardId;
        FadeTransition fade = new FadeTransition(Duration.millis(180), studyCardSurface);
        fade.setFromValue(0.72);
        fade.setToValue(1.0);
        fade.play();
    }
}
