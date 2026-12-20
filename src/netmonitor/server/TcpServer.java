package netmonitor.server;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;

public class TcpServer {
    public static final int TCP_PORT = 5000;

    private final ClientRegistry registry = new ClientRegistry();
    private final UdpBroadcaster broadcaster;
    private final ExecutorService pool = Executors.newCachedThreadPool();
    private final AtomicBoolean running = new AtomicBoolean(true);
    private ServerSocket serverSocket;

    public TcpServer() throws IOException {
        this.broadcaster = new UdpBroadcaster(registry);
    }


    public static void main(String[] args) {
        try {
            TcpServer tcpServer = new TcpServer();
            tcpServer.start();

        } catch (Exception e) {
            System.err.println("[SERVER] No s'ha pogut iniciar el servidor: " + e.getMessage());
        }
    }




    public void start() {
        try {
            serverSocket = new ServerSocket(TCP_PORT);
            System.out.println("[SERVER] NetMonitor TCP està escoltant al port " + TCP_PORT + " (UDP port " + UdpBroadcaster.UDP_PORT + ")");

            while (running.get()) {
                try {
                    Socket clientSocket = serverSocket.accept();
                    pool.execute(new ClientHandler(clientSocket, registry, broadcaster, this));

                } catch (SocketException e) {
                    if (!running.get()) {
                        break;
                    }
                    System.err.println("[SERVER] Error al acceptar: " + e.getMessage());
                }
            }
        } catch (IOException e) {
            System.err.println("[SERVER] Error crític: " + e.getMessage());

        } finally {
            cleanup();
        }
    }


    
    public void shutdown() {
        if (!running.compareAndSet(true, false)) {
            return;
        }

        System.out.println("[SERVER] Apagat ordenat sol·licitat...");

        try {
            if (serverSocket != null && !serverSocket.isClosed()) {
                serverSocket.close();
            }

        } catch (IOException e) {
            
        }
    } 


    private void cleanup() {
        pool.shutdownNow();
        broadcaster.close();
        System.out.println("[SERVER] Aturat correctament.");
    }

}
