package v2;

import java.io.IOException;
import java.io.OutputStream;
import java.net.Socket;

public class Client {

    public static void main(String[] args) throws IOException {

        Socket socket = new Socket("localhost", 8080);

        OutputStream outputStream = socket.getOutputStream();

        String message1 = "Hello";
        String message2 = "World";

        outputStream.write(message1.getBytes());
        outputStream.write(message2.getBytes());

        System.out.println("Message Sent");
    }
}