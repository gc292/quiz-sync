package model;

public record Question(String question, int correct, int points, String[] options) {

    private static final long serialVersionUID = 1L;

}