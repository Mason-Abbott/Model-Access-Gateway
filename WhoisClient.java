import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

public class WhoisClient {

    public static void main(String[] args) throws Exception {

        // The WHOIS server's address and port
        String host = "127.0.0.1";
        int port = 21043;

        // The user ID we want to look up
        String userId = "alice";

        // Connect to the WHOIS server
        try (Socket socket = new Socket(host, port)) {

            // -----------------------------
            // SEND THE WHOIS REQUEST
            // -----------------------------

            OutputStream out = socket.getOutputStream();

            // WHOIS requires CRLF: \r\n
            String request = userId + "\r\n";

            // Convert the request to ASCII bytes and send it
            out.write(request.getBytes(StandardCharsets.US_ASCII));

            // Make sure the data is actually sent
            out.flush();


            // -----------------------------
            // READ THE SERVER RESPONSE
            // -----------------------------

            InputStream input = socket.getInputStream();

            ByteArrayOutputStream buffer = new ByteArrayOutputStream();

            byte[] chunk = new byte[1024];

            int bytesRead;

            // Keep reading until the server closes the connection
            while ((bytesRead = input.read(chunk)) != -1) {

                buffer.write(chunk, 0, bytesRead);

                // WHOIS responses may be at most 8192 bytes
                if (buffer.size() > 8192) {
                    throw new IOException("WHOIS response too large");
                }
            }


            // Convert the received bytes into a String
            String response = buffer.toString(StandardCharsets.US_ASCII);


            // -----------------------------
            // PRINT THE FULL RESPONSE
            // -----------------------------

            System.out.println("WHOIS response:");
            System.out.println(response);


            // -----------------------------
            // FIND THE TIER
            // -----------------------------

            String tier = "DEFAULT";

            String[] lines = response.split("\\r?\\n");

            for (String line : lines) {

                if (line.regionMatches(true, 0, "Tier:", 0, 5)) {

                    tier = line.substring(5).trim();
                    break;
                }
            }

            System.out.println("Extracted tier: " + tier);
        }
    }
}