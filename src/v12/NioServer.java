package v12;

import java.net.InetSocketAddress;
import java.nio.ByteBuffer;
import java.nio.channels.*;
import java.util.Iterator;
import java.util.Set;

public class NioServer {

    public static void main(String[] args) {

        try {

            Selector selector = Selector.open();

            ServerSocketChannel server = ServerSocketChannel.open();

            server.bind(new InetSocketAddress(8080));

            server.configureBlocking(false);

            server.register(selector, SelectionKey.OP_ACCEPT);

            System.out.println("NIO Server Started");

            while (true) {

                selector.select();

                Set<SelectionKey> keys = selector.selectedKeys();

                Iterator<SelectionKey> iterator = keys.iterator();

                while (iterator.hasNext()) {

                    SelectionKey key = iterator.next();

                    iterator.remove();

                    if (key.isAcceptable()) {

                        ServerSocketChannel serverChannel = (ServerSocketChannel) key.channel();

                        SocketChannel client = serverChannel.accept();

                        System.out.println("wait started");
                        Thread.sleep(10000);
                        System.out.println("Wait Ended");

                        client.configureBlocking(false);

                        client.register(selector, SelectionKey.OP_READ);

                        System.out.println("Connected -> " + client.getRemoteAddress());
                    }

                    if (key.isReadable()) {

                        SocketChannel client = (SocketChannel) key.channel();

                        ByteBuffer buffer = ByteBuffer.allocate(1024);

                        int bytesRead = client.read(buffer);

                        if (bytesRead == -1) {

                            System.out.println("Disconnected -> " + client.getRemoteAddress());

                            client.close();

                            continue;
                        }

                        System.out.println("\nAFTER READ");

                        System.out.println("Position = " + buffer.position());

                        System.out.println("Limit = " + buffer.limit());

                        System.out.println("Capacity = " + buffer.capacity());

                        buffer.flip();

                        System.out.println("\nAFTER FLIP");

                        System.out.println("Position = " + buffer.position());

                        System.out.println("Limit = " + buffer.limit());

                        System.out.println("Capacity = " + buffer.capacity());

                        byte[] data = new byte[buffer.remaining()];

                        buffer.get(data);

                        String message = new String(data);

                        System.out.println(client.getRemoteAddress() + " -> " + message);

                        System.out.println("\nAFTER GET");

                        System.out.println("Position = " + buffer.position());

                        System.out.println("Limit = " + buffer.limit());

                        buffer.clear();

                        System.out.println("\nAFTER CLEAR");

                        System.out.println("Position = " + buffer.position());

                        System.out.println("Limit = " + buffer.limit());

                        System.out.println("Capacity = " + buffer.capacity());
                    }
                }
            }

        } catch (Exception e) {

            e.printStackTrace();
        }
    }
}