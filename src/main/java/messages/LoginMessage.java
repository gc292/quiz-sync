package messages;

import java.io.Serial;
import java.io.Serializable;

public record LoginMessage(String game, String team, String username) implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;
}
