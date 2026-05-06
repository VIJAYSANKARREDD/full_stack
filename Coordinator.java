import java.io.*;
import java.net.*;
import java.util.*;

public class Coordinator {

    static int[] ports = {5001, 5002, 5003};
    static int QUORUM = 2;

    public static void main(String[] args) {
        try {
            ServerSocket serverSocket = new ServerSocket(5000);
            System.out.println("Coordinator running...");

            while (true) {
                Socket clientSocket = serverSocket.accept();

                BufferedReader in = new BufferedReader(
                        new InputStreamReader(clientSocket.getInputStream()));
                PrintWriter out = new PrintWriter(
                        clientSocket.getOutputStream(), true);

                String input = in.readLine();

                if (input == null || !input.contains("|")) {
                    clientSocket.close();
                    continue;
                }

                String[] parts = input.split("\\|");
                String clientId = parts[0];
                String command = parts[1];

                if (command.startsWith("WRITE")) {

                    String data = command.substring(6).trim();
                    if (data.isEmpty()) {
                        out.println("Invalid data!");
                        continue;
                    }

                    int version = getMaxVersion() + 1;

                    String time = new java.text.SimpleDateFormat("HH:mm:ss")
                            .format(new java.util.Date());

                    String record = "v" + version + ":" + clientId + ":" + data + ":" + time;

                    int success = 0;
                    for (int p : ports)
                        if (sendToNode("WRITE " + record, p)) success++;

                    if (success >= QUORUM)
                        out.println("Write successful (" + record + ")");
                    else
                        out.println("Write failed");
                }

                else if (command.equals("READ_ALL")) {
                    for (String s : quorumRead())
                        out.println(s);
                }

                else if (command.equals("READ_LATEST")) {
                    List<String> list = quorumRead();
                    String latest = "";
                    int max = -1;

                    for (String s : list) {
                        try {
                            int v = Integer.parseInt(s.split(":")[0].substring(1));
                            if (v > max) {
                                max = v;
                                latest = s;
                            }
                        } catch (Exception ignored) {}
                    }
                    out.println(latest);
                }

                else if (command.startsWith("DELETE")) {
                    String v = command.split(" ")[1];
                    for (int p : ports) sendToNode("DELETE " + v, p);
                    out.println("Deleted " + v);
                }

                else if (command.startsWith("UPDATE")) {
                    String[] p = command.split(" ", 3);
                    for (int port : ports)
                        sendToNode("UPDATE " + p[1] + " " + p[2], port);
                    out.println("Updated " + p[1]);
                }

                else if (command.equals("STATUS")) {
                    for (int p : ports) {
                        try {
                            Socket s = new Socket("localhost", p);
                            out.println("Node " + p + ": ACTIVE");
                            s.close();
                        } catch (Exception e) {
                            out.println("Node " + p + ": DOWN");
                        }
                    }
                }

                else if (command.startsWith("RECOVER_NODE")) {
                    int port = Integer.parseInt(command.split(" ")[1]);

                    StringBuilder sb = new StringBuilder();
                    for (String s : quorumRead())
                        sb.append(s).append("#");

                    try {
                        Socket s = new Socket("localhost", port);
                        PrintWriter o = new PrintWriter(s.getOutputStream(), true);
                        o.println("RECOVER_DATA " + sb);
                        s.close();

                        out.println("Recovered node " + port);
                    } catch (Exception e) {
                        out.println("Recovery failed");
                    }
                }

                clientSocket.close();
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    static int getMaxVersion() {
        int max = 0;

        for (String s : quorumRead()) {
            try {
                if (s == null || !s.startsWith("v")) continue;
                int v = Integer.parseInt(s.split(":")[0].substring(1));
                if (v > max) max = v;
            } catch (Exception ignored) {}
        }

        return max;
    }

    static List<String> quorumRead() {
        Set<String> set = new HashSet<>();

        for (int p : ports) {
            try {
                Socket s = new Socket("localhost", p);

                BufferedReader in = new BufferedReader(
                        new InputStreamReader(s.getInputStream()));
                PrintWriter out = new PrintWriter(s.getOutputStream(), true);

                out.println("READ");

                String line;
                while ((line = in.readLine()) != null) {
                    if (!line.equals("EMPTY")) set.add(line);
                }

                s.close();
            } catch (Exception ignored) {}
        }

        List<String> list = new ArrayList<>(set);

        list.sort((a, b) -> {
            try {
                int va = Integer.parseInt(a.split(":")[0].substring(1));
                int vb = Integer.parseInt(b.split(":")[0].substring(1));
                return Integer.compare(va, vb);
            } catch (Exception e) {
                return 0;
            }
        });

        return list;
    }

    static boolean sendToNode(String data, int port) {
        try {
            Socket s = new Socket("localhost", port);
            PrintWriter out = new PrintWriter(s.getOutputStream(), true);
            out.println(data);
            s.close();
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}