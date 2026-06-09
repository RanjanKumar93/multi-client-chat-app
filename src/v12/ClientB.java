package v12;

import java.io.OutputStream;
import java.net.Socket;
import java.util.Scanner;

public class ClientB {

    public static void main(String[] args) throws Exception {

        Socket socket = new Socket("localhost", 8080);

        Scanner scanner = new Scanner(System.in);

        OutputStream out = socket.getOutputStream();

        while (true) {

            String message = "[B] " + scanner.nextLine();

            out.write(message.getBytes());
        }
    }
}