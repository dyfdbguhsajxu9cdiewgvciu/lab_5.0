import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.io.InputStream;
import java.io.RandomAccessFile;
import java.net.HttpURLConnection;
import java.net.URL;

public class MultiFileDownloaderGUI extends JFrame {

    private JTextField urlField;

    private JTextArea logArea;

    private JButton downloadButton;
    private JButton stopButton;
    private JButton resumeButton;

    private volatile boolean paused = false;

    private DownloadTask currentTask;

    public MultiFileDownloaderGUI() {

        setTitle("Multi Thread Downloader");

        setSize(700, 500);

        setDefaultCloseOperation(EXIT_ON_CLOSE);

        setLocationRelativeTo(null);

        JPanel topPanel =
                new JPanel(new BorderLayout());

        urlField =
                new JTextField(
                        "https://proof.ovh.net/files/10Mb.dat"
                );

        topPanel.add(
                urlField,
                BorderLayout.CENTER
        );

        JPanel buttonPanel = new JPanel();

        downloadButton =
                new JButton("Download");

        stopButton =
                new JButton("Stop");

        resumeButton =
                new JButton("Resume");

        buttonPanel.add(downloadButton);

        buttonPanel.add(stopButton);

        buttonPanel.add(resumeButton);

        topPanel.add(
                buttonPanel,
                BorderLayout.EAST
        );

        add(
                topPanel,
                BorderLayout.NORTH
        );

        logArea = new JTextArea();

        JScrollPane scrollPane =
                new JScrollPane(logArea);

        add(
                scrollPane,
                BorderLayout.CENTER
        );

        downloadButton.addActionListener(
                e -> startDownload()
        );

        stopButton.addActionListener(
                e -> paused = true
        );

        resumeButton.addActionListener(e -> {

            paused = false;

            synchronized (
                    MultiFileDownloaderGUI.this
            ) {

                MultiFileDownloaderGUI.this.notifyAll();
            }
        });
    }

    private void startDownload() {

        String fileURL =
                urlField.getText();

        currentTask =
                new DownloadTask(fileURL);

        currentTask.start();
    }

    class DownloadTask extends Thread {

        private String fileURL;

        public DownloadTask(String fileURL) {

            this.fileURL = fileURL;
        }

        @Override
        public void run() {

            try {

                String fileName =
                        fileURL.substring(
                                fileURL.lastIndexOf("/") + 1
                        );

                File file =
                        new File(fileName);

                long downloadedSize = 0;

                if (file.exists()) {

                    downloadedSize =
                            file.length();
                }

                URL url =
                        new URL(fileURL);

                HttpURLConnection connection =
                        (HttpURLConnection)
                                url.openConnection();

                connection.setRequestProperty(
                        "Range",
                        "bytes=" + downloadedSize + "-"
                );

                int fileSize =
                        connection.getContentLength()
                                + (int) downloadedSize;

                // файл уже існує
                if (file.exists()
                        && file.length() == fileSize) {

                    logArea.append(
                            "File already exists.\n"
                    );

                    return;
                }

                InputStream inputStream =
                        connection.getInputStream();

                RandomAccessFile outputFile =
                        new RandomAccessFile(
                                file,
                                "rw"
                        );

                outputFile.seek(downloadedSize);

                byte[] buffer =
                        new byte[4096];

                int bytesRead;

                logArea.append(
                        "Downloading started...\n"
                );

                while ((bytesRead =
                        inputStream.read(buffer)) != -1) {

                    synchronized (
                            MultiFileDownloaderGUI.this
                    ) {

                        while (paused) {

                            logArea.append(
                                    "Download paused...\n"
                            );

                            MultiFileDownloaderGUI.this.wait();
                        }
                    }

                    outputFile.write(
                            buffer,
                            0,
                            bytesRead
                    );
                }

                outputFile.close();

                inputStream.close();

                logArea.append(
                        "Download complete.\n"
                );

            } catch (Exception e) {

                logArea.append(
                        "Error: "
                                + e.getMessage()
                                + "\n"
                );
            }
        }
    }

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            new MultiFileDownloaderGUI()
                    .setVisible(true);
        });
    }
}