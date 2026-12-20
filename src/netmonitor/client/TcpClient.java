package netmonitor.client;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.net.DatagramSocket;
import java.net.Socket;

public class TcpClient {
    private static final String SERVER_HOST = "127.0.0.1";
    private static final int SERVER_PORT = 5000;

    public static void main(String[] args) {
        Socket socketTcp = null;
        DatagramSocket socketUdp = null;

        try {
            socketTcp = new Socket(SERVER_HOST, SERVER_PORT);
            socketUdp = new DatagramSocket();
            int localUdpPort = socketUdp.getLocalPort();

            BufferedReader in = new BufferedReader(new InputStreamReader(socketTcp.getInputStream()));
            BufferedWriter out = new BufferedWriter(new OutputStreamWriter(socketTcp.getOutputStream()));
            BufferedReader console = new BufferedReader(new InputStreamReader(System.in));

            sendLine(out, "UDPPORT " + localUdpPort);

            new Thread(new UdpNotificationListener(socketUdp)).start();

            boolean running = true;

            while (running) {
                printMenu();
                System.out.print("> ");
                String option = console.readLine();

                if (option == null) {
                    break;
                }

                option = option.trim();

                String command = null;

                switch (option) {
                    case "1":
                        command = "TIME";
                        break;

                    case "2":
                        System.out.print("Texte a echo: ");
                        String text = console.readLine();

                        if (text == null) {
                            text = "";
                        }

                        command = "ECHO " + text;
                        break;

                    case "3":
                        command = "COUNT";
                        break;

                    case "4":
                        command = "BYE";
                        break;

                    case "5":
                        command = "SHUTDOWN";
                        break;
                
                    default:
                        System.out.println("Opció no vàlida.");
                        break;
                }

                if (command == null) {
                    continue;
                }

                sendLine(out, command);
                String response = in.readLine();

                if (response == null) {
                    System.out.println("El servidor ha tancat la connexió.");
                    break;
                }

                System.out.println("[SERVER] " + response);

                if ("BYE".equals(command) || "BYE".equals(response)) {
                    running = false;
                }
            }

        } catch (IOException e) {
            System.err.println("Error del client: " + e.getMessage());

        } finally {
            if (socketUdp != null && !socketUdp.isClosed()) {
                socketUdp.close();
            }
            
            if (socketTcp != null && !socketTcp.isClosed()) {
                try {
                    socketTcp.close();

                } catch (IOException e) {
                    System.err.println("[CLIENT] No s'ha pogut tancar el socket TCP " + e.getMessage());
                }
            }
        }
    }

    private static void sendLine(BufferedWriter out, String message) throws IOException {
        out.write(message);
        out.newLine();
        out.flush();
    }


    private static void printMenu() {
        System.out.println("\n---- NetMonitor Menu ----");
        System.out.println("1. TIME");
        System.out.println("2. ECHO");
        System.out.println("3. COUNT");
        System.out.println("4. BYE");
        System.out.println("5. SHUTDOWN");
    }
}
