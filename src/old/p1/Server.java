package old.p1;

import java.io.DataInputStream;
import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

public class Server {
    public static void main(String[] args) {

        int port = 5000;

        try {
    
            ServerSocket serverSocket = new ServerSocket(port);
            System.out.println("[SERVER] Started on port " + port);
            System.out.println("[SERVER] Waiting for a client to connect...");

            Socket socket = serverSocket.accept(); 
            System.out.println("[SERVER] A client has successfully connected!");

            DataInputStream inputStream = new DataInputStream(socket.getInputStream());

            String message = inputStream.readUTF();
            System.out.println("[SERVER] Received message: " + message);

            System.out.println("[SERVER] Closing connection...");
            inputStream.close();
            socket.close();
            serverSocket.close();

        } catch (IOException e) {
            System.err.println("[SERVER ERROR] Something went wrong: " + e.getMessage());
            e.printStackTrace();
        }
    }
}