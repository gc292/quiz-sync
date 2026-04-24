package server;

import java.util.List;

import model.Player;
import model.Question;
import model.Quiz;
import model.Team;

public class GameState {

    private final Quiz quiz;
    private final PlayerRegistry playerRegistry;
    private final AnswerRegistry answerRegistry;
    private int currentQuestionIndex;

    public GameState(int maxTeams, int playersPerTeam) {
        this.quiz = null;
        this.currentQuestionIndex = 0;
        this.playerRegistry = new PlayerRegistry(maxTeams, playersPerTeam);
        this.answerRegistry = new AnswerRegistry();
    }

    public GameState(int maxTeams, int playersPerTeam, Quiz quiz) {
        this.quiz = quiz;
        this.currentQuestionIndex = 0;
        this.playerRegistry = new PlayerRegistry(maxTeams, playersPerTeam);
        this.answerRegistry = new AnswerRegistry();
    }

    public synchronized boolean addPlayer(String username, String teamId) {
        return playerRegistry.addPlayer(username, teamId);
    }

    public synchronized boolean isFull() {
        return playerRegistry.isFull();
    }

    public synchronized boolean registerAnswer(Player player, int answer) {
        return answerRegistry.registerAnswer(player, answer, getCurrentQuestion());
    }

    public boolean hasNextQuestion() {
        return quiz != null &&
                quiz.getQuestions() != null &&
                currentQuestionIndex + 1 < quiz.getQuestions().size();
    }

    public void nextQuestion() {
        if (hasNextQuestion()) {
            currentQuestionIndex++;
            answerRegistry.clear();
        }
    }

    public Question getCurrentQuestion() {
        if (quiz == null || quiz.getQuestions() == null || quiz.getQuestions().isEmpty()) {
            return null;
        }

        return quiz.getQuestions().get(currentQuestionIndex);
    }

    public List<Player> getPlayers() {
        return playerRegistry.getPlayers();
    }

    public List<Team> getTeams() {
        return playerRegistry.getTeams();
    }
}