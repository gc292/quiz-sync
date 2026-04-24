package test;

import java.util.Random;

import client.Client;

public class TestFourClients {

    static void main(String[] args) throws Exception {
        Random random = new Random();

        String suffix = String.valueOf(random.nextInt(10000));

        startClient("Bruno" + suffix, "1");
        startClient("Ana" + suffix, "1");
        startClient("Carlos" + suffix, "2");
        startClient("Diana" + suffix, "2");
    }

    private static void startClient(String username, String team) {
        new Thread(() -> {
            try {
                Client client = new Client(
                        "localhost",
                        2424,
                        "JOGO1",
                        team,
                        username
                );

                client.connect();

            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();
    }
}