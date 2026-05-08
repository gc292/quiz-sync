package server;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;

public class ClientRegistry {

    private static final Logger LOGGER =
            Logger.getLogger(ClientRegistry.class.getName());

    private final List<DealWithClient> clients =
            new ArrayList<>();

    public synchronized void addClient(DealWithClient client) {
        clients.add(client);
    }

    public synchronized void removeClient(DealWithClient client) {
        clients.remove(client);
    }

    public synchronized void broadcast(Object message) {

        for (DealWithClient client : clients) {
            try {
                client.send(message);

            } catch (IOException exception) {
                LOGGER.warning(
                        "Erro ao enviar mensagem para cliente: "
                                + exception.getMessage()
                );
            }
        }
    }
}