package v6;

import java.net.ServerSocket;
import java.net.Socket;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

public class Server {

    private static final Set<ClientHandler> clients =
            Collections.synchronizedSet(
                    new HashSet<>());

    public static void broadcast(
            String message,
            ClientHandler sender) {

        synchronized (clients) {

            for (ClientHandler client : clients) {

                if (client != sender) {

                    try {

                        client.send(message);

                    } catch (Exception e) {

                        e.printStackTrace();
                    }
                }
            }
        }
    }

    public static void removeClient(
            ClientHandler client) {

        clients.remove(client);

        System.out.println(
                "Client Removed. Total Clients = "
                        + clients.size());
    }

    public static void main(String[] args) {

        try {

            ServerSocket serverSocket =
                    new ServerSocket(8080);

            System.out.println(
                    "Chat Server Started");

            while (true) {

                Socket socket =
                        serverSocket.accept();

                System.out.println(
                        "New Client Connected");

                ClientHandler handler =
                        new ClientHandler(socket);

                clients.add(handler);

                System.out.println(
                        "Total Clients = "
                                + clients.size());

                Thread thread =
                        new Thread(handler);

                thread.start();
            }

        } catch (Exception e) {

            e.printStackTrace();
        }
    }
}