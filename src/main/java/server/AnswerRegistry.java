package server;

import model.Player;
import model.PlayerAnswer;
import model.Question;

import java.util.HashMap;
import java.util.Map;

public class AnswerRegistry {

    private final Map<Player, PlayerAnswer> currentAnswers = new HashMap<>();

    public synchronized void registerAnswer(Player player, int answer, Question question, int factor) {

        if (player == null || question == null) {
            return;
        }

        if (answer < 0 || answer >= question.options().size()) {
            return;
        }

        if (currentAnswers.containsKey(player)) {
            return;
        }

        currentAnswers.put(player, new PlayerAnswer(answer, factor));
    }

    public synchronized Map<Player, PlayerAnswer> getAnswers() {
        return new HashMap<>(currentAnswers);
    }

    public synchronized void clear() {
        currentAnswers.clear();
    }
}