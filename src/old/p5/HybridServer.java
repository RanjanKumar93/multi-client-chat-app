package old.p5;

import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class HybridServer {
    private static final int PORT = 5000;
    private static final List<ClientHandler> clients = new CopyOnWriteArrayList<>();

    public static void main(String[] args) {
        System.out.println("[SERVER] Global Hybrid Chat & File Server starting on port " + PORT);
        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            while (true) {
                Socket socket = serverSocket.accept();
                ClientHandler handler = new ClientHandler(socket);
                clients.add(handler);
                new Thread(handler).start();
            }
        } catch (IOException e) {
            System.err.println("[SERVER CRASH]: " + e.getMessage());
        }
    }

    public static void broadcastMessage(String message, ClientHandler sender) {
        for (ClientHandler client : clients) {
            if (client != sender) {
                client.sendTextNotification(message);
            }
        }
    }

    public static void broadcastFile(String fileName, long fileSize, DataInputStream fileSourceStream, ClientHandler sender) throws IOException {
        for (ClientHandler client : clients) {
            if (client != sender) {
                client.prepareForIncomingFile(fileName, fileSize);
            }
        }

        byte[] buffer = new byte[4096];
        long totalRead = 0;
        int bytesRead;

        while (totalRead < fileSize &&
                (bytesRead = fileSourceStream.read(buffer, 0, (int)Math.min(buffer.length, fileSize - totalRead))) != -1) {

            totalRead += bytesRead;

            for (ClientHandler client : clients) {
                if (client != sender) {
                    client.sendFileChunk(buffer, bytesRead);
                }
            }
        }

        for (ClientHandler client : clients) {
            if (client != sender) {
                client.flushStream();
            }
        }

        System.out.println("[SERVER] Successfully broadcasted file '" + fileName + "' to all active peers.");
    }

    public static void removeClient(ClientHandler handler) {
        clients.remove(handler);
    }

    private static class ClientHandler implements Runnable {
        private final Socket socket;
        private DataInputStream dis;
        private DataOutputStream dos;
        private String username;

        public ClientHandler(Socket socket) {
            this.socket = socket;
        }

        @Override
        public void run() {
            try {
                dis = new DataInputStream(socket.getInputStream());
                dos = new DataOutputStream(socket.getOutputStream());

                this.username = dis.readUTF();
                System.out.println("[SYSTEM] " + username + " connected.");
                broadcastMessage("[SYSTEM] " + username + " has joined the room.", this);

                while (true) {
                    int dataType = dis.readByte();

                    if (dataType == 1) {
                        String chatMsg = dis.readUTF();
                        if ("exit".equalsIgnoreCase(chatMsg.trim())) break;

                        System.out.println("[" + username + "]: " + chatMsg);
                        broadcastMessage("[" + username + "]: " + chatMsg, this);

                    } else if (dataType == 2) {
                        String fileName = dis.readUTF();
                        long fileSize = dis.readLong();
                        System.out.println("[SERVER] Broadcasting file from " + username + ": " + fileName + " (" + fileSize + " bytes)");

                        broadcastFile(fileName, fileSize, dis, this);
                        broadcastMessage("[SYSTEM] " + username + " shared a file: " + fileName, this);
                    }
                }
            } catch (IOException e) {
            } finally {
                disconnect();
            }
        }

        public void sendTextNotification(String msg) {
            try {
                dos.writeByte(1);
                dos.writeUTF(msg);
                dos.flush();
            } catch (IOException e) {
                System.err.println("Error pushing text to " + username);
            }
        }

        public void prepareForIncomingFile(String fileName, long fileSize) throws IOException {
            dos.writeByte(2);
            dos.writeUTF(fileName);
            dos.writeLong(fileSize);
        }

        public void sendFileChunk(byte[] buffer, int length) throws IOException {
            dos.write(buffer, 0, length);
        }

        public void flushStream() throws IOException {
            dos.flush();
        }

        private void disconnect() {
            removeClient(this);
            System.out.println("[SYSTEM] " + username + " disconnected.");
            broadcastMessage("[SYSTEM] " + username + " has left the room.", this);
            try { socket.close(); } catch (IOException e) { e.printStackTrace(); }
        }
    }
}