import java.io.*;
import java.net.*;
import java.util.*;
import java.util.concurrent.*;

// Project: Leaderboard. Protocol: NAME <n> | ROLL | RANK | QUIT
public class RankServer {
    static final int PORT = 5011;
    static final Random RND = new Random();

    // HashMap that records each player's number of wins
    static final Map<String, Integer> wins = new ConcurrentHashMap<>();

    public static void main(String[] args) throws IOException {
        try (ServerSocket server = new ServerSocket(PORT)) {
            System.out.println("Rank server listening on port " + PORT);
            while (true) {
                Socket s = server.accept();
                new Thread(new Handler(s)).start();
            }
        }
    }

    // New RANK command: return the top three players
    static String top3() {
        List<Map.Entry<String, Integer>> list = new ArrayList<>(wins.entrySet());
        list.sort((a, b) -> b.getValue() - a.getValue());
        if (list.isEmpty()) return "RANK No games played yet";
        StringBuilder sb = new StringBuilder("RANK ");
        for (int i = 0; i < Math.min(3, list.size()); i++) {
            sb.append(i + 1).append(". ").append(list.get(i).getKey())
              .append(" (").append(list.get(i).getValue()).append(" wins)  ");
        }
        return sb.toString().trim();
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
                wins.putIfAbsent(name, 0);
                out.println("OK Welcome " + name + "! Commands: ROLL, RANK, QUIT");

                String line;
                while ((line = in.readLine()) != null) {
                    line = line.trim();
                    if (line.equals("ROLL")) out.println(roll());
                    else if (line.equals("RANK")) out.println(top3());
                    else if (line.equals("QUIT")) break;
                    else out.println("ERROR Unknown command");
                }
            } catch (IOException e) {
                System.out.println("Connection error: " + e.getMessage());
            } finally {
                try { socket.close(); } catch (IOException ignored) {}
            }
        }

        private String roll() {
            int p1 = RND.nextInt(6) + 1, p2 = RND.nextInt(6) + 1;
            int s1 = RND.nextInt(6) + 1, s2 = RND.nextInt(6) + 1;
            int player = p1 + p2, dealer = s1 + s2;
            String result;
            if (player > dealer) { wins.merge(name, 1, Integer::sum); result = "WIN"; }
            else if (player < dealer) result = "LOSE";
            else result = "DRAW";
            return "RESULT you=" + p1 + "+" + p2 + "=" + player
                 + " server=" + s1 + "+" + s2 + "=" + dealer + " -> " + result;
        }
    }
}