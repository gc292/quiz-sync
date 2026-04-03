import java.util.HashMap;
import java.util.List;
import java.util.Map;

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
        if (quiz == null || quiz.questions == null || quiz.questions.isEmpty()) {
            return;
        }

        if (currentQuestionIndex >= 0 && currentQuestionIndex < quiz.questions.size()) {
            window.showQuestion(quiz.questions.get(currentQuestionIndex));
        }
    }

    public boolean hasNextQuestion() {
        return quiz != null &&
                quiz.questions != null &&
                currentQuestionIndex + 1 < quiz.questions.size();
    }

    public void nextQuestion() {
        if (quiz == null || quiz.questions == null || quiz.questions.isEmpty()) {
            return;
        }

        if (hasNextQuestion()) {
            currentQuestionIndex++;
            currentAnswers.clear();
            showCurrentQuestion();
        }
    }

    public void registerAnswer(Player player, int answer) {
        Question q = quiz.questions.get(currentQuestionIndex);

        if (player != null &&
                answer >= 0 &&
                answer < q.options.length &&
                !currentAnswers.containsKey(player)) {
            currentAnswers.put(player, answer);
        }
    }

    public void calculatePoints() {
        Question question = quiz.questions.get(currentQuestionIndex);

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

            if (answer != null && answer == question.correct) {
                addPoints(player.getTeam(), question.points);
            }
        }
    }

    private void calculateTeamPoints(Question question) {
        for (Team team : teams) {
            List<Player> players = team.getPlayers();
            int correctAnswers = 0;

            for (Player player : players) {
                Integer answer = currentAnswers.get(player);

                if (answer != null && answer == question.correct) {
                    correctAnswers++;
                }
            }

            if (!players.isEmpty() && correctAnswers == players.size()) {
                addPoints(team, question.points * 2);
            } else if (correctAnswers > 0) {
                addPoints(team, question.points);
            }
        }
    }

    private void addPoints(Team team, int points) {
        if (team != null) {
            team.addScore(points);
            team.addLastRoundPoints(points);
        }
    }

    public void finishRound() {
        calculatePoints();
        window.updateScoreboard(teams);
        nextQuestion();
    }

    public Map<Player, Integer> getAnswers() {
        return currentAnswers;
    }

    public List<Player> getPlayers() {
        return players;
    }

    public List<Team> getTeams() {
        return teams;
    }

    public QuestionType getCurrentQuestionType() {
        if (currentQuestionIndex % 2 == 0) {
            return QuestionType.INDIVIDUAL;
        }
        return QuestionType.TEAM;
    }
}