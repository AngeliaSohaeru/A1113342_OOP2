import java.io.*;
import java.net.*;
import java.util.Scanner;

public class ChatClient {
    public static void main(String[] args) throws IOException {
        String host = args.length > 0 ? args[0] : "localhost";
        Scanner sc = new Scanner(System.in);
        System.out.print("Enter your name: ");
        String name = sc.nextLine().trim();

        Socket socket = new Socket(host, 5002);
        BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
        PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
        out.println("NAME " + name);

        // Chat messages can arrive at any time, so a separate thread keeps reading from the server
        Thread reader = new Thread(() -> {
            try {
                String line;
                while ((line = in.readLine()) != null) System.out.println(line);
            } catch (IOException ignored) {}
            System.out.println("Disconnected.");
            System.exit(0);
        });
        reader.setDaemon(true);
        reader.start();

        System.out.println("Type ROLL, SAY <message>, or QUIT");
        while (sc.hasNextLine()) {
            String cmd = sc.nextLine();
            out.println(cmd);
            if (cmd.trim().equals("QUIT")) break;
        }
        socket.close();
    }
}