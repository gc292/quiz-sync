import client.Client;

public class TestSixGamesThreadPool {

    private static final String HOST = "localhost";
    private static final int PORT = 2424;

    static void main(String[] args) throws Exception {

        String[] gameCodes = {
                "05NVR0",
                "JMKSDH",
                "ZDG3OZ",
                "C0ZP1X",
                "OHMSAD",
                "9J5LQ2"
        };

        for (int i = 0; i < gameCodes.length; i++) {
            int userNumber = i + 1;

            new Thread(() -> startClient(
                    gameCodes[userNumber - 1],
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