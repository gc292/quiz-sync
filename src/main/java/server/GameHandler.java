package server;

import concurrency.ModifiedCountdownLatch;
import messages.GameOverMessage;
import messages.QuestionMessage;
import messages.ScoreboardMessage;
import model.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static config.Constants.*;

public class GameHandler implements Runnable {

    private final String gameCode;
    private final GameState game;
    private final Server server;

    public GameHandler(String gameCode, GameState game, Server server) {

        this.gameCode = gameCode;
        this.game = game;
        this.server = server;
    }

    @Override
    public void run() {

        try {

            while (game.getCurrentQuestion() != null) {
                playRound();
            }

            sendFinalScoreboard();

        } catch (InterruptedException _) {
            Thread.currentThread().interrupt();

        } finally {
            game.setRunning(false);
            server.removeGame(gameCode);
        }
    }

    // Round cycle

    private void playRound() throws InterruptedException {

        Question question = game.getCurrentQuestion();
        QuestionType questionType = getQuestionType();

        prepareRound(questionType);
        sendQuestion(question);

        game.getLatch().await();

        if (questionType == QuestionType.TEAM) {
            game.releaseTeamBarriers();
        }

        calculatePoints(question, questionType);
        sendScoreboard();
        game.nextQuestion();
    }

    private void prepareRound(QuestionType questionType) {

        game.clearAnswers();
        game.setCurrentQuestionType(questionType);

        createRoundLatch();

        if (questionType == QuestionType.TEAM) {
            game.createTeamBarriers();
        }
    }

    // Question sending

    private void createRoundLatch() {
        game.setLatch(new ModifiedCountdownLatch(BONUS_FACTOR, BONUS_COUNT, ROUND_DURATION_SECONDS * 1000, game.getConnectedPlayers()));
    }

    private void sendQuestion(Question question) {
        game.broadcast(new QuestionMessage(question.question(), question.options(), ROUND_DURATION_SECONDS));
    }

    // Points calculation

    private void calculatePoints(Question question, QuestionType questionType) {

        Map<Player, PlayerAnswer> answers = game.getAnswers();

        if (questionType == QuestionType.INDIVIDUAL) {
            calculateIndividualPoints(answers, question);
        } else {
            calculateTeamPoints(answers, question);
        }
    }

    private void calculateIndividualPoints(Map<Player, PlayerAnswer> answers, Question question) {

        Map<Team, Integer> roundPoints = new HashMap<>();

        for (Map.Entry<Player, PlayerAnswer> entry : answers.entrySet()) {

            Player player = entry.getKey();
            PlayerAnswer answer = entry.getValue();

            if (answer.answerIndex() == question.correct()) {
                Team team = player.team();
                int points = question.points() * answer.factor();
                roundPoints.put(team, roundPoints.getOrDefault(team, 0) + points);
            }
        }

        applyRoundPoints(roundPoints);
    }

    private void calculateTeamPoints(Map<Player, PlayerAnswer> answers, Question question) {

        Map<Team, Integer> roundPoints = new HashMap<>();

        for (Team team : game.getTeams()) {

            int totalAnswers = 0;
            int correctAnswers = 0;

            for (Player player : team.getPlayers()) {

                PlayerAnswer answer = answers.get(player);

                if (answer == null) {
                    continue;
                }

                totalAnswers++;

                if (answer.answerIndex() == question.correct()) {

                    correctAnswers++;
                }
            }

            int points = calculateTeamRoundPoints(team, totalAnswers, correctAnswers, question.points());
            roundPoints.put(team, points);
        }

        applyRoundPoints(roundPoints);
    }

    private int calculateTeamRoundPoints(Team team, int totalAnswers, int correctAnswers, int questionPoints) {

        if (totalAnswers == 0) {
            return 0;
        }

        if (correctAnswers == team.getPlayers().size()) {
            return questionPoints * BONUS_FACTOR * correctAnswers;
        }

        return questionPoints * correctAnswers;
    }

    private void applyRoundPoints(Map<Team, Integer> roundPoints) {

        for (Team team : game.getTeams()) {
            int points = roundPoints.getOrDefault(team, 0);
            team.awardPoints(points);
        }
    }

    // Question type

    private QuestionType getQuestionType() {

        if (game.getCurrentQuestionIndex() % 2 == 0) {
            return QuestionType.INDIVIDUAL;
        }

        return QuestionType.TEAM;
    }

    // Scoreboard

    private void sendScoreboard() {
        game.broadcast(createScoreboardMessage());
    }

    private void sendFinalScoreboard() {
        game.broadcast(new GameOverMessage(createScoreboardMessage()));
    }

    private ScoreboardMessage createScoreboardMessage() {
        List<ScoreboardMessage.Row> rows = new ArrayList<>();

        for (Team team : game.getTeams()) {
            rows.add(new ScoreboardMessage.Row(team.getId(), team.getTotalPoints(), team.getRoundPoints()));
        }

        return new ScoreboardMessage(rows);
    }
}