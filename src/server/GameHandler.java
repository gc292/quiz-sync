package server;

import concurrency.ModifiedCountdownLatch;
import messages.QuestionMessage;
import messages.ScoreboardMessage;
import model.Player;
import model.PlayerAnswer;
import model.Question;
import model.QuestionType;
import model.Team;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static config.Constants.*;

public class GameHandler extends Thread {

    private final GameState game;

    public GameHandler(GameState game) {
        this.game = game;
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
        }
    }

    private void playRound() throws InterruptedException {
        Question question = game.getCurrentQuestion();

        game.clearAnswers();
        createRoundLatch();

        sendQuestion(question);

        game.getLatch().await();

        calculatePoints(question);
        sendScoreboard();

        game.nextQuestion();
    }

    private void createRoundLatch() {
        game.setLatch(new ModifiedCountdownLatch(
                BONUS_FACTOR,
                BONUS_COUNT,
                ROUND_DURATION_SECONDS * 1000,
                game.getConnectedPlayers()
        ));
    }

    private void sendQuestion(Question question) {
        game.broadcast(new QuestionMessage(
                question.question(),
                question.options(),
                ROUND_DURATION_SECONDS
        ));
    }

    private void calculatePoints(Question question) {
        Map<Player, PlayerAnswer> answers = game.getAnswers();

        if (getQuestionType() == QuestionType.INDIVIDUAL) {
            calculateIndividualPoints(answers, question);
        } else {
            calculateTeamPoints(answers, question);
        }
    }

    private void calculateIndividualPoints(
            Map<Player, PlayerAnswer> answers,
            Question question
    ) {
        Map<Team, Integer> roundPoints = new HashMap<>();

        for (Map.Entry<Player, PlayerAnswer> entry : answers.entrySet()) {
            Player player = entry.getKey();
            PlayerAnswer answer = entry.getValue();

            if (answer.answerIndex() == question.correct()) {
                Team team = player.team();
                int points = question.points() * answer.factor();

                roundPoints.put(
                        team,
                        roundPoints.getOrDefault(team, 0) + points
                );
            }
        }

        applyRoundPoints(roundPoints);
    }

    private void calculateTeamPoints(
            Map<Player, PlayerAnswer> answers,
            Question question
    ) {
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

            int points = calculateTeamRoundPoints(
                    team,
                    totalAnswers,
                    correctAnswers,
                    question.points()
            );

            roundPoints.put(team, points);
        }

        applyRoundPoints(roundPoints);
    }

    private int calculateTeamRoundPoints(
            Team team,
            int totalAnswers,
            int correctAnswers,
            int questionPoints
    ) {
        if (totalAnswers == 0) {
            return 0;
        }

        if (correctAnswers == team.getPlayers().size()) {
            return questionPoints * 2;
        }

        return questionPoints;
    }

    private void applyRoundPoints(Map<Team, Integer> roundPoints) {
        for (Team team : game.getTeams()) {
            int points = roundPoints.getOrDefault(team, 0);
            team.awardPoints(points);
        }
    }

    private QuestionType getQuestionType() {
        if (game.getCurrentQuestionIndex() % 2 == 0) {
            return QuestionType.INDIVIDUAL;
        }

        return QuestionType.TEAM;
    }

    private void sendScoreboard() {
        game.broadcast(createScoreboardMessage());
    }

    private void sendFinalScoreboard() {
        game.broadcast(createScoreboardMessage());
    }

    private ScoreboardMessage createScoreboardMessage() {
        List<ScoreboardMessage.Row> rows = new ArrayList<>();

        for (Team team : game.getTeams()) {
            rows.add(new ScoreboardMessage.Row(
                    team.getId(),
                    team.getTotalPoints(),
                    team.getRoundPoints()
            ));
        }

        return new ScoreboardMessage(rows);
    }
}