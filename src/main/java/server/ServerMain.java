package server;

import model.Quiz;
import parser.JsonParser;

import static config.Constants.QUIZ_PATH;

public class ServerMain {

    static void main(String[] args) throws Exception {

        Quiz quiz = JsonParser.parse(QUIZ_PATH);

        Server server = new Server(quiz);

        server.start();
    }
}