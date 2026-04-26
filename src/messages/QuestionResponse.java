package messages;

import java.io.Serializable;

public record QuestionResponse(int answerIndex) implements Serializable {

    private static final long serialVersionUID = 1L;
}
