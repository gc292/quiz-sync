package messages;

import java.io.Serializable;

public record QuestionMessage (String question, String[] options, int roundDuration) implements Serializable {

    private static final long serialVersionUID = 1L;
}
