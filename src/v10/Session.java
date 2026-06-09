package v10;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.Socket;

public class Session implements Runnable {

    private final Socket socket;
    private final ChatRoom room;
    private final OutputStream out;

    private State state = State.READ_HEADER;

    private int bodyLength;

    private final ByteArrayOutputStream buffer = new ByteArrayOutputStream();

    public Session(Socket socket, ChatRoom room) throws Exception {

        this.socket = socket;
        this.room = room;
        this.out = socket.getOutputStream();
    }

    public void send(String body) throws Exception {

        String packet = Message.encode(body);

        out.write(packet.getBytes());
    }

    @Override
    public void run() {

        try {

            InputStream in = socket.getInputStream();

            byte[] chunk = new byte[1024];

            while (true) {

                int bytesRead = in.read(chunk);

                if (bytesRead == -1) {
                    break;
                }

                buffer.write(chunk, 0, bytesRead);

                parseMessages();
            }

        } catch (Exception e) {

            System.out.println(Thread.currentThread().getName() + " disconnected");
        } finally {

            room.leave(this);

            try {
                socket.close();
            } catch (Exception ignored) {
            }
        }
    }

    private void parseMessages() throws Exception {

        while (true) {

            byte[] data = buffer.toByteArray();

            if (state == State.READ_HEADER) {

                if (data.length < Message.HEADER_LENGTH) {

                    return;
                }

                String header = new String(data, 0, Message.HEADER_LENGTH);

                bodyLength = Integer.parseInt(header);

                removeBytes(Message.HEADER_LENGTH);

                state = State.READ_BODY;
            }

            if (state == State.READ_BODY) {

                data = buffer.toByteArray();

                if (data.length < bodyLength) {

                    return;
                }

                String message = new String(data, 0, bodyLength);

                removeBytes(bodyLength);

                System.out.println(Thread.currentThread().getName() + " -> " + message);

                room.broadcast(message, this);

                state = State.READ_HEADER;
            }
        }
    }

    private void removeBytes(int count) throws Exception {

        byte[] data = buffer.toByteArray();

        buffer.reset();

        buffer.write(data, count, data.length - count);
    }
}