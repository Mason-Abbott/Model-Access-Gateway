import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

public class RedisClient {

    public static void main(String[] args) throws Exception {

        // Redis server information
        String host = "127.0.0.1";
        int port = 21379;

        // The key whose counter we want to increment
        String key = "test:mykey";

        // Connect to the Redis server
        try (Socket socket = new Socket(host, port)) {

            // --------------------------------
            // BUILD THE RESP2 COMMAND
            // --------------------------------

            byte[] keyBytes = key.getBytes(StandardCharsets.US_ASCII);

            String command =
                    "*2\r\n"
                    + "$4\r\n"
                    + "INCR\r\n"
                    + "$" + keyBytes.length + "\r\n"
                    + key + "\r\n";

            // --------------------------------
            // SEND THE COMMAND
            // --------------------------------

            OutputStream out = socket.getOutputStream();

            out.write(command.getBytes(StandardCharsets.US_ASCII));
            out.flush();


            // --------------------------------
            // READ THE REDIS RESPONSE
            // --------------------------------

            InputStream input = socket.getInputStream();

            ByteArrayOutputStream buffer = new ByteArrayOutputStream();

            int previous = -1;
            int current;

            // Read until we find CRLF
            while ((current = input.read()) != -1) {

                if (previous == '\r' && current == '\n') {
                    break;
                }

                if (current != '\r') {
                    buffer.write(current);
                }

                previous = current;
            }

            // Convert response bytes to a String
            String response =
                    buffer.toString(StandardCharsets.US_ASCII);


            // --------------------------------
            // PARSE THE INTEGER RESPONSE
            // --------------------------------

            if (response.length() == 0 || response.charAt(0) != ':') {
                System.err.println("Unexpected Redis response: " + response);
                return;
            }

            long value = Long.parseLong(response.substring(1));

            System.out.println("Redis response: " + response);
            System.out.println("Counter value: " + value);
        }
    }
}