package v4;

import java.io.InputStream;
import java.io.OutputStream;
import java.net.Socket;
import java.util.Scanner;

public class Client2 {

    public static void main(String[] args) {

        try {

            Socket socket =
                    new Socket("localhost", 8080);

            System.out.println("Connected to server");

            Thread writerThread =
                    new Thread(() -> {

                        try {

                            Scanner scanner =
                                    new Scanner(System.in);

                            OutputStream out =
                                    socket.getOutputStream();

                            while (true) {

                                String message =
                                        scanner.nextLine();

                                out.write(
                                        message.getBytes());
                            }

                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    });

            Thread readerThread =
                    new Thread(() -> {

                        try {

                            InputStream in =
                                    socket.getInputStream();

                            byte[] buffer =
                                    new byte[1024];

                            while (true) {

                                int bytesRead =
                                        in.read(buffer);

                                if (bytesRead == -1) {
                                    System.out.println(
                                            "Server disconnected");
                                    break;
                                }

                                String message =
                                        new String(
                                                buffer,
                                                0,
                                                bytesRead);

                                System.out.println(message);
                            }

                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    });

            readerThread.start();
            writerThread.start();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}