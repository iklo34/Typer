package com.spa.monkeytyper.model;

public class TypingTestModel {

    private String targetText = "";
    private int cursorPosition = 0;
    private int correctChars = 0;
    private int incorrectChars = 0;
    private int totalKeystrokes = 0;

    private boolean started = false;
    private boolean finished = false;
    private int durationSeconds = 30;

    public void reset(String newText, int durationSeconds) {
        this.targetText = newText;
        this.durationSeconds = durationSeconds;
        this.cursorPosition = 0;
        this.correctChars = 0;
        this.incorrectChars = 0;
        this.totalKeystrokes = 0;
        this.started = false;
        this.finished = false;
    }

    public CharResult processChar(char typedChar) {
        if (finished || cursorPosition >= targetText.length()) {
            return CharResult.IGNORED;
        }

        if (!started) started = true;

        totalKeystrokes++;
        char expected = targetText.charAt(cursorPosition);

        if (typedChar == expected) {
            correctChars++;
            cursorPosition++;
            return CharResult.CORRECT;
        } else {
            incorrectChars++;
            cursorPosition++;
            return CharResult.INCORRECT;
        }
    }


    public boolean processBackspace() {
        if (finished || cursorPosition == 0) return false;

        cursorPosition--;
        return true;
    }


    public int calculateWpm(int secondsElapsed) {
        if (secondsElapsed == 0) return 0;
        double minutes = secondsElapsed / 60.0;
        return (int) (correctChars / 5.0 / minutes);
    }

    public double calculateAccuracy() {
        if (totalKeystrokes == 0) return 100.0;
        return (correctChars / (double) totalKeystrokes) * 100.0;
    }

    public String getTargetText() { return targetText; }
    public int getCursorPosition() { return cursorPosition; }
    public int getCorrectChars() { return correctChars; }
    public int getIncorrectChars() { return incorrectChars; }
    public boolean isStarted() { return started; }
    public boolean isFinished() { return finished; }
    public int getDurationSeconds() { return durationSeconds; }
    public void setFinished(boolean finished) { this.finished = finished; }

    public boolean isCompleted() {
        return cursorPosition >= targetText.length();
    }

    public enum CharResult {
        CORRECT,
        INCORRECT,
        IGNORED
    }
}