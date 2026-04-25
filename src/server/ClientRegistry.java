package server;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class ClientRegistry {

    private final List<DealWithClient> clients = new ArrayList<>();

    public synchronized void addClient(DealWithClient client) {
        clients.add(client);
    }

    public synchronized void removeClient(DealWithClient client) {
        clients.remove(client);
    }

    public synchronized void broadcast(Object msg) {
        for (DealWithClient client : clients) {
            try {
                client.send(msg);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }
}