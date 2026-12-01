 package com.flashforge.ui;

import com.flashforge.data.DataManager;
import com.flashforge.model.QuizResult;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;

import java.util.ArrayList;
import java.util.Collections;


 public class HistoryView {
    private Runnable onBack;

public HistoryView(Runnable onBack){
    this.onBack = onBack;
}

public Parent getView(){
    Label title = new Label("Quiz History");
    title.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");
    ListView<QuizResult> historyList = new ListView<>();
    ArrayList<QuizResult> results = DataManager.getHistory();
    Collections.reverse(results);
    historyList.getItems().addAll(results);
    historyList.setPlaceholder(new Label("No quizzes taken yet"));

    Button backButton = new Button("Back");
    backButton.setOnAction(e -> onBack.run());

    BorderPane layout = new BorderPane();

    layout.setTop(title);
    layout.setCenter(historyList);
    layout.setBottom(backButton);

    layout.setPadding(new Insets(15));
    BorderPane.setMargin(historyList, new Insets(10, 0, 10, 0));





    return layout;
}

}
