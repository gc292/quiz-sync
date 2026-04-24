package server;

public class ServerMain {

    static void main(String[] args) throws Exception {

        Server server = new Server();

        server.addGame("JOGO1", new GameState(2, 2));
        server.start();
    }
}