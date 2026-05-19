package messages;

import java.io.Serial;
import java.io.Serializable;

public record GameOverMessage(ScoreboardMessage finalScoreboard) implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;
}