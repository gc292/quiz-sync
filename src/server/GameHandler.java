package server;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import messages.QuestionMessage;
import messages.ScoreboardMessage;
import model.Player;
import model.Question;
import model.QuestionType;
import model.Team;

public class GameHandler extends Thread {

    private static final int ROUND_DURATION_SECONDS = 15;

    private final GameState game;

    public GameHandler(GameState game) {
        this.game = game;
    }

    @Override
    public void run() {
        try {
            while (game.getCurrentQuestion() != null) {
                Question question = game.getCurrentQuestion();

                QuestionMessage message = new QuestionMessage(
                        question.question(),
                        question.options(),
                        ROUND_DURATION_SECONDS
                );

                game.broadcast(message);

                Thread.sleep(ROUND_DURATION_SECONDS * 1000L);

                calculatePoints(question);

                sendScoreBoard();

                game.nextQuestion();
            }

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();

        } finally {
            game.setRunning(false);
        }
    }

    private void calculatePoints(Question question) {
        Map<Player, Integer> answers = game.getAnswers();

        if (questionType() == QuestionType.INDIVIDUAL) {
            calculateIndividualPoints(answers, question);
        } else {
            calculateTeamPoints(answers, question);
        }
    }

    private void calculateIndividualPoints(Map<Player, Integer> answers, Question question) {
        Map<Team, Integer> teamRoundPoints = new HashMap<>();

        for (Map.Entry<Player, Integer> entry : answers.entrySet()) {
            Player player = entry.getKey();
            int answer = entry.getValue();

            if (answer == question.correct()) {
                Team team = player.team();

                int currentPoints = teamRoundPoints.getOrDefault(team, 0);
                teamRoundPoints.put(team, currentPoints + question.points());
            }
        }

        applyRoundPoints(teamRoundPoints);
    }

    private void calculateTeamPoints(Map<Player, Integer> answers, Question question) {
        Map<Team, Integer> teamRoundPoints = new HashMap<>();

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

            if (!hasAnswer) {
                teamRoundPoints.put(team, 0);
            } else if (allCorrect) {
                teamRoundPoints.put(team, question.points() * 2);
            } else {
                teamRoundPoints.put(team, question.points());
            }
        }

        applyRoundPoints(teamRoundPoints);
    }

    private void applyRoundPoints(Map<Team, Integer> teamRoundPoints) {
        for (Team team : game.getTeams()) {
            int points = teamRoundPoints.getOrDefault(team, 0);
            team.awardPoints(points);
        }
    }

    private QuestionType questionType() {
        if (game.getCurrentQuestionIndex() % 2 == 0) {
            return QuestionType.INDIVIDUAL;
        }

        return QuestionType.TEAM;
    }

    private void sendScoreBoard() {
        List<ScoreboardMessage.Row> rows = new ArrayList<>();

        for (Team team : game.getTeams()) {
            rows.add(new ScoreboardMessage.Row(team.getId(), team.getTotalPoints(), team.getRoundPoints()));
        }
        game.broadcast(new ScoreboardMessage(rows));
    }
}