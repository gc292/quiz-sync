package messages;

import java.io.Serializable;
import java.util.List;

public record ScoreboardMessage(List<Row> rows) implements Serializable {

    public record Row(String teamId, int totalPoints, int roundPoints) implements Serializable {
    }
}