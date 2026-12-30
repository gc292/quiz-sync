import client.Client;

import static config.Constants.SERVER_IP;
import static config.Constants.SERVER_PORT;

public class TestFourClients {

    static void main(String[] args) {
        if (args.length != 1) {
            throw new IllegalArgumentException("Expected 1 game code");
        }

        connect(args[0], "Ana", "A");
        connect(args[0], "Bruno", "A");
        connect(args[0], "Carlos", "B");
        connect(args[0], "Diana", "B");
    }

    private static void connect(String gameCode, String username, String team) {

        new Thread(() -> {
            try {
                Client client = new Client(SERVER_IP, SERVER_PORT, gameCode, team, username);

                client.connect();

            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();
    }
}
