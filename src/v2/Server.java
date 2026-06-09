package v2;

import java.io.IOException;
import java.io.InputStream;
import java.net.ServerSocket;
import java.net.Socket;

public class Server {

    public static void main(String[] args) throws IOException {

        ServerSocket serverSocket = new ServerSocket(8080);

        System.out.println("Waiting for client...");

        Socket socket = serverSocket.accept();

        System.out.println("Client connected!");

        InputStream inputStream = socket.getInputStream();

        byte[] buffer = new byte[1024];
        byte[] buffer2 = new byte[1024];

        int bytesRead = inputStream.read(buffer);
        int bytesRead2 = inputStream.read(buffer2);

        System.out.println("Bytes Read = " + bytesRead);

        String message = new String(buffer, 0, bytesRead);

        System.out.println("Message = " + message);



        System.out.println("Bytes Read = " + bytesRead2);

        String message2 = new String(buffer2, 0, bytesRead2);

        System.out.println("Message = " + message2);

    }
}
