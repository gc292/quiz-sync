package test;

import client.Client;

import static config.Constants.SERVER_IP;
import static config.Constants.SERVER_PORT;

public class TestFourClients {

    private static final String GAME_CODE = "IJOU43";

    static void main(String[] args) {

        connect("Ana", "A");
        connect("Bruno", "A");

        connect("Carlos", "B");
        connect("Diana", "B");
    }

    private static void connect(String username, String team) {

        new Thread(() -> {
            try {
                Client client = new Client(SERVER_IP, SERVER_PORT, GAME_CODE, team, username);

                client.connect();

            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();
    }
}