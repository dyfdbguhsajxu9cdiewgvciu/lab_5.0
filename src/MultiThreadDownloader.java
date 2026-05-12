import java.io.FileOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;

public class MultiThreadDownloader {

    private static final String FILE_URL =
            "https://proof.ovh.net/files/1Mb.dat";

    private static final int THREAD_COUNT = 4;

    public static void main(String[] args)
            throws Exception {

        URL url = new URL(FILE_URL);

        HttpURLConnection connection =
                (HttpURLConnection) url.openConnection();

        int fileSize = connection.getContentLength();

        System.out.println("File size: " + fileSize);

        int partSize = fileSize / THREAD_COUNT;

        for (int i = 0; i < THREAD_COUNT; i++) {

            int start = i * partSize;

            int end;

            if (i == THREAD_COUNT - 1) {
                end = fileSize - 1;
            } else {
                end = start + partSize - 1;
            }

            DownloadThread thread =
                    new DownloadThread(
                            FILE_URL,
                            start,
                            end,
                            i
                    );

            thread.start();
        }
    }
}

class DownloadThread extends Thread {

    private String url;
    private int start;
    private int end;
    private int part;

    public DownloadThread(
            String url,
            int start,
            int end,
            int part
    ) {

        this.url = url;
        this.start = start;
        this.end = end;
        this.part = part;
    }

    @Override
    public void run() {

        try {

            HttpURLConnection connection =
                    (HttpURLConnection)
                            new URL(url).openConnection();

            connection.setRequestProperty(
                    "Range",
                    "bytes=" + start + "-" + end
            );

            InputStream inputStream =
                    connection.getInputStream();

            FileOutputStream outputStream =
                    new FileOutputStream(
                            "part_" + part + ".dat"
                    );

            byte[] buffer = new byte[4096];

            int bytesRead;

            while ((bytesRead =
                    inputStream.read(buffer)) != -1) {

                outputStream.write(
                        buffer,
                        0,
                        bytesRead
                );
            }

            outputStream.close();
            inputStream.close();

            System.out.println(
                    "Part " + part + " downloaded"
            );

        } catch (Exception e) {

            e.printStackTrace();
        }
    }
}