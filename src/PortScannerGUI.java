import javax.swing.*;
import java.awt.*;
import java.net.InetSocketAddress;
import java.net.Socket;

public class PortScannerGUI extends JFrame {

    private JTextField hostField;
    private JTextField startField;
    private JTextField endField;
    private JTextArea resultArea;
    private JButton scanButton;

    public PortScannerGUI() {

        setTitle("Port Scanner");
        setSize(500, 400);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel(new GridLayout(4, 2));

        panel.add(new JLabel("Host:"));
        hostField = new JTextField("scanme.nmap.org");
        panel.add(hostField);

        panel.add(new JLabel("Start Port:"));
        startField = new JTextField("1");
        panel.add(startField);

        panel.add(new JLabel("End Port:"));
        endField = new JTextField("1024");
        panel.add(endField);

        scanButton = new JButton("Scan");
        panel.add(scanButton);

        add(panel, BorderLayout.NORTH);

        resultArea = new JTextArea();
        JScrollPane scrollPane = new JScrollPane(resultArea);

        add(scrollPane, BorderLayout.CENTER);

        scanButton.addActionListener(e -> startScan());
    }

    private void startScan() {

        resultArea.setText("");

        String host = hostField.getText();

        int startPort = Integer.parseInt(startField.getText());
        int endPort = Integer.parseInt(endField.getText());

        new Thread(() -> {

            for (int port = startPort; port <= endPort; port++) {

                try (Socket socket = new Socket()) {

                    socket.connect(
                            new InetSocketAddress(host, port),
                            200
                    );

                    resultArea.append(
                            "Port " + port + " OPEN\n"
                    );

                } catch (Exception ex) {
                    // closed
                }
            }

            resultArea.append("\nScan complete.");

        }).start();
    }

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            new PortScannerGUI().setVisible(true);
        });
    }
}