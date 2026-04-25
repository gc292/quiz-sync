package server;

import messages.QuestionMessage;
import model.Question;

public class GameHandler extends Thread {

    private static final int ROUND_DURATION_SECONDS = 15;
    private final GameState game;

    public GameHandler(GameState game) {
        this.game = game;
    }

    @Override
    public void run() {
        try {
            Question question = game.getCurrentQuestion();

            if (question == null) {
                return;
            }

            QuestionMessage message = new QuestionMessage(
                    question.getQuestion(),
                    question.getOptions(),
                    ROUND_DURATION_SECONDS
            );

            game.broadcast(message);

            Thread.sleep(ROUND_DURATION_SECONDS * 1000L);

            // depois: processar respostas / próxima pergunta

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();

        } finally {
            game.setRunning(false);
        }
    }
}