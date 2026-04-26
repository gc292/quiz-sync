package server;

import model.Player;
import model.Question;
import model.Quiz;
import model.Team;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class GameState {

    private final Quiz quiz;

    private final PlayerRegistry playerRegistry;
    private final ClientRegistry clientRegistry;
    private final AnswerRegistry answerRegistry;

    private int currentQuestionIndex;
    private boolean running;

    public GameState(int maxTeams, int playersPerTeam) {
        this(maxTeams, playersPerTeam, null);
    }

    public GameState(int maxTeams, int playersPerTeam, Quiz quiz) {
        this.quiz = quiz;
        this.currentQuestionIndex = 0;
        this.running = false;

        this.playerRegistry = new PlayerRegistry(maxTeams, playersPerTeam);
        this.clientRegistry = new ClientRegistry();
        this.answerRegistry = new AnswerRegistry();
    }

    // Players

    public boolean addPlayer(String username, String teamId) {
        return playerRegistry.addPlayer(username, teamId);
    }

    public boolean isFull() {
        return playerRegistry.isFull();
    }

    public Player getPlayer(String user) {
        return playerRegistry.getPlayer(user);
    }

    public List<Player> getPlayers() {
        return playerRegistry.getPlayers();
    }

    public List<Team> getTeams() {
        return playerRegistry.getTeams();
    }

    // Clients

    public void addClient(DealWithClient client) {
        clientRegistry.addClient(client);
    }

    public void removeClient(DealWithClient client) {
        clientRegistry.removeClient(client);
    }

    public void broadcast(Object message) {
        clientRegistry.broadcast(message);
    }

    // Answers

    public boolean registerAnswer(Player player, int answer) {
        return answerRegistry.registerAnswer(player, answer, getCurrentQuestion());
    }

    public synchronized Map<Player, Integer> getAnswers() {
        return answerRegistry.getAnswers();
    }

    // Questions

    public Question getCurrentQuestion() {
        if (quiz == null || quiz.questions() == null || quiz.questions().isEmpty()) {
            return null;
        }

        return quiz.questions().get(currentQuestionIndex);
    }

    public boolean hasNextQuestion() {
        return quiz != null
                && quiz.questions() != null
                && currentQuestionIndex + 1 < quiz.questions().size();
    }

    public void nextQuestion() {
        if (hasNextQuestion()) {
            currentQuestionIndex++;
            answerRegistry.clear();
        }
    }

    public int getCurrentQuestionIndex() {
        return currentQuestionIndex;
    }

    // Game status

    public boolean isRunning() {
        return running;
    }

    public void setRunning(boolean running) {
        this.running = running;
    }


}