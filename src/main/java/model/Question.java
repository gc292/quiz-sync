package model;

import java.util.List;

public record Question(String question, int correct, int points, List<String> options) {
}