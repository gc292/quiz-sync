import client.Client;

public class TestDuplicateUsername {

    static void main(String[] args) throws Exception {
        if (args.length != 1) {
            throw new IllegalArgumentException("Expected 1 game code");
        }

        startClient(args[0], "Bruno", "1");
        Thread.sleep(500);

        startClient(args[0], "Bruno", "2");
    }

    private static void startClient(String gameCode, String username, String team) {
        new Thread(() -> {
            try {
                Client client = new Client(
                        "localhost",
                        2424,
                        gameCode,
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
