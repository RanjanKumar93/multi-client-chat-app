package old.p5.client1;

import java.io.*;
import java.net.Socket;
import java.util.Scanner;

public class HybridClient {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        System.out.print("Enter username: ");
        String username = scanner.nextLine();

        try {
            Socket socket = new Socket("localhost", 5000);
            DataOutputStream dos = new DataOutputStream(socket.getOutputStream());
            DataInputStream dis = new DataInputStream(socket.getInputStream());

            dos.writeUTF(username);
            dos.flush();

            Thread listener = new Thread(() -> {
                try {
                    while (true) {
                        int type = dis.readByte();

                        if (type == 1) {
                            String msg = dis.readUTF();
                            System.out.println("\n" + msg);
                            System.out.print("> ");
                        }
                        else if (type == 2) {
                            String fileName = dis.readUTF();
                            long fileSize = dis.readLong();


                            String receivePath = "C:\\Users\\rk093\\Desktop\\RK-Projects\\chat-app-low-level\\src\\p5\\client1\\client_" + username + "_download_" + fileName;
                            System.out.println("\n[SYSTEM] Receiving shared file stream: " + fileName + "...");

                            try (FileOutputStream fos = new FileOutputStream(receivePath)) {
                                byte[] buffer = new byte[4096];
                                int bytesRead;
                                long totalReceived = 0;

                                while (totalReceived < fileSize &&
                                        (bytesRead = dis.read(buffer, 0, (int)Math.min(buffer.length, fileSize - totalReceived))) != -1) {
                                    fos.write(buffer, 0, bytesRead);
                                    totalReceived += bytesRead;
                                }
                                fos.flush();
                                System.out.println("\n[SYSTEM] File downloaded completely! Saved as: " + receivePath);
                                System.out.print("> ");
                            }
                        }
                    }
                } catch (IOException e) {
                    System.out.println("\n[SYSTEM] Connection to chat server disconnected.");
                }
            });

            listener.start();

            System.out.println("Connected to Hub! Commands:\n- Type anything to chat\n- Type '/sendfile <filename>' to push files to everyone\n- Type 'exit' to quit\n-----------------------------------------");

            while (true) {
                System.out.print("> ");
                String input = scanner.nextLine();

                if (input.startsWith("/sendfile ")) {
                    String filePath = input.substring(10).trim();
                    File file = new File(filePath);

                    if (!file.exists()) {
                        System.out.println("[ERROR] File location invalid.");
                        continue;
                    }

                    dos.writeByte(2);
                    dos.writeUTF(file.getName());
                    dos.writeLong(file.length());

                    try (FileInputStream fis = new FileInputStream(file)) {
                        byte[] buffer = new byte[4096];
                        int bytesRead;
                        while ((bytesRead = fis.read(buffer)) != -1) {
                            dos.write(buffer, 0, bytesRead);
                        }
                    }
                    dos.flush();
                    System.out.println("[SUCCESS] Sent file out to group loop!");

                } else {
                    dos.writeByte(1);
                    dos.writeUTF(input);
                    dos.flush();

                    if ("exit".equalsIgnoreCase(input.trim())) break;
                }
            }

            socket.close();
        } catch (IOException e) {
            System.err.println("[CLIENT ERROR]: " + e.getMessage());
        } finally {
            scanner.close();
        }
    }
}