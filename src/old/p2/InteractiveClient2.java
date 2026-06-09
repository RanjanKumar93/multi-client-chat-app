package old.p2;

import java.io.DataOutputStream;
import java.io.IOException;
import java.net.Socket;
import java.util.Scanner;

public class InteractiveClient2 {
    public static void main(String[] args) {
        String serverAddress = "localhost";
        int port = 5000;
        Scanner consoleScanner = new Scanner(System.in);

        try (Socket socket = new Socket(serverAddress, port);
             DataOutputStream outputStream = new DataOutputStream(socket.getOutputStream())) {

            System.out.println("[CLIENT] Connected to server at " + serverAddress + ":" + port);
            System.out.println("Type messages below. Type 'exit' to quit.\n-----------------------------------");

            while (true) {
                System.out.print("> ");
                String userInput = consoleScanner.nextLine();

                // Send the text across the TCP pipe
                outputStream.writeUTF(userInput);
                outputStream.flush();

                if ("exit".equalsIgnoreCase(userInput.trim())) {
                    System.out.println("[CLIENT] Exiting chat session...");
                    break;
                }
            }

        } catch (IOException e) {
            System.err.println("[CLIENT ERROR] Connection lost or failed: " + e.getMessage());
        } finally {
            consoleScanner.close();
        }
    }
}