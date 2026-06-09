package v3;

import java.io.IOException;
import java.io.InputStream;
import java.net.ServerSocket;
import java.net.Socket;

public class Server {

    public static void main(String[] args) throws IOException {

        ServerSocket serverSocket = new ServerSocket(8080);

        System.out.println("Waiting for client...");

        Socket socket = serverSocket.accept();

        System.out.println("Client connected!");

        InputStream inputStream = socket.getInputStream();

        byte[] buffer = new byte[1024];

        while (true) {
            int bytesRead = inputStream.read(buffer);

            if (bytesRead == -1) {
                break;
            }

            String message = new String(buffer, 0, bytesRead);

            System.out.println("Client: " + message);
        }

    }
}
