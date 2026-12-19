package netmonitor.server;

import java.util.ArrayList;
import java.util.List;

public class ClientRegistry {
    private final List<ClientInfo> clients = new ArrayList<>();

    public synchronized void registrarClient(ClientInfo info) {
        if (info != null && !clients.contains(info)) {
            clients.add(info);
        }
    }

    public synchronized void eliminarClient(ClientInfo info) {
        clients.remove(info);
    }

    public synchronized int getTotalClients() {
        return clients.size();
    }

    public synchronized List<ClientInfo> obtenirCopiaClients() {
        return new ArrayList<>(clients);
    }
}
