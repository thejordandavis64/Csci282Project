package com.flashforge;

import com.flashforge.ui.CardEditorView;
import com.flashforge.model.Deck;
import com.flashforge.ui.DeckManagerView;
import com.flashforge.ui.DeckPickerView;
import com.flashforge.ui.HistoryView;
import com.flashforge.ui.MainMenuView;
import com.flashforge.ui.QuizView;
import com.flashforge.ui.ResultsView;
import com.flashforge.ui.StudyView;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;
import java.util.ArrayList;
import java.util.function.Consumer;

// Entry point. Holds the Stage and switches between screens.
public class App extends Application {
    private static Stage stage;

    @Override
    public void start(Stage primaryStage) {
        stage = primaryStage;
        stage.setTitle("FlashForge");
        showMainMenu();
        stage.show();
    }

    public static void showMainMenu() {
        MainMenuView menu = new MainMenuView(
                () -> showDeckManager(),
                () -> showDeckPicker("Pick a deck to study", deck -> showStudy(deck)),
                () -> showDeckPicker("Pick a deck to quiz on", deck -> showQuiz(deck)),
                () -> showHistory());
        stage.setScene(new Scene(menu.getView(), 500, 400));
    }

    public static void showDeckManager() {
        DeckManagerView manager = new DeckManagerView(() -> showMainMenu());
        stage.setScene(new Scene(manager.getView(), 500, 400));
    }
    public static void showCardEditor(ArrayList<Deck> decks, Deck deck) {
        CardEditorView editor = new CardEditorView(decks, deck, () -> showDeckManager());
        stage.setScene(new Scene(editor.getView(), 500, 650));
    }
    public static void showHistory() {
        HistoryView history = new HistoryView(() -> showMainMenu());
        stage.setScene(new Scene(history.getView(), 500, 400));
    }

    public static void showDeckPicker(String heading, Consumer<Deck> onPick) {
        DeckPickerView picker = new DeckPickerView(heading, onPick, () -> showMainMenu());
        stage.setScene(new Scene(picker.getView(), 500, 400));
    }

    public static void showStudy(Deck deck) {
        StudyView study = new StudyView(deck, () -> showMainMenu());
        stage.setScene(new Scene(study.getView(), 500, 400));
    }

    public static void showQuiz(Deck deck) {
        QuizView quiz = new QuizView(deck, () -> showMainMenu());
        stage.setScene(new Scene(quiz.getView(), 500, 450));
    }

    public static void showResults(Deck deck, int score, int total) {
        ResultsView results = new ResultsView(deck, score, total,
                () -> showMainMenu(),
                () -> showQuiz(deck));
        stage.setScene(new Scene(results.getView(), 500, 400));
    }

    public static void main(String[] args) {
        launch(args);
    }
}