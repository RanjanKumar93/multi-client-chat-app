package v5;

import java.io.InputStream;
import java.net.Socket;

public class ClientHandler implements Runnable {

    private final Socket socket;

    public ClientHandler(Socket socket) {
        this.socket = socket;
    }

    @Override
    public void run() {

        try {

            InputStream in = socket.getInputStream();

            byte[] buffer = new byte[1024];

            while (true) {

                int bytesRead = in.read(buffer);

                if (bytesRead == -1) {

                    System.out.println(Thread.currentThread().getName() + " disconnected");

                    break;
                }

                String message = new String(buffer, 0, bytesRead);

                System.out.println(Thread.currentThread().getName() + " -> " + message);
            }

            socket.close();

        } catch (Exception e) {

            System.out.println(Thread.currentThread().getName() + " crashed");
        }
    }
}