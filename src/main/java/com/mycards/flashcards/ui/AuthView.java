package com.mycards.flashcards.ui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

public final class AuthView {
    private final BorderPane root;

    public AuthView(String message, LoginHandler loginHandler, RegisterHandler registerHandler) {
        root = new BorderPane();
        root.setStyle(UiStyles.authBackgroundStyle());

        VBox intro = new VBox(18);
        intro.setStyle("-fx-background-color: #1d392f; -fx-padding: 58 46;");
        intro.setPrefWidth(390);
        intro.setAlignment(Pos.CENTER_LEFT);

        Label appName = new Label("MyCards!");
        appName.setStyle("-fx-font-size: 42px; -fx-font-weight: bold; -fx-text-fill: white;");
        Label subtitle = new Label("Create, study, and shuffle your flashcards.");
        subtitle.setStyle("-fx-font-size: 17px; -fx-text-fill: #d9ebe5;");
        subtitle.setWrapText(true);
        intro.getChildren().addAll(appName, subtitle);

        TabPane authTabs = new TabPane();
        authTabs.setTabMinWidth(120);
        authTabs.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        authTabs.getTabs().addAll(createLoginTab(message, loginHandler), createRegisterTab(registerHandler));

        StackPane formShell = new StackPane(authTabs);
        formShell.setStyle(UiStyles.cardBoxStyle());
        BorderPane.setMargin(formShell, new Insets(48));

        root.setLeft(intro);
        root.setCenter(formShell);
    }

    public Parent getRoot() {
        return root;
    }

    private Tab createLoginTab(String message, LoginHandler loginHandler) {
        TextField usernameField = new TextField();
        usernameField.setPromptText("Username");
        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Password");
        Label feedback = new Label(message);
        UiStyles.feedback(feedback);
        UiStyles.textField(usernameField);
        UiStyles.textField(passwordField);

        Button loginButton = new Button("Login");
        UiStyles.button(loginButton, "#206b51", "white");
        loginButton.setMaxWidth(Double.MAX_VALUE);
        loginButton.setOnAction(event -> {
            String error = loginHandler.login(usernameField.getText(), passwordField.getText());
            feedback.setText(error == null ? "" : error);
        });
        passwordField.setOnAction(event -> loginButton.fire());

        return new Tab("Login", authForm("Welcome back", usernameField, passwordField, feedback, loginButton));
    }

    private Tab createRegisterTab(RegisterHandler registerHandler) {
        TextField usernameField = new TextField();
        usernameField.setPromptText("3-20 letters, numbers, or underscore");
        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Password");
        PasswordField confirmField = new PasswordField();
        confirmField.setPromptText("Confirm password");
        Label feedback = new Label("");
        UiStyles.feedback(feedback);
        UiStyles.textField(usernameField);
        UiStyles.textField(passwordField);
        UiStyles.textField(confirmField);

        Button registerButton = new Button("Create Account");
        UiStyles.button(registerButton, "#206b51", "white");
        registerButton.setMaxWidth(Double.MAX_VALUE);
        registerButton.setOnAction(event -> {
            String error = registerHandler.register(
                    usernameField.getText(),
                    passwordField.getText(),
                    confirmField.getText()
            );
            feedback.setText(error == null ? "" : error);
        });
        confirmField.setOnAction(event -> registerButton.fire());

        return new Tab("Register", authForm("Start studying", usernameField, passwordField, confirmField, feedback, registerButton));
    }

    private VBox authForm(String title, Region... controls) {
        VBox form = new VBox(14);
        form.setPadding(new Insets(28));
        Label titleLabel = new Label(title);
        UiStyles.heading(titleLabel, 24);
        form.getChildren().add(titleLabel);
        form.getChildren().addAll(controls);
        return form;
    }

    public interface LoginHandler {
        String login(String username, String password);
    }

    public interface RegisterHandler {
        String register(String username, String password, String confirmation);
    }
}
