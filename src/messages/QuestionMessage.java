package messages;

import java.io.Serializable;

public record QuestionMessage (String question, String[] options, int roundDuration) implements Serializable {
}
