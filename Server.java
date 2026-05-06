import java.io.*;
import java.net.*;

public class Server {
    public static void main(String[] args) {
        try {
            ServerSocket serverSocket = new ServerSocket(5000);
            System.out.println("Server started...");

            while (true) {
                Socket socket = serverSocket.accept();

                BufferedReader in = new BufferedReader(
                        new InputStreamReader(socket.getInputStream()));
                PrintWriter out = new PrintWriter(
                        socket.getOutputStream(), true);

                String request = in.readLine();

                if (request.startsWith("WRITE")) {
                    String data = request.substring(6);

                    FileWriter fw = new FileWriter("data.txt", true);
                    fw.write(data + "\n");
                    fw.close();

                    out.println("Data written successfully");
                } else if (request.equals("READ")) {
                    BufferedReader fileReader = new BufferedReader(
                            new FileReader("data.txt"));

                    String line;
                    while ((line = fileReader.readLine()) != null) {
                        out.println(line);
                    }
                    fileReader.close();
                }

                socket.close();
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}