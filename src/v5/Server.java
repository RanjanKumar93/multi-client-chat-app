package v5;

import java.net.ServerSocket;
import java.net.Socket;

public class Server {

    public static void main(String[] args) {

        try {

            ServerSocket serverSocket = new ServerSocket(8080);

            System.out.println("Server Started");

            while (true) {

                Socket socket = serverSocket.accept();

                System.out.println("New Client Connected");

                ClientHandler handler = new ClientHandler(socket);

                Thread thread = new Thread(handler);

                thread.start();
            }

        } catch (Exception e) {

            e.printStackTrace();
        }
    }
}