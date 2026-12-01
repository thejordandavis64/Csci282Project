package com.flashforge.ui;

import com.flashforge.data.DataManager;
import com.flashforge.model.Deck;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextInputDialog;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;

import java.util.ArrayList;
import java.util.Optional;

// Screen for creating, renaming and deleting decks.
public class DeckManagerView {
    private Runnable onBack;
    private ArrayList<Deck> decks;
    private ObservableList<Deck> deckItems;
    private ListView<Deck> deckList;

    public DeckManagerView(Runnable onBack) {
        this.onBack = onBack;
        this.decks = DataManager.loadDecks();
        // Changes to deckItems also change the decks list
        this.deckItems = FXCollections.observableList(decks);
    }

    public Parent getView() {
        deckList = new ListView<>(deckItems);

        Label title = new Label("My Decks");
        title.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");

        Button newButton = new Button("New Deck");
        Button renameButton = new Button("Rename");
        Button deleteButton = new Button("Delete");
        Button openButton = new Button("Open Deck");
        Button backButton = new Button("Back to Menu");
        HBox buttonBar = new HBox(10, newButton, renameButton, deleteButton, openButton, backButton);

        // Gray out buttons that need a selected deck
        renameButton.disableProperty().bind(
                deckList.getSelectionModel().selectedItemProperty().isNull());
        deleteButton.disableProperty().bind(
                deckList.getSelectionModel().selectedItemProperty().isNull());
        openButton.disableProperty().bind(
                deckList.getSelectionModel().selectedItemProperty().isNull());

        newButton.setOnAction(e -> createDeck());
        renameButton.setOnAction(e -> renameDeck());
        deleteButton.setOnAction(e -> deleteDeck());
        openButton.setOnAction(e -> openDeck());
        backButton.setOnAction(e -> onBack.run());

        BorderPane root = new BorderPane();
        root.setTop(title);
        root.setCenter(deckList);
        root.setBottom(buttonBar);
        root.setPadding(new Insets(15));
        BorderPane.setMargin(deckList, new Insets(10, 0, 10, 0));
        return root;
    }

    private void createDeck() {
        String name = askForName("New Deck", "Enter a name for the new deck:", "");
        if (name != null) {
            deckItems.add(new Deck(name));
            DataManager.saveDecks(decks);
        }
    }

    private void renameDeck() {
        Deck deck = deckList.getSelectionModel().getSelectedItem();
        if (deck == null) return;
        String name = askForName("Rename Deck", "Enter a new name:", deck.getName());
        if (name != null) {
            deck.setName(name);
            deckList.refresh();
            DataManager.saveDecks(decks);
        }
    }

    private void deleteDeck() {
        int index = deckList.getSelectionModel().getSelectedIndex();
        if (index < 0) return;
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "Delete \"" + deckItems.get(index).getName() + "\"? This cannot be undone.",
                ButtonType.YES, ButtonType.NO);
        confirm.setHeaderText("Confirm Delete");
        Optional<ButtonType> result = confirm.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.YES) {
            deckItems.remove(index);
            DataManager.saveDecks(decks);
        }
    }

    // Placeholder until the card editor screen exists
    private void openDeck() {
        Deck deck = deckList.getSelectionModel().getSelectedItem();
        if (deck == null) return;
        Alert info = new Alert(Alert.AlertType.INFORMATION,
                "Card list for \"" + deck.getName() + "\" coming soon!");
        info.showAndWait();
    }

    // Asks until the name is valid. Returns null if the user cancels.
    private String askForName(String title, String prompt, String initial) {
        String text = initial;
        while (true) {
            TextInputDialog dialog = new TextInputDialog(text);
            dialog.setTitle(title);
            dialog.setHeaderText(prompt);
            Optional<String> result = dialog.showAndWait();

            if (result.isEmpty()) {
                return null;
            }

            String name = result.get().trim();
            text = name;

            if (name.isEmpty()) {
                showError("The deck name can't be blank.");
            } else if (isDuplicate(name, initial)) {
                showError("A deck named \"" + name + "\" already exists.");
            } else {
                return name;
            }
        }
    }

    private boolean isDuplicate(String name, String currentName) {
        if (name.equalsIgnoreCase(currentName)) return false;
        for (Deck deck : decks) {
            if (deck.getName().equalsIgnoreCase(name)) return true;
        }
        return false;
    }

    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR, message);
        alert.setHeaderText("Invalid name");
        alert.showAndWait();
    }
}
