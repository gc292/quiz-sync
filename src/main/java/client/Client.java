package client;

import messages.*;

import javax.swing.*;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.util.logging.Logger;

public class Client {

    private static final Logger LOGGER = Logger.getLogger(Client.class.getName());

    // Connection info

    private final String ip;
    private final int port;

    // Player info

    private final String game;
    private final String team;
    private final String username;

    // Network

    private Socket socket;

    private ObjectInputStream in;
    private ObjectOutputStream out;

    // GUI

    private ClientWindow window;

    // State

    private boolean running;

    public Client(String ip, int port, String game, String team, String username) {

        this.ip = ip;
        this.port = port;

        this.game = game;
        this.team = team;
        this.username = username;
    }

    // Connection lifecycle

    public void connect() throws IOException, ClassNotFoundException {
        try {
            openConnection();
            sendLogin();

            LoginResponse response = readLoginResponse();

            if (!response.accepted()) {
                JOptionPane.showMessageDialog(null, response.message());

                return;
            }

            window = new ClientWindow(this);

            running = true;

            waitForMessages();

        } finally {
            closeConnection();
        }
    }

    private void openConnection() throws IOException {
        socket = new Socket(ip, port);

        out = new ObjectOutputStream(socket.getOutputStream());
        out.flush();

        in = new ObjectInputStream(socket.getInputStream());
    }

    private void closeConnection() {
        try {

            if (in != null) {
                in.close();
            }

            if (out != null) {
                out.close();
            }

            if (socket != null && !socket.isClosed()) {
                socket.close();
            }

        } catch (IOException _) {
            LOGGER.fine("Erro ignorado ao fechar ligação do cliente.");
        }
    }

    // Login

    private void sendLogin() throws IOException {
        out.writeObject(new LoginMessage(game, team, username));
        out.flush();
    }

    private LoginResponse readLoginResponse() throws IOException, ClassNotFoundException {
        return (LoginResponse) in.readObject();
    }

    // Messages

    private void waitForMessages() throws IOException, ClassNotFoundException {

        while (running && !socket.isClosed()) {
            Object message = in.readObject();

            handleMessage(message);
        }
    }

    private void handleMessage(Object message) {

        if (message instanceof QuestionMessage questionMessage) {
            SwingUtilities.invokeLater(() -> window.showQuestion(questionMessage));

        } else if (message instanceof ScoreboardMessage scoreboardMessage) {
            SwingUtilities.invokeLater(() -> window.updateScoreboard(scoreboardMessage));

        } else if (message instanceof GameOverMessage(
                ScoreboardMessage finalScoreboard
        )) {

            running = false;

            SwingUtilities.invokeLater(() -> {
                window.updateScoreboard(finalScoreboard);
                JOptionPane.showMessageDialog(window, "Jogo terminado!");
            });
        }
    }

    public synchronized void sendAnswer(int answerIndex) throws IOException {
        out.writeObject(new QuestionResponse(answerIndex));
        out.flush();
    }

    // Getters

    public String getUsername() {
        return username;
    }

    public String getTeam() {
        return team;
    }
}