package com.mycards.flashcards.ui;

import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;

final class UiStyles {
    private UiStyles() {
    }

    static void heading(Label label, int size) {
        label.setStyle("-fx-font-size: " + size + "px; -fx-font-weight: bold; -fx-text-fill: #20352d;");
    }

    static void caption(Label label) {
        label.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: #5d6e66;");
    }

    static void muted(Label label) {
        label.setStyle("-fx-font-size: 13px; -fx-text-fill: #67776f;");
    }

    static void feedback(Label label) {
        label.setMinHeight(28);
        label.setStyle("-fx-font-size: 13px; -fx-text-fill: #b13b3b;");
    }

    static void textField(TextField textField) {
        textField.setStyle(inputStyle());
    }

    static void textArea(TextArea textArea) {
        textArea.setStyle(inputStyle());
    }

    static void button(Button button, String background, String textColor) {
        button.setStyle("-fx-background-color: " + background + "; -fx-text-fill: " + textColor + "; "
                + "-fx-font-weight: bold; -fx-background-radius: 7; -fx-padding: 10 14;");
    }

    static String appBackgroundStyle() {
        return "-fx-font-family: 'Segoe UI', Arial, sans-serif; -fx-background-color: #f4f7f5;";
    }

    static String authBackgroundStyle() {
        return "-fx-font-family: 'Segoe UI', Arial, sans-serif; -fx-background-color: #eef5f1;";
    }

    static String cardBoxStyle() {
        return "-fx-background-color: white; -fx-background-radius: 8; -fx-border-color: #dce5e0; "
                + "-fx-border-radius: 8; -fx-effect: dropshadow(gaussian, rgba(28, 49, 40, 0.12), 18, 0.2, 0, 6);";
    }

    private static String inputStyle() {
        return "-fx-background-color: #fbfdfc; -fx-border-color: #ccd9d3; "
                + "-fx-border-radius: 7; -fx-background-radius: 7; -fx-padding: 9; -fx-font-size: 14px;";
    }
}
