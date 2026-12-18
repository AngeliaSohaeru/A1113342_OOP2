import java.io.*;
import java.net.*;
import java.util.*;
import java.util.concurrent.*;

// Project: Chat room. Protocol: NAME <n> | ROLL | SAY <msg> | QUIT
public class ChatServer {
    static final int PORT = 5002;
    static final Random RND = new Random();

    // Save every connected player's PrintWriter
    static final Map<String, PrintWriter> clients = new ConcurrentHashMap<>();

    public static void main(String[] args) throws IOException {
        try (ServerSocket server = new ServerSocket(PORT)) {
            System.out.println("Chat server listening on port " + PORT);
            while (true) {
                Socket s = server.accept();
                new Thread(new Handler(s)).start();
            }
        }
    }

    // Send a message to every connected player
    static void broadcast(String msg) {
        for (PrintWriter out : clients.values()) out.println(msg);
    }

    static class Handler implements Runnable {
        private final Socket socket;
        private String name;

        Handler(Socket socket) { this.socket = socket; }

        public void run() {
            try (BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                 PrintWriter out = new PrintWriter(socket.getOutputStream(), true)) {

                String first = in.readLine();
                if (first == null || !first.startsWith("NAME ")) {
                    out.println("ERROR First command must be: NAME <yourName>");
                    return;
                }
                name = first.substring(5).trim();
                if (name.isEmpty() || clients.containsKey(name)) {
                    out.println("ERROR Name empty or already taken");
                    return;
                }
                clients.put(name, out);
                out.println("OK Welcome " + name + "! Commands: ROLL, SAY <msg>, QUIT");
                broadcast("CHAT [system] " + name + " joined");

                String line;
                while ((line = in.readLine()) != null) {
                    line = line.trim();
                    if (line.equals("ROLL")) out.println(roll());
                    else if (line.startsWith("SAY ")) broadcast("CHAT [" + name + "] " + line.substring(4));
                    else if (line.equals("QUIT")) break;
                    else out.println("ERROR Unknown command");
                }
            } catch (IOException e) {
                System.out.println("Connection error: " + e.getMessage());
            } finally {
                if (name != null && clients.remove(name) != null) broadcast("CHAT [system] " + name + " left");
                try { socket.close(); } catch (IOException ignored) {}
            }
        }

        private String roll() {
            int p1 = RND.nextInt(6) + 1, p2 = RND.nextInt(6) + 1;
            int s1 = RND.nextInt(6) + 1, s2 = RND.nextInt(6) + 1;
            int player = p1 + p2, dealer = s1 + s2;
            String result = player > dealer ? "WIN" : player < dealer ? "LOSE" : "DRAW";
            return "RESULT you=" + p1 + "+" + p2 + "=" + player
                 + " server=" + s1 + "+" + s2 + "=" + dealer + " -> " + result;
        }
    }
}