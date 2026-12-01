package com.flashforge.ui;

import com.flashforge.model.Deck;
import com.flashforge.model.Flashcard;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.util.ArrayList;


public class StudyView {
    private Deck deck;
    private Runnable onBack;
    private ArrayList<Flashcard> cards;
    private int currentIndex;
    private boolean showingAnswer;

    private Label progressLabel;
    private Label sideLabel;
    private Label cardLabel;
    private Button flipButton;
    private Button previousButton;
    private Button nextButton;

    public StudyView(Deck deck, Runnable onBack) {
        this.deck = deck;
        this.onBack = onBack;
        this.cards = deck.getCards();
        this.currentIndex = 0;
        this.showingAnswer = false;
    }


    public Parent getView() {
        Label title = new Label("Study: " + deck.getName());
        title.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");

        progressLabel = new Label();

        sideLabel = new Label();
        sideLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: gray;");

        cardLabel = new Label();
        cardLabel.setWrapText(true);
        cardLabel.setStyle("-fx-font-size: 18px;");


        VBox cardBox = new VBox(10, sideLabel, cardLabel);
        cardBox.setAlignment(Pos.CENTER);
        cardBox.setPadding(new Insets(20));
        cardBox.setPrefHeight(160);
        cardBox.setStyle("-fx-border-color: gray; -fx-border-radius: 8; -fx-background-radius: 8;"
                + " -fx-background-color: white;");

        flipButton = new Button("Flip");
        flipButton.setOnAction(e -> flipCard());

        previousButton = new Button("Previous");
        previousButton.setOnAction(e -> showPrevious());

        nextButton = new Button("Next");
        nextButton.setOnAction(e -> showNext());

        HBox navButtons = new HBox(10, previousButton, flipButton, nextButton);
        navButtons.setAlignment(Pos.CENTER);

        Button backButton = new Button("Back to Menu");
        backButton.setOnAction(e -> onBack.run());

        VBox layout = new VBox(15, title, progressLabel, cardBox, navButtons, backButton);
        layout.setAlignment(Pos.CENTER);
        layout.setPadding(new Insets(30));

        updateCard();
        return layout;
    }


    private void flipCard() {
        if (cards.isEmpty()) {
            return;
        }
        showingAnswer = !showingAnswer;
        updateCard();
    }


    private void showNext() {
        if (currentIndex < cards.size() - 1) {
            currentIndex++;
            showingAnswer = false;
            updateCard();
        }
    }

    private void showPrevious() {
        if (currentIndex > 0) {
            currentIndex--;
            showingAnswer = false;
            updateCard();
        }
    }

    private void updateCard() {

        if (cards.isEmpty()) {
            progressLabel.setText("");
            sideLabel.setText("");
            cardLabel.setText("This deck has no cards yet.");
            flipButton.setDisable(true);
            previousButton.setDisable(true);
            nextButton.setDisable(true);
            return;
        }

        Flashcard card = cards.get(currentIndex);
        progressLabel.setText("Card " + (currentIndex + 1) + " of " + cards.size());

        if (showingAnswer) {
            sideLabel.setText("Answer");
            cardLabel.setText(card.getAnswer());
        } else {
            sideLabel.setText("Question");
            cardLabel.setText(card.getQuestion());
        }

        previousButton.setDisable(currentIndex == 0);
        nextButton.setDisable(currentIndex == cards.size() - 1);
    }
}