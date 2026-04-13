import java.util.ArrayList;
import java.util.List;
import java.util.Random;

void main() throws Exception {

    Quiz quiz = JsonParser.parse("lib/data/quizzes.json");
    ClientWindow window = new ClientWindow();

    Team team1 = new Team("Team1");
    Team team2 = new Team("Team2");

    List<Team> teams = new ArrayList<>();
    teams.add(team1);
    teams.add(team2);

    Player player1 = new Player("Player1", team1);
    Player player2 = new Player("Player2", team1);
    Player player3 = new Player("Player3", team2);
    Player player4 = new Player("Player4", team2);

    team1.addPlayer(player1);
    team1.addPlayer(player2);
    team2.addPlayer(player3);
    team2.addPlayer(player4);

    List<Player> players = new ArrayList<>();
    players.add(player1);
    players.add(player2);
    players.add(player3);
    players.add(player4);

    GameState gameState = new GameState(quiz, window, players, teams);

    window.updateScoreboard(teams);

    Random random = new Random();
    boolean running = true;

    while (running) {
        gameState.showCurrentQuestion();

        Thread.sleep(3000);

        for (Player player : players) {
            int simulatedAnswer = random.nextInt(4);
            gameState.registerAnswer(player, simulatedAnswer);
        }

        IO.println("Respostas: " + gameState.getAnswers());

        gameState.finishRound();

        IO.println("Score Team1: " + team1.getScore() + " | Last round: " + team1.getLastRoundPoints());
        IO.println("Score Team2: " + team2.getScore() + " | Last round: " + team2.getLastRoundPoints());
        IO.println("------");

        if (gameState.hasNextQuestion()) {
            gameState.nextQuestion();
        } else {
            running = false;
        }
    }

    IO.println("JOGO TERMINADO");
    IO.println("Final Team1: " + team1.getScore());
    IO.println("Final Team2: " + team2.getScore());
}