package server;

import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;

import messages.LoginMessage;
import messages.LoginResponse;

public class DealWithClient implements Runnable {

    private final Socket socket;
    private final Server server;

    private ObjectInputStream in;
    private ObjectOutputStream out;

    private String username;
    private boolean loggedIn = false;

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
            if (loggedIn) {
                server.removeUsername(username);
            }

            closeConnection();
        }
    }

    private void openStreams() throws Exception {
        out = new ObjectOutputStream(socket.getOutputStream());
        out.flush();

        in = new ObjectInputStream(socket.getInputStream());
    }

    private boolean processLogin() throws Exception {
        LoginMessage login = (LoginMessage) in.readObject();

        username = login.username();

        GameState game = server.getGame(login.game());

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
        send(new LoginResponse(true, "Ligação aceite"));

        return true;
    }

    private void waitForMessages() throws Exception {
        while (!socket.isClosed()) {
            Object msg = in.readObject();

            // Futuro:
            // if (msg instanceof AnswerMessage) {
            //     tratar resposta
            // }
        }
    }

    private void send(Object obj) throws Exception {
        out.writeObject(obj);
        out.flush();
    }

    private void closeConnection() {
        try {
            socket.close();
        } catch (Exception ignored) {
        }
    }
}