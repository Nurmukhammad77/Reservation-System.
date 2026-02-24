package network;

import java.io.*;
import java.net.*;

public class Server {
    public static void main(String[] args) {
        try (ServerSocket server = new ServerSocket(5000)) { // порт 5000
            System.out.println("Server running...");
            while (true) {
                Socket client = server.accept(); // ждём клиента
                BufferedReader in = new BufferedReader(new InputStreamReader(client.getInputStream()));
                PrintWriter out = new PrintWriter(client.getOutputStream(), true);

                String msg = in.readLine(); // читаем сообщение от клиента
                if ("PING".equals(msg)) out.println("PONG"); // отвечаем
                else out.println("UNKNOWN");

                client.close(); // закрываем соединение
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
