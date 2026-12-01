package com.flashforge.ui;

import com.flashforge.data.DataManager;
import com.flashforge.model.Deck;
import com.flashforge.model.Flashcard;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.util.ArrayList;
import java.util.Optional;

// Screen for adding, editing and deleting the cards in one deck.
public class CardEditorView {
    private static final int MAX_OPTIONS = 4;

    private ArrayList<Deck> decks;   // every deck, needed for saving
    private Deck deck;               // the deck being edited
    private Runnable onBack;

    private ObservableList<Flashcard> cardItems;
    private ListView<Flashcard> cardList;
    private TextField questionField;
    private TextField answerField;
    private TextField[] optionFields;
    private ComboBox<String> correctBox;

    public CardEditorView(ArrayList<Deck> decks, Deck deck, Runnable onBack) {
        this.decks = decks;
        this.deck = deck;
        this.onBack = onBack;
        this.cardItems = FXCollections.observableArrayList(deck.getCards());
    }

    public Parent getView() {
        Label title = new Label("Cards in: " + deck.getName());
        title.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");

        cardList = new ListView<>(cardItems);
        cardList.setPrefHeight(150);

        questionField = new TextField();
        questionField.setPromptText("Question");
        answerField = new TextField();
        answerField.setPromptText("Answer (can be blank for multiple choice)");

        VBox form = new VBox(6, new Label("Question"), questionField,
                new Label("Answer"), answerField,
                new Label("Multiple choice options (leave blank for a flip card)"));

        optionFields = new TextField[MAX_OPTIONS];
        correctBox = new ComboBox<>();
        for (int i = 0; i < MAX_OPTIONS; i++) {
            optionFields[i] = new TextField();
            optionFields[i].setPromptText("Option " + (i + 1));
            form.getChildren().add(optionFields[i]);
            correctBox.getItems().add("Option " + (i + 1));
        }
        form.getChildren().addAll(new Label("Correct option"), correctBox);

        Button addButton = new Button("Add Card");
        Button updateButton = new Button("Update");
        Button deleteButton = new Button("Delete");
        Button clearButton = new Button("Clear");
        Button backButton = new Button("Back to Decks");

        // Update and Delete need a selected card
        updateButton.disableProperty().bind(
                cardList.getSelectionModel().selectedItemProperty().isNull());
        deleteButton.disableProperty().bind(
                cardList.getSelectionModel().selectedItemProperty().isNull());

        addButton.setOnAction(e -> addCard());
        updateButton.setOnAction(e -> updateCard());
        deleteButton.setOnAction(e -> deleteCard());
        clearButton.setOnAction(e -> clearForm());
        backButton.setOnAction(e -> onBack.run());

        // Clicking a card fills in the form
        cardList.getSelectionModel().selectedItemProperty().addListener((obs, oldCard, newCard) -> {
            if (newCard != null) {
                fillForm(newCard);
            }
        });

        HBox buttons = new HBox(10, addButton, updateButton, deleteButton, clearButton, backButton);

        VBox layout = new VBox(10, title, cardList, form, buttons);
        layout.setPadding(new Insets(15));
        return layout;
    }

    private void addCard() {
        Flashcard card = readForm();
        if (card == null) return;
        deck.addCard(card);
        cardItems.add(card);
        DataManager.saveDecks(decks);
        clearForm();
    }

    private void updateCard() {
        Flashcard selected = cardList.getSelectionModel().getSelectedItem();
        if (selected == null) return;
        Flashcard edited = readForm();
        if (edited == null) return;
        selected.setQuestion(edited.getQuestion());
        selected.setAnswer(edited.getAnswer());
        selected.setOptions(edited.getOptions(), edited.getCorrectIndex());
        cardList.refresh();
        DataManager.saveDecks(decks);
    }

    private void deleteCard() {
        int index = cardList.getSelectionModel().getSelectedIndex();
        if (index < 0) return;
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "Delete this card? This cannot be undone.", ButtonType.YES, ButtonType.NO);
        confirm.setHeaderText("Confirm Delete");
        Optional<ButtonType> result = confirm.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.YES) {
            deck.removeCard(index);
            cardItems.remove(index);
            DataManager.saveDecks(decks);
            clearForm();
        }
    }

    // Builds a card from the form. Shows a warning and returns null if something is wrong.
    private Flashcard readForm() {
        String question = questionField.getText().trim();
        String answer = answerField.getText().trim();
        if (question.isEmpty()) {
            showError("The question can't be blank.");
            return null;
        }

        // Collect the filled-in options and find where the correct one ends up
        ArrayList<String> options = new ArrayList<>();
        int chosen = correctBox.getSelectionModel().getSelectedIndex();
        int correctIndex = -1;
        for (int i = 0; i < MAX_OPTIONS; i++) {
            String option = optionFields[i].getText().trim();
            if (option.isEmpty()) continue;
            if (options.contains(option)) {
                showError("Two options are the same.");
                return null;
            }
            if (i == chosen) {
                correctIndex = options.size();
            }
            options.add(option);
        }

        if (options.isEmpty()) {
            if (answer.isEmpty()) {
                showError("A flip card needs an answer.");
                return null;
            }
            return new Flashcard(question, answer);
        }
        if (options.size() < 2) {
            showError("Multiple choice needs at least 2 options.");
            return null;
        }
        if (correctIndex == -1) {
            showError("Pick a correct option that isn't blank.");
            return null;
        }
        if (answer.isEmpty()) {
            answer = options.get(correctIndex);
        }
        return new Flashcard(question, answer, options, correctIndex);
    }

    private void fillForm(Flashcard card) {
        questionField.setText(card.getQuestion());
        answerField.setText(card.getAnswer());
        ArrayList<String> options = card.getOptions();
        for (int i = 0; i < MAX_OPTIONS; i++) {
            optionFields[i].setText(i < options.size() ? options.get(i) : "");
        }
        if (card.getCorrectIndex() >= 0 && card.getCorrectIndex() < MAX_OPTIONS) {
            correctBox.getSelectionModel().select(card.getCorrectIndex());
        } else {
            correctBox.getSelectionModel().clearSelection();
        }
    }

    private void clearForm() {
        cardList.getSelectionModel().clearSelection();
        questionField.clear();
        answerField.clear();
        for (TextField field : optionFields) {
            field.clear();
        }
        correctBox.getSelectionModel().clearSelection();
    }

    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR, message);
        alert.setHeaderText("Invalid card");
        alert.showAndWait();
    }
}
