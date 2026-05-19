package server;

import messages.LoginMessage;
import messages.LoginResponse;
import messages.QuestionResponse;
import model.Player;

import java.io.EOFException;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.net.SocketException;
import java.util.logging.Logger;

public class DealWithClient implements Runnable {

    private static final Logger LOGGER = Logger.getLogger(DealWithClient.class.getName());

    // Connection

    private final Socket socket;
    private final Server server;

    // Streams

    private ObjectInputStream in;
    private ObjectOutputStream out;

    // Client state

    private String username;
    private GameState game;
    private boolean loggedIn;

    public DealWithClient(Socket socket, Server server) {

        this.socket = socket;
        this.server = server;
        this.loggedIn = false;
    }

    @Override
    public void run() {

        try {

            openStreams();

            if (processLogin()) {
                listenForMessages();
            }

        } catch (SocketException | EOFException _) {
            LOGGER.info("Cliente desligou-se.");
        } catch (IOException | ClassNotFoundException exception) {
            LOGGER.warning("Erro no cliente: " + exception.getMessage());

        } finally {

            cleanup();
        }
    }

    // Connection

    private void openStreams() throws IOException {
        out = new ObjectOutputStream(socket.getOutputStream());
        out.flush();
        in = new ObjectInputStream(socket.getInputStream());
    }

    private void closeSocket() {

        try {
            socket.close();
        } catch (IOException _) {
            LOGGER.fine("Socket já estava fechado ou não foi possível fechar.");
        }
    }

    // Login

    private boolean processLogin() throws IOException, ClassNotFoundException {
        Object message = in.readObject();

        if (!(message instanceof LoginMessage(String gameCode, String team, String requestedUsername))) {
            send(new LoginResponse(false, "Primeira mensagem tem de ser LoginMessage"));
            return false;
        }

        username = requestedUsername;
        game = server.getGame(gameCode);

        if (game == null) {
            send(new LoginResponse(false, "Jogo não existe"));
            return false;
        }

        if (!server.addUsername(username)) {
            send(new LoginResponse(false, "Username já existe"));
            return false;
        }

        if (!game.addPlayer(username, team)) {
            server.removeUsername(username);
            send(new LoginResponse(false, "Jogo cheio ou equipa cheia"));
            return false;
        }

        loggedIn = true;
        game.addClient(this);
        send(new LoginResponse(true, "Ligação aceite"));
        server.tryStartGame(gameCode);

        return true;
    }

    // Messages

    private void listenForMessages() throws IOException, ClassNotFoundException {

        while (!socket.isClosed()) {
            Object message = in.readObject();
            handleMessage(message);
        }
    }

    private void handleMessage(Object message) {

        if (message instanceof QuestionResponse response) {
            handleQuestionResponse(response);
        }
    }

    private void handleQuestionResponse(QuestionResponse response) {

        if (!loggedIn || game == null) {
            return;
        }

        Player player = game.getPlayer(username);

        if (player == null) {
            return;
        }

        game.registerAnswer(player, response.answerIndex());

        if (game.isTeamQuestion()) {
            waitForTeamBarrier(player);
        }
    }

    private void waitForTeamBarrier(Player player) {

        try {
            game.getTeamBarrier(player.team()).await();
        } catch (InterruptedException _) {
            Thread.currentThread().interrupt();
        }
    }

    // Sending

    public synchronized void send(Object object) throws IOException {
        out.writeObject(object);
        out.flush();
    }

    // Cleanup

    private void cleanup() {

        if (loggedIn) {
            server.removeUsername(username);

            if (game != null) {
                game.removeClient(this);
            }
        }

        closeSocket();
    }
}