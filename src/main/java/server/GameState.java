package server;

import concurrency.ModifiedBarrier;
import concurrency.ModifiedCountdownLatch;
import model.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class GameState {

    // Quiz

    private final Quiz quiz;

    // Registries

    private final PlayerRegistry playerRegistry;
    private final ClientRegistry clientRegistry;
    private final AnswerRegistry answerRegistry;

    // Game configuration

    private final int numberOfTeams;
    private final int playersPerTeam;
    private final int numberOfQuestions;

    // Synchronization

    private ModifiedCountdownLatch latch;
    private Map<Team, ModifiedBarrier> teamBarriers;

    // Question state

    private QuestionType currentQuestionType;
    private int currentQuestionIndex;

    // Game state

    private boolean running;

    public GameState(int numberOfTeams, int playersPerTeam, Quiz quiz) {

        this.quiz = quiz;
        this.numberOfTeams = numberOfTeams;
        this.playersPerTeam = playersPerTeam;
        this.numberOfQuestions = quiz.size();
        this.playerRegistry = new PlayerRegistry(numberOfTeams, playersPerTeam);
        this.clientRegistry = new ClientRegistry();
        this.answerRegistry = new AnswerRegistry();
        this.teamBarriers = new HashMap<>();
        this.currentQuestionType = QuestionType.INDIVIDUAL;
        this.currentQuestionIndex = 0;
        this.running = false;
    }

    // Players

    public boolean addPlayer(String username, String teamId) {
        return playerRegistry.addPlayer(username, teamId);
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

    public boolean isFull() {
        return playerRegistry.isFull();
    }

    public int getConnectedPlayers() {
        return getPlayers().size();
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

    // Latch

    public synchronized ModifiedCountdownLatch getLatch() {
        return latch;
    }

    public synchronized void setLatch(ModifiedCountdownLatch latch) {
        this.latch = latch;
    }

    // Team barriers

    public synchronized void createTeamBarriers() {

        teamBarriers = new HashMap<>();

        for (Team team : getTeams()) {
            teamBarriers.put(team, new ModifiedBarrier(team.getPlayers().size()));
        }
    }

    public synchronized ModifiedBarrier getTeamBarrier(Team team) {
        return teamBarriers.get(team);
    }

    public synchronized void releaseTeamBarriers() {

        for (ModifiedBarrier barrier : teamBarriers.values()) {
            barrier.release();
        }
    }

    public synchronized void clearTeamBarriers() {
        teamBarriers.clear();
    }

    // Question type

    public synchronized QuestionType getCurrentQuestionType() {
        return currentQuestionType;
    }

    public synchronized void setCurrentQuestionType(QuestionType currentQuestionType) {
        this.currentQuestionType = currentQuestionType;
    }

    public synchronized boolean isTeamQuestion() {
        return currentQuestionType == QuestionType.TEAM;
    }

    // Answers

    public void registerAnswer(Player player, int answer) {

        ModifiedCountdownLatch currentLatch = getLatch();

        if (currentLatch == null) {
            return;
        }

        int factor = currentLatch.countdown();
        answerRegistry.registerAnswer(player, answer, getCurrentQuestion(), factor);
    }

    public Map<Player, PlayerAnswer> getAnswers() {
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
        clearAnswers();
        clearTeamBarriers();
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

    private String status() {
        if (!running) {
            return "A aguardar jogadores";
        }
        return getLatch() == null ? "Em fila" : "Em jogo";
    }

    @Override
    public String toString() {

        return "Equipas: " + numberOfTeams
                + " | Jogadores/equipa: "
                + playersPerTeam
                + " | Ligados: "
                + getConnectedPlayers()
                + " | Perguntas: "
                + numberOfQuestions
                + " | Pergunta atual: "
                + currentQuestionIndex
                + " | Estado: "
                + status();
    }
}