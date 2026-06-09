package v3;

import java.io.IOException;
import java.io.OutputStream;
import java.net.Socket;
import java.util.Scanner;

public class Client {

    public static void main(String[] args) throws IOException {

        Socket socket = new Socket("localhost", 8080);

        OutputStream outputStream = socket.getOutputStream();

        Scanner scanner = new Scanner(System.in);

        while (true) {

            String message = scanner.nextLine();

            outputStream.write(message.getBytes());
        }
    }
}