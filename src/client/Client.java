package client;

import messages.*;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;

public class Client {

    private final String ip;
    private final int port;

    private final String game;
    private final String team;
    private final String username;

    private ObjectOutputStream out;
    private ObjectInputStream in;
    private ClientWindow window;

    public Client(String ip, int port, String game, String team, String username) {
        this.ip = ip;
        this.port = port;
        this.game = game;
        this.team = team;
        this.username = username;
    }

    public void connect() throws Exception {
        Socket socket = new Socket(ip, port);

        out = new ObjectOutputStream(socket.getOutputStream());
        out.flush();

        in = new ObjectInputStream(socket.getInputStream());

        sendLogin();

        LoginResponse response = (LoginResponse) in.readObject();
        System.out.println(response.message());

        if (response.accepted()) {
            window = new ClientWindow(this);
            waitForMessages();
        }
    }

    private void sendLogin() throws Exception {
        LoginMessage login = new LoginMessage(game, team, username);

        out.writeObject(login);
        out.flush();
    }

    private void waitForMessages() throws Exception {
        while (true) {
            Object msg = in.readObject();

            if (msg instanceof QuestionMessage o) {
                window.showQuestion(o);
            }

            if (msg instanceof ScoreboardMessage o) {
                window.updateScoreboard(o);
            }
        }
    }

    public synchronized void sendAnswer(int AnswerIndex) throws IOException {
        QuestionResponse answer = new QuestionResponse(AnswerIndex);
        out.writeObject(answer);
        out.flush();
    }
}