package old.p4;

import java.io.DataInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

public class FileServer {
    private static final int PORT = 5001;

    public static void main(String[] args) {
        System.out.println("[SERVER] Starting File Receiver Server on port " + PORT);

        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            while (true) {
                System.out.println("\n[SERVER] Waiting for file transfer incoming request...");
                Socket socket = serverSocket.accept();
                System.out.println("[SERVER] Client connected: " + socket.getRemoteSocketAddress());

                DataInputStream dis = new DataInputStream(socket.getInputStream());

                String fileName = dis.readUTF();
                long fileSize = dis.readLong();
                System.out.println("[SERVER] Receiving file: " + fileName + " (" + fileSize + " bytes)");

                String savePath = "C:\\Users\\rk093\\Desktop\\RK-Projects\\chat-app-low-level\\src\\p4\\server_received_" + fileName;

                try (FileOutputStream fos = new FileOutputStream(savePath)) {
                    byte[] buffer = new byte[4096];
                    int bytesRead;
                    long totalBytesReceived = 0;

                    while (totalBytesReceived < fileSize &&
                            (bytesRead = dis.read(buffer, 0, (int)Math.min(buffer.length, fileSize - totalBytesReceived))) != -1) {

                        fos.write(buffer, 0, bytesRead);
                        totalBytesReceived += bytesRead;
                    }

                    fos.flush();
                    System.out.println("[SERVER] Transfer complete! File securely saved at: " + savePath);
                } catch (IOException e) {
                    System.err.println("[SERVER ERROR] Error writing file to disk: " + e.getMessage());
                } finally {
                    socket.close();
                }
            }
        } catch (IOException e) {
            System.err.println("[SERVER ERROR] Port binding exception: " + e.getMessage());
        }
    }
}