package v7;

import java.net.ServerSocket;
import java.net.Socket;

public class Server {

    public static void main(String[] args) {

        try {

            ServerSocket serverSocket =
                    new ServerSocket(8080);

            ChatRoom room =
                    new ChatRoom();

            System.out.println(
                    "Chat Server Started");

            while (true) {

                Socket socket =
                        serverSocket.accept();

                System.out.println(
                        "New Client Connected");

                Session session =
                        new Session(
                                socket,
                                room);

                room.join(session);

                Thread thread =
                        new Thread(session);

                thread.start();
            }

        } catch (Exception e) {

            e.printStackTrace();
        }
    }
}