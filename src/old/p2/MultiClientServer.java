package old.p2;

import java.io.DataInputStream;
import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

public class MultiClientServer {
    public static void main(String[] args) {
        int port = 5000;

        try (ServerSocket serverSocket = new ServerSocket(port)) {
            System.out.println("[SERVER] Multi-old.p1.Client old.p1.Server started on port " + port);


            while (true) {
                System.out.println("[SERVER] Waiting for next client...");
                Socket socket = serverSocket.accept();

                System.out.println("[SERVER] New client connected from: " + socket.getRemoteSocketAddress());

                ClientHandler clientTask = new ClientHandler(socket);

                Thread thread = new Thread(clientTask);
                thread.start();
            }

        } catch (IOException e) {
            System.err.println("[SERVER ERROR] old.p1.Server crash: " + e.getMessage());
        }
    }

    private static class ClientHandler implements Runnable {
        private final Socket socket;

        public ClientHandler(Socket socket) {
            this.socket = socket;
        }

        @Override
        public void run() {
            try (DataInputStream inputStream = new DataInputStream(socket.getInputStream())) {

                System.out.println("[" + Thread.currentThread().getName() + "] Worker started processing client.");

                while (true) {
                    try {
                        String message = inputStream.readUTF();
                        System.out.println("[RECEIVED from " + socket.getRemoteSocketAddress() + "]: " + message);

                        if ("exit".equalsIgnoreCase(message.trim())) {
                            System.out.println("[SERVER] old.p1.Client requested disconnect.");
                            break;
                        }
                    } catch (IOException e) {
                        System.out.println("[SERVER] old.p1.Client disconnected abruptly.");
                        break;
                    }
                }

            } catch (IOException e) {
                System.err.println("[WORKER ERROR] Stream setup failed: " + e.getMessage());
            } finally {
                try {
                    socket.close();
                    System.out.println("[SERVER] Cleaned up socket resources for client.");
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
    }
}