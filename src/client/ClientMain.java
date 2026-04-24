package client;

public class ClientMain {

	public static void main(String[] args) throws Exception {
	    if (args.length != 5) {
	        System.out.println("Uso: java client.ClientMain IP PORT Jogo Equipa Username");
	        return;
	    }

	    Client c = new Client(
	        args[0],
	        Integer.parseInt(args[1]),
	        args[2],
	        args[3],
	        args[4]
	    );

	    c.connect();
	}
}