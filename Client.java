import java.io.*;
import java.net.*;
import java.util.Scanner;

public class Client {
    public static void main(String[] args) {
        try {
            Scanner sc = new Scanner(System.in);

            System.out.print("Enter Client ID: ");
            String clientId = sc.nextLine();

            System.out.println("\n1. WRITE");
            System.out.println("2. READ ALL");
            System.out.println("3. READ LATEST");
            System.out.println("4. RECOVER NODE");
            System.out.println("5. READ CLIENT");
            System.out.println("6. DELETE");
            System.out.println("7. UPDATE");
            System.out.println("8. STATUS");

            int choice = sc.nextInt();
            sc.nextLine();

            String command = "";

            if (choice == 1) {
                System.out.print("Enter data: ");
                String data = sc.nextLine().trim();
                if (data.isEmpty()) {
                    System.out.println("Invalid data!");
                    return;
                }
                command = "WRITE " + data;
            }
            else if (choice == 2) command = "READ_ALL";
            else if (choice == 3) command = "READ_LATEST";

            else if (choice == 4) {
                System.out.print("Enter node port: ");
                int port = sc.nextInt();
                command = "RECOVER_NODE " + port;
            }

            else if (choice == 5) {
                System.out.print("Enter Client ID: ");
                String target = sc.nextLine();
                command = "READ_CLIENT " + target;
            }

            else if (choice == 6) {
                System.out.print("Enter version: ");
                command = "DELETE " + sc.nextLine();
            }

            else if (choice == 7) {
                System.out.print("Enter version: ");
                String v = sc.nextLine();
                System.out.print("Enter new data: ");
                String d = sc.nextLine();
                command = "UPDATE " + v + " " + d;
            }

            else if (choice == 8) command = "STATUS";

            Socket socket = new Socket("localhost", 5000);

            BufferedReader in = new BufferedReader(
                    new InputStreamReader(socket.getInputStream()));
            PrintWriter out = new PrintWriter(
                    socket.getOutputStream(), true);

            out.println(clientId + "|" + command);

            String response;
            while ((response = in.readLine()) != null) {
                System.out.println(response);
            }

            socket.close();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}