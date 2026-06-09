package v4;

import java.io.InputStream;
import java.io.OutputStream;
import java.net.ServerSocket;
import java.net.Socket;

public class Server {

    public static void main(String[] args) {

        try {
            ServerSocket serverSocket = new ServerSocket(8080);

            System.out.println("Waiting for client...");

            Socket socket = serverSocket.accept();

            System.out.println("Client Connected!");

            InputStream in = socket.getInputStream();
            OutputStream out = socket.getOutputStream();

            byte[] buffer = new byte[1024];

            while (true) {

                int bytesRead = in.read(buffer);

                if (bytesRead == -1) {
                    System.out.println("Client disconnected");
                    break;
                }

                String message =
                        new String(buffer, 0, bytesRead);

                System.out.println("Received: " + message);

                String response =
                        "Echo: " + message;

                out.write(response.getBytes());
            }

            socket.close();
            serverSocket.close();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}