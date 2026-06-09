package v7;

import java.io.InputStream;
import java.io.OutputStream;
import java.net.Socket;
import java.util.Scanner;

public class ClientB {

    public static void main(String[] args) {

        try {

            Socket socket =
                    new Socket("localhost", 8080);

            System.out.println(
                    "Client B Connected");

            Thread writer =
                    new Thread(() -> {

                        try {

                            Scanner scanner =
                                    new Scanner(System.in);

                            OutputStream out =
                                    socket.getOutputStream();

                            while (true) {

                                String msg =
                                        scanner.nextLine();

                                out.write(
                                        ("[B] " + msg)
                                                .getBytes());
                            }

                        } catch (Exception e) {

                            e.printStackTrace();
                        }
                    });

            Thread reader =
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
                                    break;
                                }

                                String msg =
                                        new String(
                                                buffer,
                                                0,
                                                bytesRead);

                                System.out.println(msg);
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