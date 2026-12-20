package netmonitor.server;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.net.InetAddress;
import java.net.Socket;
import java.time.LocalTime;

public class ClientHandler implements Runnable{
    private final Socket socket;
    private final ClientRegistry registry;
    private final UdpBroadcaster broadcaster;
    private final TcpServer server;


    public ClientHandler(Socket socket, ClientRegistry registry, UdpBroadcaster broadcaster, TcpServer server) {
        this.socket = socket;
        this.registry = registry;
        this.broadcaster = broadcaster;
        this.server = server;
    }

    @Override
    public void run() {
        InetAddress address = socket.getInetAddress();
        String ip = address.getHostAddress();
        ClientInfo clientInfo = null;
        boolean registered = false;

        try (
            BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            BufferedWriter out = new BufferedWriter(new OutputStreamWriter(socket.getOutputStream()));
        ){
            
            String handshake = in.readLine();
            
            if (handshake == null || !handshake.startsWith("UDPPORT ")) {
                sendLine(out, "ERROR perquè se esperava UDPPORT <port>");
                return;
            }

            int udpPort;

            try {
                udpPort = Integer.parseInt(handshake.substring("UDPPORT ".length()).trim());
            } catch (NumberFormatException e) {
                sendLine(out, "ERROR perquè el port UDP és invàlid");
                return;
            }

            clientInfo = new ClientInfo(address, udpPort);
            registry.registrarClient(clientInfo);
            registered = true;

            int total = registry.getTotalClients();
            broadcaster.broadcast("NEW_CLIENT|" + ip + " s'ha connectat");
            broadcaster.broadcast("TOTAL|" + "Actualment hi ha " + total + " clients connectats");


            String line;
            while ((line = in.readLine()) != null) {
                String trimmed = line.trim();

                if ("TIME".equalsIgnoreCase(trimmed)) {
                    sendLine(out, LocalTime.now().toString());

                } else if (trimmed.toUpperCase().startsWith("ECHO ")) {
                    String text = trimmed.substring(5);
                    sendLine(out, "OK");
                    broadcaster.broadcast("MSG|" + ip + ": " + text);

                } else if ("COUNT".equalsIgnoreCase(trimmed)) {
                    sendLine(out, "CLIENTS|" + registry.getTotalClients());

                } else if ("BYE".equalsIgnoreCase(trimmed)) {
                    sendLine(out, "BYE");
                    break;

                } else if ("SHUTDOWN".equalsIgnoreCase(trimmed)) {
                    if (address.isLoopbackAddress()) {
                        broadcaster.broadcast("SERVER_DOWN|El servidor s'apaga");
                        sendLine(out, "OK aturant el servidor");
                        server.shutdown();
                        break;

                    } else {
                        sendLine(out, "ERROR|Permís denegat");
                    }
                } else {
                    sendLine(out, "ERROR|Comanda desconeguda");
                }
            }

        } catch (IOException e) {
            System.out.println("[SERVER] Client desconnectat abruptament (" + ip + "): " + e.getMessage());

        } finally {
            server.unregisterSocket(socket);

            if (registered && clientInfo != null) {
                registry.eliminarClient(clientInfo);
                int total = registry.getTotalClients();
                broadcaster.broadcast("CLIENT_LEFT|" + ip + " s'ha desconnectat");
                broadcaster.broadcast("TOTAL|Actualment hi ha " + total + " clients connectats");
            }

            try {
                socket.close();

            } catch (IOException e) {
                System.err.println("[SERVER] Error tancant el socket del client: " + e.getMessage());
            }
        }
    }


    private void sendLine(BufferedWriter out, String message) throws IOException {
        out.write(message);
        out.newLine();
        out.flush();
    }
}
