package server;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import client.ClientWindow;
import model.Player;
import model.Question;
import model.QuestionType;
import model.Quiz;
import model.Team;

public class GameState {

    private Quiz quiz;
    private int currentQuestionIndex;
    private ClientWindow window;

    private List<Player> players;
    private List<Team> teams;
    private Map<Player, Integer> currentAnswers;

    public GameState(Quiz quiz, ClientWindow window, List<Player> players, List<Team> teams) {
        this.quiz = quiz;
        this.window = window;
        this.players = players;
        this.teams = teams;
        this.currentQuestionIndex = 0;
        this.currentAnswers = new HashMap<>();
    }

    public void showCurrentQuestion() {
        if (quiz == null || quiz.getQuestions() == null || quiz.getQuestions().isEmpty()) {
            return;
        }

        window.showQuestion(quiz.getQuestions().get(currentQuestionIndex));
    }

    public boolean hasNextQuestion() {
        return quiz != null &&
               quiz.getQuestions() != null &&
               currentQuestionIndex + 1 < quiz.getQuestions().size();
    }

    public void nextQuestion() {
        if (hasNextQuestion()) {
            currentQuestionIndex++;
            currentAnswers.clear();
            showCurrentQuestion();
        }
    }

    public void registerAnswer(Player player, int answer) {
        if (player == null || quiz == null || quiz.getQuestions() == null) {
            return;
        }

        if (currentQuestionIndex < 0 || currentQuestionIndex >= quiz.getQuestions().size()) {
            return;
        }

        Question question = quiz.getQuestions().get(currentQuestionIndex);

        if (answer >= 0 &&
            answer < question.getOptions().length &&
            !currentAnswers.containsKey(player)) {
            currentAnswers.put(player, answer);
        }
    }

    public void calculatePoints() {
        Question question = quiz.getQuestions().get(currentQuestionIndex);

        for (Team team : teams) {
            team.resetLastRoundPoints();
        }

        if (getCurrentQuestionType() == QuestionType.INDIVIDUAL) {
            calculateIndividualPoints(question);
        } else {
            calculateTeamPoints(question);
        }
    }

    private void calculateIndividualPoints(Question question) {
        for (Map.Entry<Player, Integer> entry : currentAnswers.entrySet()) {
            Player player = entry.getKey();
            Integer answer = entry.getValue();

            if (answer != null && answer == question.getCorrect()) {
                addPoints(player.getTeam(), question.getPoints());
            }
        }
    }

    private void calculateTeamPoints(Question question) {
        for (Team team : teams) {
            List<Player> teamPlayers = team.getPlayers();
            int correctAnswers = 0;

            for (Player player : teamPlayers) {
                Integer answer = currentAnswers.get(player);

                if (answer != null && answer == question.getCorrect()) {
                    correctAnswers++;
                }
            }

            if (!teamPlayers.isEmpty() && correctAnswers == teamPlayers.size()) {
                addPoints(team, question.getPoints() * 2);
            } else if (correctAnswers > 0) {
                addPoints(team, question.getPoints());
            }
        }
    }

    private void addPoints(Team team, int points) {
        team.addScore(points);
        team.addLastRoundPoints(points);
    }

    public void finishRound() {
        calculatePoints();
        window.updateScoreboard(teams);
    }

    public Map<Player, Integer> getAnswers() {
        return new HashMap<>(currentAnswers);
    }

    public List<Player> getPlayers() {
        return new ArrayList<>(players);
    }

    public List<Team> getTeams() {
        return new ArrayList<>(teams);
    }

    public QuestionType getCurrentQuestionType() {
        return currentQuestionIndex % 2 == 0 ? QuestionType.INDIVIDUAL : QuestionType.TEAM;
    }
}