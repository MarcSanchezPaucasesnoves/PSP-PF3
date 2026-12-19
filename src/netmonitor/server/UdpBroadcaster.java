package netmonitor.server;

import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.SocketException;
import java.util.List;

public class UdpBroadcaster {
    public static final int UDP_PORT = 6000;

    private final DatagramSocket socket;
    private final ClientRegistry registry;


    public UdpBroadcaster(ClientRegistry registry) throws SocketException{
        socket = new DatagramSocket(UDP_PORT);
        this.registry = registry;
    }



    public void broadcast(String message) {
        byte[] data = message.getBytes();
        List<ClientInfo> snapshot = registry.obtenirCopiaClients();

        synchronized (socket) {
            if (socket.isClosed()) {
                return;
            }
            
            for (ClientInfo clientInfo : snapshot) {
                try {
                    DatagramPacket packet = new DatagramPacket(data, data.length, clientInfo.getAddress(), clientInfo.getUdpPort());
                    socket.send(packet);

                } catch (IOException e) {
                    System.err.println("[UDP] Error enviant a " + clientInfo.getIp() + ":" + clientInfo.getUdpPort() + " " + e.getMessage());
                }
            }
        }
    }

    
    public void close() {
        synchronized (socket) {
            if (!socket.isClosed()) {
                socket.close();
            }
        }
    }
}
