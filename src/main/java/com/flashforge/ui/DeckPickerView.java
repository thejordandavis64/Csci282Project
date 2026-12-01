package com.flashforge.ui;

import com.flashforge.data.DataManager;
import com.flashforge.model.Deck;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.input.MouseButton;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;

import java.util.function.Consumer;

public class DeckPickerView {
    private String heading;
    private Consumer<Deck> onPick;
    private Runnable onBack;

    public DeckPickerView(String heading, Consumer<Deck> onPick, Runnable onBack) {
        this.heading = heading;
        this.onPick = onPick;
        this.onBack = onBack;
    }

    public Parent getView() {
        Label title = new Label(heading);
        title.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");

        ListView<Deck> deckList = new ListView<>();
        deckList.getItems().addAll(DataManager.loadDecks());
        deckList.setPlaceholder(new Label("No decks yet. Make one in Decks first."));
        deckList.setCellFactory(list -> new ListCell<>() {
            @Override
            protected void updateItem(Deck deck, boolean empty) {
                super.updateItem(deck, empty);
                if (empty || deck == null) {
                    setText(null);
                } else {
                    setText(deck.getName() + "  (" + deck.size() + (deck.size() == 1 ? " card)" : " cards)"));
                }
            }
        });

        Button startButton = new Button("Start");
        startButton.disableProperty().bind(deckList.getSelectionModel().selectedItemProperty().isNull());
        startButton.setOnAction(e -> onPick.accept(deckList.getSelectionModel().getSelectedItem()));

        deckList.setOnMouseClicked(e -> {
            Deck selected = deckList.getSelectionModel().getSelectedItem();
            if (e.getButton() == MouseButton.PRIMARY && e.getClickCount() == 2 && selected != null) {
                onPick.accept(selected);
            }
        });

        Button backButton = new Button("Back");
        backButton.setOnAction(e -> onBack.run());

        HBox buttonBar = new HBox(10, backButton, startButton);

        BorderPane layout = new BorderPane();
        layout.setTop(title);
        layout.setCenter(deckList);
        layout.setBottom(buttonBar);
        layout.setPadding(new Insets(15));
        BorderPane.setMargin(deckList, new Insets(10, 0, 10, 0));
        return layout;
    }
}
