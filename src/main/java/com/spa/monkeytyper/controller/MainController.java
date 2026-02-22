package com.spa.monkeytyper.controller;

import com.spa.monkeytyper.model.TypingTestModel;
import com.spa.monkeytyper.model.TypingTestModel.CharResult;
import com.spa.monkeytyper.service.WordGeneratorService;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;
import javafx.scene.text.TextFlow;
import javafx.util.Duration;

import java.net.URL;
import java.util.ResourceBundle;

public class MainController implements Initializable {

    @FXML private TextFlow textFlow;
    @FXML private Label timerLabel;
    @FXML private Label hintLabel;
    @FXML private Label wpmLabel;
    @FXML private Label accuracyLabel;
    @FXML private Label correctCharsLabel;
    @FXML private VBox testPane;
    @FXML private VBox resultsPane;
    @FXML private ComboBox<Integer> durationCombo;

    private final TypingTestModel model = new TypingTestModel();
    private final WordGeneratorService wordGenerator = new WordGeneratorService();

    private Text[] charNodes;

    private Timeline countdownTimeline;
    private int secondsRemaining;
    private int secondsElapsed;

    private static final String COLOR_UNTYPED  = "#646669";
    private static final String COLOR_CORRECT  = "#d1d0c5";
    private static final String COLOR_INCORRECT = "#ca4754";
    private static final String COLOR_CURSOR   = "#e2b714";

    @Override
    public void initialize(URL url, ResourceBundle rb) {

        durationCombo.getItems().addAll(15, 30, 60);
        durationCombo.setValue(30);
        durationCombo.setOnAction(e -> handleRestart());

        startNewTest();


        testPane.setOnKeyTyped(this::handleKeyTyped);
        testPane.setOnKeyPressed(this::handleKeyPressed);

        testPane.setFocusTraversable(true);
        testPane.requestFocus();
    }

    private void startNewTest() {
        int duration = durationCombo.getValue() != null ? durationCombo.getValue() : 30;

        String text = wordGenerator.generateTextForDuration(duration);

        model.reset(text, duration);

        buildTextFlow(text);

        secondsRemaining = duration;
        secondsElapsed = 0;
        timerLabel.setText(String.valueOf(secondsRemaining));

        if (countdownTimeline != null) {
            countdownTimeline.stop();
        }

        showTestPane();
        hintLabel.setVisible(true);

        testPane.requestFocus();
    }

    private void buildTextFlow(String text) {
        textFlow.getChildren().clear();
        charNodes = new Text[text.length()];

        for (int i = 0; i < text.length(); i++) {
            Text charNode = new Text(String.valueOf(text.charAt(i)));
            charNode.setStyle(
                    "-fx-font-size: 28px;" +
                            "-fx-font-family: 'Roboto Mono', monospace;" +
                            "-fx-fill: " + COLOR_UNTYPED + ";"
            );
            charNodes[i] = charNode;
            textFlow.getChildren().add(charNode);
        }

        highlightCursor(0);
    }

    private void handleKeyTyped(KeyEvent event) {
        String character = event.getCharacter();

        if (character.isEmpty() || character.charAt(0) < 32) return;

        if (!model.isStarted()) {
            hintLabel.setVisible(false);
            startCountdown();
        }

        char typed = character.charAt(0);
        int posBefore = model.getCursorPosition();
        CharResult result = model.processChar(typed);

        if (result == CharResult.IGNORED) return;

        updateCharStyle(posBefore, result);

        if (model.isCompleted()) {
            finishTest();
            return;
        }

        highlightCursor(model.getCursorPosition());
    }
    private void handleKeyPressed(KeyEvent event) {
        if (event.getCode() == KeyCode.BACK_SPACE) {
            handleBackspace();
            event.consume();
        } else if (event.getCode() == KeyCode.ESCAPE) {
            handleRestart();
        }
    }

    private void handleBackspace() {
        if (!model.isStarted() || model.isFinished()) return;

        int posBefore = model.getCursorPosition();
        boolean success = model.processBackspace();

        if (!success) return;

        resetCharStyle(model.getCursorPosition());

        if (posBefore < charNodes.length) {
            resetCharStyle(posBefore);
        }

        highlightCursor(model.getCursorPosition());
    }

    private void updateCharStyle(int index, CharResult result) {
        if (index >= charNodes.length) return;

        String color = (result == CharResult.CORRECT) ? COLOR_CORRECT : COLOR_INCORRECT;
        charNodes[index].setStyle(
                "-fx-font-size: 28px;" +
                        "-fx-font-family: 'Roboto Mono', monospace;" +
                        "-fx-fill: " + color + ";" +
                        (result == CharResult.INCORRECT
                                ? "-fx-underline: true;"
                                : "-fx-underline: false;")
        );
    }

    private void highlightCursor(int index) {
        if (index >= charNodes.length) return;

        Text cursorNode = charNodes[index];
        cursorNode.setStyle(
                "-fx-font-size: 28px;" +
                        "-fx-font-family: 'Roboto Mono', monospace;" +
                        "-fx-fill: " + COLOR_CURSOR + ";" +
                        "-fx-font-weight: bold;"
        );
    }

    private void resetCharStyle(int index) {
        if (index >= charNodes.length) return;
        charNodes[index].setStyle(
                "-fx-font-size: 28px;" +
                        "-fx-font-family: 'Roboto Mono', monospace;" +
                        "-fx-fill: " + COLOR_UNTYPED + ";"
        );
    }

    private void startCountdown() {
        countdownTimeline = new Timeline(
                new KeyFrame(Duration.seconds(1), event -> {
                    secondsRemaining--;
                    secondsElapsed++;
                    timerLabel.setText(String.valueOf(secondsRemaining));

                    if (secondsRemaining <= 5) {
                        timerLabel.setStyle("-fx-text-fill: #ca4754;");
                    } else {
                        timerLabel.setStyle("-fx-text-fill: #e2b714;");
                    }

                    if (secondsRemaining <= 0) {
                        finishTest();
                    }
                })
        );

        countdownTimeline.setCycleCount(Timeline.INDEFINITE);
        countdownTimeline.play();
    }

    private void finishTest() {
        if (model.isFinished()) return;

        model.setFinished(true);

        if (countdownTimeline != null) {
            countdownTimeline.stop();
        }

        int elapsed = model.getDurationSeconds() - secondsRemaining;
        int actualElapsed = (elapsed > 0) ? elapsed : model.getDurationSeconds();

        int wpm = model.calculateWpm(actualElapsed);
        double accuracy = model.calculateAccuracy();
        int correctChars = model.getCorrectChars();

        wpmLabel.setText(String.valueOf(wpm));
        accuracyLabel.setText(String.format("%.1f%%", accuracy));
        correctCharsLabel.setText(String.valueOf(correctChars));

        showResultsPane();
    }

    private void showTestPane() {
        testPane.setVisible(true);
        testPane.setManaged(true);
        resultsPane.setVisible(false);
        resultsPane.setManaged(false);
        timerLabel.setStyle("-fx-text-fill: #e2b714;");
    }

    private void showResultsPane() {
        testPane.setVisible(false);
        testPane.setManaged(false);
        resultsPane.setVisible(true);
        resultsPane.setManaged(true);
    }

    @FXML
    private void handleRestart() {
        startNewTest();
    }
}