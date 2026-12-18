import java.io.*;
import java.net.*;
import java.util.Scanner;

public class RankClient {
    public static void main(String[] args) throws IOException {
        String host = args.length > 0 ? args[0] : "localhost";
        Scanner sc = new Scanner(System.in);
        System.out.print("Enter your name: ");
        String name = sc.nextLine().trim();

        try (Socket socket = new Socket(host, 5011);
             BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
             PrintWriter out = new PrintWriter(socket.getOutputStream(), true)) {

            out.println("NAME " + name);
            System.out.println(in.readLine());
            System.out.println("Type ROLL, RANK, or QUIT");

            while (sc.hasNextLine()) {
                String cmd = sc.nextLine().trim();
                out.println(cmd);
                if (cmd.equals("QUIT")) break;
                System.out.println(in.readLine());   // one reply per command
            }
        }
    }
}