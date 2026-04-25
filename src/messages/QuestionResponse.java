package messages;

import java.io.Serializable;

public record QuestionResponse(int answerIndex) implements Serializable {
}
