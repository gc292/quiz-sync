package server;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;

import messages.LoginMessage;
import messages.LoginResponse;
import messages.QuestionResponse;

public class DealWithClient implements Runnable {

    private final Socket socket;
    private final Server server;

    private ObjectInputStream in;
    private ObjectOutputStream out;

    private String username;
    private GameState game;
    private boolean loggedIn;

    public DealWithClient(Socket socket, Server server) {
        this.socket = socket;
        this.server = server;
    }

    @Override
    public void run() {
        try {
            openStreams();

            if (processLogin()) {
                waitForMessages();
            }

        } catch (Exception e) {
            e.printStackTrace();

        } finally {
            cleanup();
        }
    }

    private void openStreams() throws IOException {
        out = new ObjectOutputStream(socket.getOutputStream());
        out.flush();
        in = new ObjectInputStream(socket.getInputStream());
    }

    private boolean processLogin() throws Exception {
        LoginMessage login = (LoginMessage) in.readObject();

        username = login.username();
        game = server.getGame(login.game());

        if (game == null) {
            send(new LoginResponse(false, "Jogo não existe"));
            return false;
        }

        if (!server.addUsername(username)) {
            send(new LoginResponse(false, "Username já existe"));
            return false;
        }

        if (!game.addPlayer(username, login.team())) {
            server.removeUsername(username);
            send(new LoginResponse(false, "Jogo cheio ou equipa cheia"));
            return false;
        }

        loggedIn = true;
        game.addClient(this);

        send(new LoginResponse(true, "Ligação aceite"));
        server.tryStartGame(login.game());

        return true;
    }

    private void waitForMessages() throws Exception {
        while (!socket.isClosed()) {
            Object msg = in.readObject();

            if (msg instanceof QuestionResponse(int answerIndex)) {
                game.registerAnswer(game.getPlayer(username), answerIndex);
            }
        }
    }

    public synchronized void send(Object obj) throws IOException {
        out.writeObject(obj);
        out.flush();
    }

    private void cleanup() {
        if (loggedIn) {
            server.removeUsername(username);

            if (game != null) {
                game.removeClient(this);
            }
        }

        try {
            socket.close();
        } catch (IOException ignored) {
        }
    }
}