package v10;

public class Message {

    public static final int HEADER_LENGTH = 4;

    public static String encode(String body) {

        String header = String.format("%04d", body.length());

        return header + body;
    }
}