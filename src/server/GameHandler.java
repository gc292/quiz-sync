package server;

import messages.QuestionMessage;
import messages.ScoreboardMessage;
import model.Player;
import model.Question;
import model.QuestionType;
import model.Team;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static config.Constants.ROUND_DURATION_SECONDS;

public class GameHandler extends Thread {

    private final GameState game;

    public GameHandler(GameState game) {
        this.game = game;
    }

    @Override
    public void run() {
        try {
            while (game.getCurrentQuestion() != null) {
                Question question = game.getCurrentQuestion();

                game.clearAnswers();
                sendQuestion(question);

                Thread.sleep(ROUND_DURATION_SECONDS * 1000L);

                calculatePoints(question);
                sendScoreboard();

                game.nextQuestion();
            }

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();

        } finally {
            game.setRunning(false);
        }
    }

    private void sendQuestion(Question question) {
        game.broadcast(new QuestionMessage(question.question(), question.options(), ROUND_DURATION_SECONDS));
    }

    private void calculatePoints(Question question) {
        Map<Player, Integer> answers = game.getAnswers();

        if (getQuestionType() == QuestionType.INDIVIDUAL) {
            calculateIndividualPoints(answers, question);
        } else {
            calculateTeamPoints(answers, question);
        }
    }

    private void calculateIndividualPoints(Map<Player, Integer> answers, Question question) {
        Map<Team, Integer> roundPoints = new HashMap<>();

        for (Map.Entry<Player, Integer> entry : answers.entrySet()) {
            if (entry.getValue() == question.correct()) {
                Team team = entry.getKey().team();
                roundPoints.put(team, roundPoints.getOrDefault(team, 0) + question.points());
            }
        }

        applyRoundPoints(roundPoints);
    }

    private void calculateTeamPoints(Map<Player, Integer> answers, Question question) {
        Map<Team, Integer> roundPoints = new HashMap<>();

        for (Team team : game.getTeams()) {
            boolean hasAnswer = false;
            boolean allCorrect = true;

            for (Player player : team.getPlayers()) {
                Integer answer = answers.get(player);

                if (answer == null) {
                    allCorrect = false;
                    continue;
                }

                hasAnswer = true;

                if (answer != question.correct()) {
                    allCorrect = false;
                }
            }

            int points = 0;

            if (hasAnswer && allCorrect) {
                points = question.points() * 2;
            } else if (hasAnswer) {
                points = question.points();
            }

            roundPoints.put(team, points);
        }

        applyRoundPoints(roundPoints);
    }

    private void applyRoundPoints(Map<Team, Integer> roundPoints) {
        for (Team team : game.getTeams()) {
            team.awardPoints(roundPoints.getOrDefault(team, 0));
        }
    }

    private QuestionType getQuestionType() {
        return game.getCurrentQuestionIndex() % 2 == 0 ? QuestionType.INDIVIDUAL : QuestionType.TEAM;
    }

    private void sendScoreboard() {
        List<ScoreboardMessage.Row> rows = new ArrayList<>();

        for (Team team : game.getTeams()) {
            rows.add(new ScoreboardMessage.Row(team.getId(), team.getTotalPoints(), team.getRoundPoints()));
        }

        game.broadcast(new ScoreboardMessage(rows));
    }
}