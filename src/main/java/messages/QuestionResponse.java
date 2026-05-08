package messages;

import java.io.Serial;
import java.io.Serializable;

public record QuestionResponse(int answerIndex) implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;
}