package old.p3;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.Socket;
import java.util.Scanner;

public class ChatClient {
    public static void main(String[] args) {
        String host = "localhost";
        int port = 5000;
        Scanner scanner = new Scanner(System.in);

        System.out.print("Enter your username: ");
        String username = scanner.nextLine();

        try {
            Socket socket = new Socket(host, port);
            DataOutputStream outputStream = new DataOutputStream(socket.getOutputStream());
            DataInputStream inputStream = new DataInputStream(socket.getInputStream());

            outputStream.writeUTF(username);
            outputStream.flush();
            System.out.println("[CLIENT] Successfully joined the broadcast server.\n");

            Thread readThread = new Thread(() -> {
                try {
                    while (true) {
                        String incomingMsg = inputStream.readUTF();

                        System.out.println(incomingMsg);
                        System.out.print("> ");

                    }
                } catch (IOException e) {
                    System.out.println("\n[SYSTEM] Disconnected from server.");
                }
            });
            readThread.start();

            // 3. Main thread stays here to read keyboard inputs and send them out
            while (true) {
                System.out.print("> ");
                String message = scanner.nextLine();

                outputStream.writeUTF(message);
                outputStream.flush();

                if ("exit".equalsIgnoreCase(message.trim())) {
                    System.out.println("[CLIENT] Exiting chat application...");
                    break;
                }
            }

            socket.close();
        } catch (IOException e) {
            System.err.println("[CLIENT ERROR] Could not connect or communication lost: " + e.getMessage());
        } finally {
            scanner.close();
        }
    }
}