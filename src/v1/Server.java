package v1;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

public class Server {

    public static void main(String[] args) throws IOException {

        ServerSocket serverSocket = new ServerSocket(8080);

        System.out.println("Server started...");
        System.out.println("Waiting for client...");

        Socket socket = serverSocket.accept();

        System.out.println("Client connected!");
    }
}