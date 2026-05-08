package model;

import java.util.List;

public record Quiz(String name, List<Question> questions) {

    public int size() {
        return questions.size();
    }
}