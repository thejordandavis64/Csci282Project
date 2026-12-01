package com.flashforge.ui;

import com.flashforge.model.Deck;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;


public class ResultsView {
    private Deck deck;
    private int score;
    private int total;
    private Runnable onMenu;
    private Runnable onRetry;

    public ResultsView(Deck deck, int score, int total, Runnable onMenu, Runnable onRetry) {
        this.deck = deck;
        this.score = score;
        this.total = total;
        this.onMenu = onMenu;
        this.onRetry = onRetry;
    }


    public Parent getView() {
        Label title = new Label("Quiz Complete!");
        title.setStyle("-fx-font-size: 24px; -fx-font-weight: bold;");

        Label deckLabel = new Label(deck.getName());

        Label scoreLabel = new Label("Score: " + score + " / " + total);
        scoreLabel.setStyle("-fx-font-size: 20px;");

        int percent = 0;
        if (total > 0) {
            percent = Math.round(score * 100f / total);
        }
        Label percentLabel = new Label(percent + "%");
        percentLabel.setStyle("-fx-font-size: 18px;");

        Label messageLabel = new Label(getMessage(percent));

        Button retryButton = new Button("Try Again");
        retryButton.setOnAction(e -> onRetry.run());

        Button menuButton = new Button("Back to Menu");
        menuButton.setOnAction(e -> onMenu.run());

        HBox buttons = new HBox(10, retryButton, menuButton);
        buttons.setAlignment(Pos.CENTER);

        VBox layout = new VBox(15, title, deckLabel, scoreLabel, percentLabel, messageLabel, buttons);
        layout.setAlignment(Pos.CENTER);
        layout.setPadding(new Insets(30));
        return layout;
    }


    private String getMessage(int percent) {
        if (percent == 100) {
            return "Perfect score!";
        } else if (percent >= 80) {
            return "Great job!";
        } else if (percent >= 60) {
            return "Not bad, keep studying.";
        } else {
            return "Try studying the deck again, then retake the quiz.";
        }
    }
}
