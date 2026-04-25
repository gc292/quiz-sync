package test;

import client.Client;

public class TestFourClients {

    public static void main(String[] args) throws Exception {
        String ip = "localhost";
        int port = 2424;
        String game = "JOGO1";

        new Thread(() -> connect(ip, port, game, "A", "Ana")).start();
        new Thread(() -> connect(ip, port, game, "A", "Bruno")).start();
        new Thread(() -> connect(ip, port, game, "B", "Carlos")).start();
        new Thread(() -> connect(ip, port, game, "B", "Diana")).start();
    }

    private static void connect(String ip, int port, String game, String team, String username) {
        try {
            Client client = new Client(ip, port, game, team, username);
            client.connect();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}