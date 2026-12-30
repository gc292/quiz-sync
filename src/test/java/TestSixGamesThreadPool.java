import client.Client;

public class TestSixGamesThreadPool {

    private static final String HOST = "localhost";
    private static final int PORT = 2424;

    static void main(String[] args) throws Exception {
        if (args.length != 6) {
            throw new IllegalArgumentException("Expected 6 game codes");
        }

        for (int i = 0; i < args.length; i++) {
            int userNumber = i + 1;

            new Thread(() -> startClient(
                    args[userNumber - 1],
                    "1",
                    "user" + userNumber
            )).start();

            Thread.sleep(300);
        }
    }

    private static void startClient(String gameCode, String team, String username) {
        try {
            Client client = new Client(HOST, PORT, gameCode, team, username);
            client.connect();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
