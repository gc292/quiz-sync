package client;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.Socket;

public class Client {

	private Socket socket = null;
	private DataInputStream in = null;
	private DataOutputStream out = null;
	
	public Client(String addr, int port) {
		try {
			socket = new Socket(addr, port);
		} catch (IOException e) {
			e.printStackTrace();
		}
	}
}
