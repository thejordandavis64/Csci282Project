package com.flashforge.ui;

import com.flashforge.App;
import com.flashforge.data.DataManager;
import com.flashforge.model.Deck;
import com.flashforge.model.Flashcard;
import com.flashforge.model.QuizResult;
import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.RadioButton;
import javafx.scene.control.Toggle;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;


public class QuizView {
    private static final int SECONDS_PER_QUESTION = 20;

    private Deck deck;
    private Runnable onBack;
    private ArrayList<Flashcard> questions;
    private int currentIndex;
    private int score;
    private int secondsLeft;

    private Label questionNumberLabel;
    private Label questionLabel;
    private Label timerLabel;
    private ProgressBar progressBar;
    private VBox optionsBox;
    private ToggleGroup optionsGroup;
    private Button submitButton;
    private Timeline timer;

    public QuizView(Deck deck, Runnable onBack) {
        this.deck = deck;
        this.onBack = onBack;
        this.currentIndex = 0;
        this.score = 0;


        questions = new ArrayList<>();
        for (Flashcard card : deck.getCards()) {
            if (card.isMultipleChoice()) {
                questions.add(card);
            }
        }
        Collections.shuffle(questions);
    }


    public Parent getView() {
        Label title = new Label("Quiz: " + deck.getName());
        title.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");

        Button backButton = new Button("Quit Quiz");
        backButton.setOnAction(e -> {
            stopTimer();
            onBack.run();
        });


        if (questions.isEmpty()) {
            Label message = new Label("This deck has no multiple-choice questions yet.");
            VBox emptyLayout = new VBox(15, title, message, backButton);
            emptyLayout.setAlignment(Pos.CENTER);
            emptyLayout.setPadding(new Insets(30));
            return emptyLayout;
        }

        questionNumberLabel = new Label();
        timerLabel = new Label();

        progressBar = new ProgressBar(0);
        progressBar.setMaxWidth(Double.MAX_VALUE);

        questionLabel = new Label();
        questionLabel.setWrapText(true);
        questionLabel.setStyle("-fx-font-size: 18px;");

        optionsBox = new VBox(8);
        optionsGroup = new ToggleGroup();

        submitButton = new Button("Submit");
        submitButton.setOnAction(e -> submitAnswer());


        timer = new Timeline(new KeyFrame(Duration.seconds(1), e -> tick()));
        timer.setCycleCount(Animation.INDEFINITE);

        VBox layout = new VBox(12, title, questionNumberLabel, progressBar, timerLabel,
                questionLabel, optionsBox, submitButton, backButton);
        layout.setAlignment(Pos.CENTER_LEFT);
        layout.setPadding(new Insets(30));

        showQuestion();
        return layout;
    }


    private void showQuestion() {
        Flashcard card = questions.get(currentIndex);

        questionNumberLabel.setText("Question " + (currentIndex + 1) + " of " + questions.size());
        progressBar.setProgress((double) currentIndex / questions.size());
        questionLabel.setText(card.getQuestion());


        optionsBox.getChildren().clear();
        optionsGroup = new ToggleGroup();
        ArrayList<String> options = card.getOptions();
        for (int i = 0; i < options.size(); i++) {
            RadioButton radio = new RadioButton(options.get(i));
            radio.setToggleGroup(optionsGroup);
            radio.setUserData(i);
            optionsBox.getChildren().add(radio);
        }

        if (currentIndex == questions.size() - 1) {
            submitButton.setText("Finish");
        } else {
            submitButton.setText("Submit");
        }

        secondsLeft = SECONDS_PER_QUESTION;
        updateTimerLabel();
        timer.playFromStart();
    }


    private void submitAnswer() {
        Toggle selected = optionsGroup.getSelectedToggle();
        if (selected == null) {
            Alert alert = new Alert(Alert.AlertType.WARNING, "Please pick an answer first.");
            alert.showAndWait();
            return;
        }

        int chosenIndex = (int) selected.getUserData();
        if (questions.get(currentIndex).isCorrect(chosenIndex)) {
            score++;
        }
        nextQuestion();
    }


    private void tick() {
        secondsLeft--;
        updateTimerLabel();
        if (secondsLeft <= 0) {
            nextQuestion();
        }
    }

    private void updateTimerLabel() {
        timerLabel.setText("Time left: " + secondsLeft + "s");
        if (secondsLeft <= 5) {
            timerLabel.setStyle("-fx-text-fill: red;");
        } else {
            timerLabel.setStyle("-fx-text-fill: black;");
        }
    }

    private void nextQuestion() {
        currentIndex++;
        if (currentIndex >= questions.size()) {
            finishQuiz();
        } else {
            showQuestion();
        }
    }


    private void finishQuiz() {
        stopTimer();
        DataManager.saveResult(new QuizResult(deck.getName(), score, questions.size(), LocalDate.now()));
        App.showResults(deck, score, questions.size());
    }

    private void stopTimer() {
        if (timer != null) {
            timer.stop();
        }
    }
}