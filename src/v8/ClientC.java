package v8;

import java.io.InputStream;
import java.io.OutputStream;
import java.net.Socket;
import java.util.Scanner;

public class ClientC {

    public static void main(String[] args) {

        try {

            Socket socket = new Socket("localhost", 8080);

            Thread writer = new Thread(() -> {

                try {

                    Scanner scanner = new Scanner(System.in);

                    OutputStream out = socket.getOutputStream();

                    while (true) {

                        String body = "[C] " + scanner.nextLine();

                        String packet = Message.encode(body);

                        out.write(packet.getBytes());
                    }

                } catch (Exception e) {
                    e.printStackTrace();
                }
            });

            Thread reader = new Thread(() -> {

                try {

                    InputStream in = socket.getInputStream();

                    byte[] buffer = new byte[1024];

                    while (true) {

                        int bytesRead = in.read(buffer);

                        if (bytesRead == -1) {
                            break;
                        }

                        String packet = new String(buffer, 0, bytesRead);

                        String message = Message.decode(packet);

                        System.out.println(message);
                    }

                } catch (Exception e) {
                    e.printStackTrace();
                }
            });

            reader.start();
            writer.start();

        } catch (Exception e) {

            e.printStackTrace();
        }
    }
}