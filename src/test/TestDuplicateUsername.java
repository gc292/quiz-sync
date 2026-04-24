package test;

import client.Client;

public class TestDuplicateUsername {

    static void main(String[] args) throws Exception {
        startClient("Bruno", "1");
        Thread.sleep(500);

        startClient("Bruno", "2");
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