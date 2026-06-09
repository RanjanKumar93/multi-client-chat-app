package old.p6;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

public class MiniHttpServer {
    private static final int PORT = 8080;

    public static void main(String[] args) {
        System.out.println("[HTTP SERVER] Initializing server on port " + PORT + "...");

        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            System.out.println("[HTTP SERVER] Up and running! Open your browser and go to http://localhost:" + PORT);

            while (true) {
                Socket socket = serverSocket.accept();

                BufferedReader reader = new BufferedReader(new InputStreamReader(socket.getInputStream()));

                String firstLine = reader.readLine();
                if (firstLine == null) {
                    socket.close();
                    continue;
                }

                System.out.println("\n[BROWSER REQUEST LINE] " + firstLine);

                // Print all incoming HTTP headers to the console so you can inspect them
                String headerLine;
                while ((headerLine = reader.readLine()) != null && !headerLine.isEmpty()) {
                    System.out.println("Header: " + headerLine);
                }

                String htmlBody = "<html>" +
                        "<head><title>Custom Java Server</title></head>" +
                        "<body style='font-family: Arial, sans-serif; text-align: center; margin-top: 50px;'>" +
                        "   <h1 style='color: #2c3e50;'>Hello Ranjan!</h1>" +
                        "   <p style='font-size: 18px; color: #7f8c8d;'>This page is served directly from your <b>raw TCP Socket</b> using the HTTP protocol.</p>" +
                        "   <div style='background: #ecf0f1; display: inline-block; padding: 15px; border-radius: 5px; font-weight: bold; color: #27ae60;'>" +
                        "       Status: 200 OK (Hand-crafted Byte Stream)" +
                        "   </div>" +
                        "</body>" +
                        "</html>";

                byte[] bodyBytes = htmlBody.getBytes(StandardCharsets.UTF_8);

                String httpResponseHeaders =
                        "HTTP/1.1 200 OK\r\n" +  // Status Line: Tells browser the request succeeded
                                "Content-Type: text/html; charset=UTF-8\r\n" + // Metadata: This is an HTML document
                                "Content-Length: " + bodyBytes.length + "\r\n" + // Metadata: How many bytes to read
                                "Connection: close\r\n" + // Protocol instruction: Close connection when done
                                "\r\n"; // IMPORTANT: A completely blank line must separate headers from body!

                // 5. Send everything back down the socket pipe to Chrome
                OutputStream output = socket.getOutputStream();


                output.write(httpResponseHeaders.getBytes(StandardCharsets.UTF_8));

                output.write(bodyBytes);

                output.flush();

                socket.close();
                System.out.println("[HTTP SERVER] Response delivered. Socket closed.");
            }
        } catch (IOException e) {
            System.err.println("[SERVER FAILURE] Exception caught: " + e.getMessage());
        }
    }
}