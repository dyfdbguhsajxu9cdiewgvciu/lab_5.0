import java.net.InetSocketAddress;
import java.net.Socket;

public class PortScannerConsole {

    public static void main(String[] args) {

        String host = "scanme.nmap.org";
        int startPort = 1;
        int endPort = 1024;

        System.out.println("Scanning host: " + host);

        for (int port = startPort; port <= endPort; port++) {

            try (Socket socket = new Socket()) {

                socket.connect(
                        new InetSocketAddress(host, port),
                        200
                );

                System.out.println("Port " + port + " OPEN");

            } catch (Exception e) {
                // closed port
            }
        }

        System.out.println("Scan complete.");
    }
}