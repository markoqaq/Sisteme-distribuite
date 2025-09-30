import java.io.*;
import java.net.*;

public class P1 {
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
        String mesaj = "Salut din P1!";
        try {
            logger = new PrintWriter(new FileWriter("P1_output.txt", true), true);

            // 1) P1 -> P2
            try (Socket socketOut = connectWithRetry("localhost", 5002, 60, 200);
                 PrintWriter out = new PrintWriter(socketOut.getOutputStream(), true)) {
                out.println(mesaj);
                log("P1 a trimis catre P2: " + mesaj);
            }

            // 2) P3 -> P1 (server)
            try (ServerSocket server = new ServerSocket(5001);
                 Socket socketIn = server.accept();
                 BufferedReader in = new BufferedReader(new InputStreamReader(socketIn.getInputStream()))) {
                String primit = in.readLine();
                log("P1 a primit de la P3: " + primit);
            }

        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            if (logger != null) logger.close();
        }
    }
}
