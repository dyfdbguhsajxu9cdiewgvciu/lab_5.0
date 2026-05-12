import java.io.*;
import java.net.URL;
import java.net.URLConnection;

public class SingleThreadDownloader {

    public static void main(String[] args) {

        String fileURL =
                "https://speed.hetzner.de/1MB.bin";

        String saveFile =
                "downloaded_file.bin";

        try {

            URL url = new URL(fileURL);

            URLConnection connection =
                    url.openConnection();

            InputStream inputStream =
                    connection.getInputStream();

            FileOutputStream outputStream =
                    new FileOutputStream(saveFile);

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
                    "Download complete!"
            );

        } catch (Exception e) {

            e.printStackTrace();
        }
    }
}