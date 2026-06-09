package old.p4.client;

import java.io.DataOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.net.Socket;

public class FileClient {
    public static void main(String[] args) {
        String host = "localhost";
        int port = 5001;

        // CHANGE THIS PATH to point to a real file on your own computer!
        // Example: "C:/Users/Ranjan/Documents/notes.pdf" or "/Users/ranjan/Downloads/photo.jpg"
        String filePath = "C:\\Users\\rk093\\Desktop\\RK-Projects\\chat-app-low-level\\src\\p4\\client\\test.txt";

        File file = new File(filePath);

        if (!file.exists()) {
            System.out.println("[CLIENT ERROR] Target file does not exist at path: " + file.getAbsolutePath());
            System.out.println("[FIX] Please create a dummy file or change the filePath variable to a real file.");
            return;
        }

        System.out.println("[CLIENT] Preparing to transfer: " + file.getName() + " (" + file.length() + " bytes)");

        try (
                Socket socket = new Socket(host, port);
                DataOutputStream dos = new DataOutputStream(socket.getOutputStream());
                FileInputStream fis = new FileInputStream(file)
        ) {
            System.out.println("[CLIENT] Connected to file server at " + host + ":" + port);

            dos.writeUTF(file.getName());
            dos.writeLong(file.length());
            dos.flush();

            byte[] buffer = new byte[4096];
            int bytesRead;
            long totalBytesSent = 0;

            System.out.println("[CLIENT] Uploading data packets...");

            while ((bytesRead = fis.read(buffer)) != -1) {
                dos.write(buffer, 0, bytesRead);
                totalBytesSent += bytesRead;
            }

            dos.flush();
            System.out.println("[CLIENT] Upload successful! Total bytes streamed: " + totalBytesSent);

        } catch (IOException e) {
            System.err.println("[CLIENT ERROR] Transfer aborted: " + e.getMessage());
        }
    }
}