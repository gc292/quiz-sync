package server;

import model.Player;
import model.Question;
import model.Quiz;
import model.Team;

import java.util.List;
import java.util.Map;

public class GameState {

    private final Quiz quiz;

    private final PlayerRegistry playerRegistry;
    private final ClientRegistry clientRegistry;
    private final AnswerRegistry answerRegistry;

    private int currentQuestionIndex;
    private boolean running;

    private final int numberOfTeams;
    private final int playersPerTeam;
    private final int numberOfQuestions;

    public GameState(int numberOfTeams, int playersPerTeam, Quiz quiz) {
        this.quiz = quiz;
        this.currentQuestionIndex = 0;
        this.running = false;

        this.numberOfTeams = numberOfTeams;
        this.playersPerTeam = playersPerTeam;
        this.numberOfQuestions = quiz.size();

        this.playerRegistry = new PlayerRegistry(numberOfTeams, playersPerTeam);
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

    public Player getPlayer(String username) {
        return playerRegistry.getPlayer(username);
    }

    public List<Player> getPlayers() {
        return playerRegistry.getPlayers();
    }

    public List<Team> getTeams() {
        return playerRegistry.getTeams();
    }

    public int getConnectedPlayers() {
        return playerRegistry.getPlayers().size();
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

    public void registerAnswer(Player player, int answer) {
        answerRegistry.registerAnswer(player, answer, getCurrentQuestion());
    }

    public Map<Player, Integer> getAnswers() {
        return answerRegistry.getAnswers();
    }

    public void clearAnswers() {
        answerRegistry.clear();
    }

    // Questions

    public Question getCurrentQuestion() {
        if (currentQuestionIndex >= quiz.questions().size()) {
            return null;
        }

        return quiz.questions().get(currentQuestionIndex);
    }

    public void nextQuestion() {
        currentQuestionIndex++;
        answerRegistry.clear();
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

    // Info

    @Override
    public String toString() {
        return "Equipas: " + numberOfTeams
                + " | Jogadores/equipa: " + playersPerTeam
                + " | Ligados: " + getConnectedPlayers()
                + " | Perguntas: " + numberOfQuestions
                + " | Pergunta atual: " + currentQuestionIndex
                + " | Running: " + running;
    }
}