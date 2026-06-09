package old.p3;

import java.io.DataOutputStream;
import java.io.IOException;
import java.io.DataInputStream;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class ChatServer {
    private static final int PORT = 5000;

    private static final List<ClientHandler> clients = new CopyOnWriteArrayList<>();

    public static void main(String[] args) {
        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            System.out.println("[SERVER] Broadcast Chat Server running on port " + PORT);

            while (true) {
                Socket socket = serverSocket.accept();
                System.out.println("[SERVER] New connection from: " + socket.getRemoteSocketAddress());

                ClientHandler handler = new ClientHandler(socket);
                clients.add(handler);

                new Thread(handler).start();
            }
        } catch (IOException e) {
            System.err.println("[SERVER ERROR] Exception: " + e.getMessage());
        }
    }

    public static void broadcast(String message, ClientHandler sender) {
        for (ClientHandler client : clients) {
            if (client != sender) {
                client.sendMessage(message);
            }
        }
    }

    public static void removeClient(ClientHandler handler) {
        clients.remove(handler);
        System.out.println("[SERVER] Active client pool size: " + clients.size());
    }

    private static class ClientHandler implements Runnable {
        private final Socket socket;
        private DataOutputStream outputStream;
        private String clientUsername;

        public ClientHandler(Socket socket) {
            this.socket = socket;
        }

        @Override
        public void run() {
            try (
                    DataInputStream inputStream = new DataInputStream(socket.getInputStream());
            ) {
                outputStream = new DataOutputStream(socket.getOutputStream());

                this.clientUsername = inputStream.readUTF();
                String joinMessage = "[SYSTEM] " + clientUsername + " has joined the chat room!";
                System.out.println(joinMessage);
                broadcast(joinMessage, this);

                while (true) {
                    String clientMessage = inputStream.readUTF();
                    if ("exit".equalsIgnoreCase(clientMessage.trim())) {
                        break;
                    }

                    String formattedMessage = "[" + clientUsername + "]: " + clientMessage;
                    System.out.println(formattedMessage); // Log on server console
                    broadcast(formattedMessage, this);    // Echo out to everyone else
                }

            } catch (IOException e) {

            } finally {
                disconnect();
            }
        }

        public void sendMessage(String message) {
            try {
                outputStream.writeUTF(message);
                outputStream.flush();
            } catch (IOException e) {
                System.err.println("[WRITE ERROR] Failed to push message to " + clientUsername);
            }
        }

        private void disconnect() {
            removeClient(this);
            String leaveMessage = "[SYSTEM] " + clientUsername + " has left the chat.";
            System.out.println(leaveMessage);
            broadcast(leaveMessage, this);
            try {
                socket.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }
}