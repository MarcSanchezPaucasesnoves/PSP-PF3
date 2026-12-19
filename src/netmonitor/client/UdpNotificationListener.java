package netmonitor.client;

import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.SocketException;

public class UdpNotificationListener implements Runnable{
    private final DatagramSocket socket;


    public UdpNotificationListener(DatagramSocket socket) {
        this.socket = socket;
    }

    
    @Override
    public void run() {
        byte[] buffer = new byte[4096];


        while (!socket.isClosed()) {
            try {
                DatagramPacket packet = new DatagramPacket(buffer, buffer.length);
                socket.receive(packet);
                String message = new String(packet.getData(), 0, packet.getLength());
                System.out.println("\n[ALERTA UDP] " + message);
                System.out.println("> ");

            } catch (SocketException e) {
                break;

            } catch (IOException e) {
                if (!socket.isClosed()) {
                    System.err.println("\n[UDP] Error obtinguent la notificació: " + e.getMessage());
                }
                break;
            }
        }
    }
}
