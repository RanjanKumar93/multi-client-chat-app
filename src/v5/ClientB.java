package v5;

import java.io.OutputStream;
import java.net.Socket;
import java.util.Scanner;

public class ClientB {

    public static void main(String[] args) {

        try {

            Socket socket = new Socket("localhost", 8080);

            System.out.println("Client B Connected");

            Scanner scanner = new Scanner(System.in);

            OutputStream out = socket.getOutputStream();

            while (true) {

                String message = scanner.nextLine();

                out.write(("[B] " + message).getBytes());
            }

        } catch (Exception e) {

            e.printStackTrace();
        }
    }
}