package client;

import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;

import messages.LoginMessage;
import messages.LoginResponse;

public class Client {

    private final String ip;
    private final int port;

    private final String game;
    private final String team;
    private final String username;

    private ObjectOutputStream out;
    private ObjectInputStream in;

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

        LoginMessage login = new LoginMessage(game, team, username);

        out.writeObject(login);
        out.flush();

        LoginResponse response = (LoginResponse) in.readObject();

        System.out.println(response.message());
    }
}