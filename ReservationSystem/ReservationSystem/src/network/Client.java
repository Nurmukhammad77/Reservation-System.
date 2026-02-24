package network;

import java.io.*;
import java.net.Socket;

public class Client {

    public static String pingServer() {
        try (Socket socket = new Socket("localhost", 5000);
             PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
             BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()))) {

            out.println("PING");
            return in.readLine();

        } catch (Exception e) {
            return "Server offline";
        }
    }
}
