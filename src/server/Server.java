package server;

import java.net.ServerSocket;
import java.net.Socket;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class Server {

    private static final int PORT = 2424;

    private final Map<String, GameState> games = new HashMap<>();
    private final Set<String> usernames = new HashSet<>();

    public void start() throws Exception {

        ServerSocket serverSocket = new ServerSocket(PORT);

        System.out.println("Servidor ligado na porta " + PORT);

        while (true) {

            Socket clientSocket = serverSocket.accept();

            System.out.println("Novo cliente ligado.");

            DealWithClient dwc =
                    new DealWithClient(clientSocket, this);

            new Thread(dwc).start();
        }
    }

    public synchronized void tryStartGame(String gameCode) {
        GameState game = games.get(gameCode);

        if (game == null) return;

        if (game.isFull() && !game.isRunning()) {
            game.setRunning(true);

            GameHandler handler = new GameHandler(game);
            handler.start();
        }

    }

    public synchronized void addGame(String code, GameState game) {
        games.put(code, game);
    }

    public synchronized GameState getGame(String code) {
        return games.get(code);
    }

    public synchronized boolean addUsername(String username) {
        return usernames.add(username);
    }

    public synchronized void removeUsername(String username) {
        usernames.remove(username);
    }
}