package test;

import client.Client;

public class TestTeamFull {

    static void main(String[] args) throws Exception {
        startClient("Bruno", "1");
        Thread.sleep(300);

        startClient("Ana", "1");
        Thread.sleep(300);

        startClient("Extra", "1");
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