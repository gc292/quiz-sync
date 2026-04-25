package server;

import model.Quiz;
import parser.JsonParser;

public class ServerMain {

    public static void main(String[] args) throws Exception {
        Quiz quiz = JsonParser.parse("lib/data/quizzes.json");

        Server server = new Server();

        server.addGame("JOGO1", new GameState(2, 2, quiz));

        server.start();
    }
}