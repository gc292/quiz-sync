package server;

import model.Question;
import model.Quiz;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadLocalRandom;
import java.util.logging.Logger;

import static config.Constants.*;

public class Server {

    private static final Logger LOGGER = Logger.getLogger(Server.class.getName());

    // Game state

    private final Map<String, GameState> games;
    private final Set<String> usernames;
    private final Quiz quiz;

    // Concurrency

    private final ExecutorService gamePool;

    // Server state

    private ServerSocket serverSocket;
    private boolean running;

    public Server(Quiz quiz) {

        this.quiz = quiz;
        this.games = new HashMap<>();
        this.usernames = new HashSet<>();
        this.running = true;
        this.gamePool = Executors.newFixedThreadPool(MAX_RUNNING_GAMES);
    }

    // Server lifecycle

    public void start() throws IOException {

        serverSocket = new ServerSocket(SERVER_PORT);
        LOGGER.info("Servidor ligado na porta " + SERVER_PORT);

        new ServerTUI(this).start();

        while (isRunning()) {

            try {

                Socket clientSocket = serverSocket.accept();

                LOGGER.info("Novo cliente ligado.");

                DealWithClient client = new DealWithClient(clientSocket, this);

                new Thread(client).start();

            } catch (IOException exception) {

                if (isRunning()) {
                    LOGGER.warning("Erro ao aceitar cliente: " + exception.getMessage());
                }
            }
        }

        LOGGER.info("Servidor terminado.");
    }

    public synchronized boolean isRunning() {
        return running;
    }

    public synchronized void shutdown() {

        running = false;
        gamePool.shutdownNow();

        try {

            if (serverSocket != null) {
                serverSocket.close();
            }

        } catch (IOException exception) {
            LOGGER.warning("Erro ao fechar servidor: " + exception.getMessage());
        }
    }

    // Games

    public synchronized String addGame(int numberOfTeams, int playersPerTeam, int numberOfQuestions) {

        validateGameConfig(numberOfTeams, playersPerTeam, numberOfQuestions);

        String gameCode = generateUniqueCode();

        List<Question> questions = new ArrayList<>(quiz.questions());
        Collections.shuffle(questions);
        Quiz selectedQuiz = new Quiz(quiz.name(), questions.subList(0, numberOfQuestions));

        GameState game = new GameState(numberOfTeams, playersPerTeam, selectedQuiz);
        games.put(gameCode, game);

        return gameCode;
    }

    public synchronized void removeGame(String gameCode) {
        games.remove(gameCode);
    }

    public synchronized GameState getGame(String code) {
        return games.get(code);
    }

    public synchronized void tryStartGame(String gameCode) {

        GameState game = games.get(gameCode);

        if (game == null) {
            return;
        }

        if (game.isFull() && !game.isRunning()) {
            game.setRunning(true);
            gamePool.execute(new GameHandler(gameCode, game, this));
        }
    }

    public synchronized void listGames() {

        if (games.isEmpty()) {
            System.out.println("Não existem jogos.");
            return;
        }

        System.out.println("\n=== Jogos ===");

        for (Map.Entry<String, GameState> entry : games.entrySet()) {
            System.out.println("Código: " + entry.getKey() + " | " + entry.getValue());
        }

        System.out.println();
    }

    // Usernames

    public synchronized boolean addUsername(String username) {
        return usernames.add(username);
    }

    public synchronized void removeUsername(String username) {
        usernames.remove(username);
    }

    // Validation

    private void validateGameConfig(int numberOfTeams, int playersPerTeam, int numberOfQuestions) {

        if (numberOfTeams <= 0) {
            throw new IllegalArgumentException("Número de equipas tem de ser maior que zero.");
        }
        if (numberOfTeams > MAX_TEAMS) {
            throw new IllegalArgumentException("Número máximo de equipas: " + MAX_TEAMS);
        }
        if (playersPerTeam <= 0) {
            throw new IllegalArgumentException("Jogadores por equipa tem de ser maior que zero.");
        }
        if (playersPerTeam > MAX_PLAYERS_PER_TEAM) {
            throw new IllegalArgumentException("Máximo de jogadores por equipa: " + MAX_PLAYERS_PER_TEAM);
        }
        if (numberOfQuestions <= 0) {
            throw new IllegalArgumentException("Número de perguntas tem de ser maior que zero.");
        }
        if (numberOfQuestions > quiz.size()) {
            throw new IllegalArgumentException("Número de perguntas demasiado alto, número máximo: " + quiz.size());
        }
    }

    // Helpers

    private String generateUniqueCode() {
        String code;

        do {

            StringBuilder builder = new StringBuilder();

            for (int i = 0; i < GAME_CODE_LENGTH; i++) {
                int index = ThreadLocalRandom.current().nextInt(GAME_CODE_CHARS.length());
                builder.append(GAME_CODE_CHARS.charAt(index));
            }

            code = builder.toString();

        } while (games.containsKey(code));

        return code;
    }
}