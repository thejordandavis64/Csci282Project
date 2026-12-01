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

public MainMenuView(Runnable onDecks, Runnable onStudy, Runnable onQuiz, Runnable onHistory){
    this.onDecks = onDecks;
    this.onStudy = onStudy;
    this.onQuiz = onQuiz;
    this.onHistory = onHistory;
}

public Parent getView(){
    Label title = new Label("FlashForge");
    title.setStyle("-fx-font-size: 26px; -fx-font-weight: bold;");

    Button decksButton = new Button("Decks");
    decksButton.setOnAction(e -> onDecks.run());

    Button studyButton = new Button("Study");
    studyButton.setOnAction(e -> onStudy.run());

    Button quizButton = new Button("Quiz");
    quizButton.setOnAction(e -> onQuiz.run());

    Button historyButton = new Button("History");
    historyButton.setOnAction(e -> onHistory.run());

    for (Button b : new Button[]{decksButton, studyButton, quizButton, historyButton}) {
        b.setPrefWidth(160);
    }

    VBox layout = new VBox(15, title, decksButton, studyButton, quizButton, historyButton);
    layout.setAlignment(Pos.CENTER);
    layout.setPadding(new Insets(30));
    return layout;
}

}
