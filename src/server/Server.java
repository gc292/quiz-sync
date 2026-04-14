package server;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.Map;

public class Server {
	
	Map<String, GameState> games;

	private int port;
	
	public Server (int port) {
		this.port = port;
	}
	
	public void start() throws IOException {
		
		ServerSocket serversocket = new ServerSocket(port);
		System.out.println("Server running on port: " + port);
		
		while (true) {
			Socket socket = serversocket.accept();
			System.out.println("Client Connected");
			
			
		}
	}
}	

