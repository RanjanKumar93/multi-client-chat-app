package v7;

import java.io.InputStream;
import java.io.OutputStream;
import java.net.Socket;

public class Session implements Runnable {

    private final Socket socket;
    private final ChatRoom room;
    private final OutputStream out;

    public Session(
            Socket socket,
            ChatRoom room) throws Exception {

        this.socket = socket;
        this.room = room;
        this.out = socket.getOutputStream();
    }

    public void send(String message)
            throws Exception {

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

                room.broadcast(
                        message,
                        this);
            }

        } catch (Exception e) {

            System.out.println(
                    Thread.currentThread().getName()
                            + " disconnected");
        } finally {

            room.leave(this);

            try {
                socket.close();
            } catch (Exception ignored) {
            }
        }
    }
}