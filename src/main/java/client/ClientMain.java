package client;

public class ClientMain {

    static void main(String[] args) throws Exception {

        if (args.length != 5) {
            System.err.println(
                    "Uso: java client.ClientMain "
                            + "IP PORT Jogo Equipa Username"
            );
            return;
        }

        Client client = new Client(
                args[0],
                Integer.parseInt(args[1]),
                args[2],
                args[3],
                args[4]
        );

        client.connect();
    }
}