package server;

import java.util.Scanner;

@SuppressWarnings("java:S106")
public class ServerTUI extends Thread {

    private final Server server;

    public ServerTUI(Server server) {
        this.server = server;
    }

    @Override
    public void run() {
        Scanner input = new Scanner(System.in);

        while (server.isRunning()) {
            System.out.print("> ");

            String line = input.nextLine().trim();

            if (line.isEmpty()) {
                continue;
            }

            handleCommand(line);
        }
    }

    private void handleCommand(String line) {
        String[] parts = line.split("\\s+");
        String command = parts[0];

        try {
            switch (command) {

                case "new":
                    createGame(parts);
                    break;

                case "list":
                    server.listGames();
                    break;

                case "quit":
                    System.out.println("A desligar servidor...");
                    server.shutdown();
                    break;

                default:
                    System.out.println("Comando inválido.");
                    printHelp();
                    break;
            }

        } catch (Exception ex) {
            System.out.println("Erro: " + ex.getMessage());
        }
    }

    private void createGame(String[] parts) {
        if (parts.length != 4) {
            System.out.println(
                    "Uso: new <numEquipas> "
                            + "<jogadoresPorEquipa> "
                            + "<numPerguntas>"
            );
            return;
        }

        int numberOfTeams = Integer.parseInt(parts[1]);
        int playersPerTeam = Integer.parseInt(parts[2]);
        int numberOfQuestions = Integer.parseInt(parts[3]);

        String gameCode = server.addGame(
                numberOfTeams,
                playersPerTeam,
                numberOfQuestions
        );

        System.out.println(
                "Jogo criado com código: " + gameCode
        );
    }

    private void printHelp() {
        System.out.println("Comandos disponíveis:");
        System.out.println(
                "  new <numEquipas> "
                        + "<jogadoresPorEquipa> "
                        + "<numPerguntas>"
        );
        System.out.println("  list");
        System.out.println("  quit");
    }
}