package v6;

import java.io.InputStream;
import java.io.OutputStream;
import java.net.Socket;

public class ClientHandler implements Runnable {

    private final Socket socket;
    private final OutputStream out;

    public ClientHandler(Socket socket) throws Exception {

        this.socket = socket;
        this.out = socket.getOutputStream();
    }

    public void send(String message) throws Exception {

        out.write(message.getBytes());
    }

    @Override
    public void run() {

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

                String message =
                        new String(
                                buffer,
                                0,
                                bytesRead);

                System.out.println(
                        Thread.currentThread().getName()
                                + " -> "
                                + message);

                Server.broadcast(
                        message,
                        this);
            }

        } catch (Exception e) {

            System.out.println(
                    Thread.currentThread().getName()
                            + " disconnected");
        } finally {

            Server.removeClient(this);

            try {
                socket.close();
            } catch (Exception ignored) {
            }
        }
    }
}