package v8;

public class Message {

    private static final int HEADER_LENGTH = 4;

    public static String encode(String body) {

        int length = body.length();

        String header = String.format("%04d", length);

        return header + body;
    }

    public static String decode(String packet) {

        String header = packet.substring(0, HEADER_LENGTH);

        int length = Integer.parseInt(header);

        return packet.substring(HEADER_LENGTH, HEADER_LENGTH + length);
    }
}