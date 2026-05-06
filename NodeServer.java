import java.io.*;
import java.net.*;

public class NodeServer {

    static int port;

    public static void main(String[] args) {
        port = Integer.parseInt(args[0]);

        try {
            ServerSocket serverSocket = new ServerSocket(port);
            System.out.println("Node running on port " + port);

            while (true) {
                Socket socket = serverSocket.accept();

                BufferedReader in = new BufferedReader(
                        new InputStreamReader(socket.getInputStream()));
                PrintWriter out = new PrintWriter(
                        socket.getOutputStream(), true);

                String request = in.readLine();

                if (request == null) {
                    socket.close();
                    continue;
                }

                if (request.startsWith("WRITE")) {
                    FileWriter fw = new FileWriter("data_" + port + ".txt", true);
                    fw.write(request.substring(6) + "\n");
                    fw.close();
                }

                else if (request.equals("READ")) {
                    File file = new File("data_" + port + ".txt");

                    if (!file.exists()) out.println("EMPTY");
                    else {
                        BufferedReader br = new BufferedReader(new FileReader(file));
                        String line;
                        while ((line = br.readLine()) != null)
                            out.println(line);
                        br.close();
                    }
                }

                else if (request.startsWith("DELETE")) {
                    String v = request.split(" ")[1];

                    File f = new File("data_" + port + ".txt");
                    File t = new File("temp_" + port + ".txt");

                    BufferedReader br = new BufferedReader(new FileReader(f));
                    BufferedWriter bw = new BufferedWriter(new FileWriter(t));

                    String line;
                    while ((line = br.readLine()) != null) {
                        if (!line.startsWith(v + ":"))
                            bw.write(line + "\n");
                    }

                    br.close();
                    bw.close();
                    f.delete();
                    t.renameTo(f);
                }

                else if (request.startsWith("UPDATE")) {
                    String[] p = request.split(" ", 3);

                    File f = new File("data_" + port + ".txt");
                    File t = new File("temp_" + port + ".txt");

                    BufferedReader br = new BufferedReader(new FileReader(f));
                    BufferedWriter bw = new BufferedWriter(new FileWriter(t));

                    String line;
                    while ((line = br.readLine()) != null) {
                        if (line.startsWith(p[1] + ":")) {
                            String[] fields = line.split(":");
                            String time = new java.text.SimpleDateFormat("HH:mm:ss")
                                    .format(new java.util.Date());

                            bw.write(p[1] + ":" + fields[1] +
                                    ":UPDATED-" + p[2] + ":" + time + "\n");
                        } else {
                            bw.write(line + "\n");
                        }
                    }

                    br.close();
                    bw.close();
                    f.delete();
                    t.renameTo(f);
                }

                else if (request.startsWith("RECOVER_DATA")) {
                    FileWriter fw = new FileWriter("data_" + port + ".txt");

                    String[] lines = request.substring(13).split("#");

                    for (String l : lines)
                        if (!l.trim().isEmpty())
                            fw.write(l + "\n");

                    fw.close();
                }

                socket.close();
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}