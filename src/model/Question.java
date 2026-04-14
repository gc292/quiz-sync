package model;
public class Question {
    private String question;
    private int correct;
    private int points;
    private String[] options;

    public String getQuestion() {
        return question;
    }

    public int getCorrect() {
        return correct;
    }

    public int getPoints() {
        return points;
    }

    public String[] getOptions() {
        return options;
    }
}