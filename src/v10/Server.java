package v10;

import java.net.ServerSocket;
import java.net.Socket;

public class Server {

    public static void main(String[] args) {

        try {

            ServerSocket serverSocket = new ServerSocket(8080);

            ChatRoom room = new ChatRoom();

            System.out.println("Chat Server Started");

            while (true) {

                Socket socket = serverSocket.accept();

                Session session = new Session(socket, room);

                room.join(session);

                new Thread(session).start();
            }

        } catch (Exception e) {

            e.printStackTrace();
        }
    }
}