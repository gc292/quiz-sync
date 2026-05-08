package messages;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

public record QuestionMessage(String question, List<String> options, int roundDuration) implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;
}