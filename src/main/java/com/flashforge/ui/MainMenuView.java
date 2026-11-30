package com.flashforge.ui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;


public class MainMenuView {
    private Runnable onDecks;
    private Runnable onStudy;
    private Runnable onQuiz;
    private Runnable onHistory;

public MainMenuView(Runnable onDecks, Runnable onHistory, Runnable onQuiz, Runnable onStudy){
    this.onDecks = onDecks;
    this.onHistory = onHistory;
    this.onQuiz = onQuiz;
    this.onStudy = onStudy;
}

public Parent getView(){
    Label title = new Label("Flashforge");

    Button decksButton = new Button("Decks");
    decksButton.setOnAction(e -> onDecks.run());

    Button studyButton = new Button("Study");
    studyButton.setOnAction(e -> onStudy.run());

    Button quizButton = new Button("Quiz");
    quizButton.setOnAction(e -> onQuiz.run());

    Button historyButton = new Button("History");
    historyButton.setOnAction(e -> onHistory.run());

    VBox layout = new VBox(15, title, decksButton, studyButton, quizButton, historyButton);
    layout.setAlignment(Pos.CENTER);
    layout.setPadding(new Insets(30));
    return layout;
}

}
