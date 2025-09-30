import java.io.*;
import java.net.*;

public class P2 {
    private static PrintWriter logger;

    private static Socket connectWithRetry(String host, int port, int maxAttempts, long delayMs) throws IOException {
        int attempts = 0;
        while (true) {
            try {
                return new Socket(host, port);
            } catch (IOException e) {
                attempts++;
                if (attempts >= maxAttempts) throw e;
                try { Thread.sleep(delayMs); } catch (InterruptedException ie) { Thread.currentThread().interrupt(); throw new IOException("Interrupted", ie); }
            }
        }
    }

    private static void log(String s) {
        System.out.println(s);
        if (logger != null) logger.println(s);
    }

    public static void main(String[] args) {
        try {
            logger = new PrintWriter(new FileWriter("P2_output.txt", true), true);

            // P1 -> P2 (server)
            try (ServerSocket server = new ServerSocket(5002);
                 Socket socketIn = server.accept();
                 BufferedReader in = new BufferedReader(new InputStreamReader(socketIn.getInputStream()))) {
                String primit = in.readLine();
                log("P2 a primit de la P1: " + primit);

                // P2 -> P3 (client)
                try (Socket socketOut = connectWithRetry("localhost", 5003, 60, 200);
                     PrintWriter out = new PrintWriter(socketOut.getOutputStream(), true)) {
                    String send = primit + " (redirectionat de P2)";
                    out.println(send);
                    log("P2 a trimis catre P3: " + send);
                }
            }

        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            if (logger != null) logger.close();
        }
    }
}
