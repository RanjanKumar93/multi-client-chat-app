package v11;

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

                        client.configureBlocking(false);

                        client.register(selector, SelectionKey.OP_READ);

                        System.out.println("Client Connected -> " + client.getRemoteAddress());
                    }

                    if (key.isReadable()) {

                        SocketChannel client = (SocketChannel) key.channel();

                        ByteBuffer buffer = ByteBuffer.allocate(1024);

                        int bytesRead = client.read(buffer);

                        if (bytesRead == -1) {

                            System.out.println("Client Disconnected");

                            client.close();

                            continue;
                        }

                        buffer.flip();

                        byte[] bytes = new byte[buffer.remaining()];

                        buffer.get(bytes);

                        String message = new String(bytes);

                        System.out.println(client.getRemoteAddress() + " -> " + message);
                    }
                }
            }

        } catch (Exception e) {

            e.printStackTrace();
        }
    }
}