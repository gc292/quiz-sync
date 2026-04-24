package server;

import java.util.HashMap;
import java.util.Map;

import model.Player;
import model.Question;

public class AnswerRegistry {

    private final Map<Player, Integer> currentAnswers = new HashMap<>();

    public synchronized boolean registerAnswer(Player player, int answer, Question question) {
        if (player == null || question == null) {
            return false;
        }

        if (answer < 0 || answer >= question.getOptions().length) {
            return false;
        }

        if (currentAnswers.containsKey(player)) {
            return false;
        }

        currentAnswers.put(player, answer);
        return true;
    }

    public synchronized Map<Player, Integer> getAnswers() {
        return new HashMap<>(currentAnswers);
    }

    public synchronized void clear() {
        currentAnswers.clear();
    }
}