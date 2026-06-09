package old.p1;

import java.io.DataOutputStream;
import java.io.IOException;
import java.net.Socket;

public class Client {
    public static void main(String[] args) {

        String serverAddress = "localhost";
        int serverPort = 5000;

        try {
            System.out.println("[CLIENT] Attempting to connect to " + serverAddress + ":" + serverPort);

            Socket socket = new Socket(serverAddress, serverPort);
            System.out.println("[CLIENT] Connected to server!");

            DataOutputStream outputStream = new DataOutputStream(socket.getOutputStream());

            String messageToSend = "Ranjan is learning sockets from scratch!";
            System.out.println("[CLIENT] Sending message: " + messageToSend);
            
            outputStream.writeUTF(messageToSend);
            outputStream.flush();

            System.out.println("[CLIENT] Closing connection...");
            outputStream.close();
            socket.close();

        } catch (IOException e) {
            System.err.println("[CLIENT ERROR] Connection failed: " + e.getMessage());
            System.err.println("[FIX]: Did you forget to start old.p1.Server.java first?");
        }
    }
}