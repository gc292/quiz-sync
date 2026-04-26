package model;

import java.util.List;

public record Quiz(String name, List<Question> questions) {

    private static final long serialVersionUID = 1L;

}