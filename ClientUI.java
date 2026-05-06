import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.net.*;
import java.util.*;

public class ClientUI {

    static Map<String,String> users = new HashMap<>();
    static String currentUser="";

    static JTextArea output;
    static JTextField input;
    static JLabel versionLabel;

    static JFrame frame;

    public static void main(String[] args){
        loadUsers();
        showLogin();
    }

    // 🎨 BUTTON STYLE
    static JButton btn(String text){
        JButton b = new JButton(text);

        b.setFocusPainted(false);
        b.setFont(new Font("Segoe UI", Font.BOLD, 13));
        b.setBackground(new Color(212,175,55));
        b.setForeground(Color.BLACK);

        b.setCursor(new Cursor(Cursor.HAND_CURSOR));

        b.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(180,150,40),1,true),
            BorderFactory.createEmptyBorder(12,12,12,12)
        ));

        b.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                b.setBackground(new Color(206,137,70));
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                b.setBackground(new Color(212,175,55));
            }
        });

        return b;
    }

    // 🔐 LOGIN UI
    static void showLogin(){

        JFrame f = new JFrame("Login / Signup");
        f.setSize(420,350);
        f.setLayout(new GridBagLayout());
        f.getContentPane().setBackground(new Color(253,251,212));

        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(Color.WHITE);

        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200,200,200),1,true),
            BorderFactory.createEmptyBorder(25,25,25,25)
        ));

        JTextField user = new JTextField();
        JPasswordField pass = new JPasswordField();
        JPasswordField confirm = new JPasswordField();

        JLabel msg = new JLabel(" ", SwingConstants.CENTER);

        user.setMaximumSize(new Dimension(300,35));
        pass.setMaximumSize(new Dimension(300,35));
        confirm.setMaximumSize(new Dimension(300,35));

        user.setBorder(BorderFactory.createTitledBorder("User ID"));
        pass.setBorder(BorderFactory.createTitledBorder("Password"));
        confirm.setBorder(BorderFactory.createTitledBorder("Confirm Password"));

        JButton login = new JButton("Login");
        JButton signup = new JButton("Signup");

        login.setBackground(new Color(212,175,55));
        signup.setBackground(new Color(189,183,107));

        login.setCursor(new Cursor(Cursor.HAND_CURSOR));
        signup.setCursor(new Cursor(Cursor.HAND_CURSOR));

        JPanel btnPanel = new JPanel();
        btnPanel.setBackground(Color.WHITE);
        btnPanel.add(login);
        btnPanel.add(signup);

        card.add(user);
        card.add(Box.createVerticalStrut(10));
        card.add(pass);
        card.add(Box.createVerticalStrut(10));
        card.add(confirm);
        card.add(Box.createVerticalStrut(15));
        card.add(msg);
        card.add(Box.createVerticalStrut(15));
        card.add(btnPanel);

        f.add(card);
        f.setLocationRelativeTo(null);

        login.addActionListener(e -> {
            String u=user.getText();
            String p=new String(pass.getPassword());

            if(users.containsKey(u)&&users.get(u).equals(p)){
                currentUser=u;
                f.dispose();
                buildUI();
            }else msg.setText("Invalid login!");
        });

        signup.addActionListener(e -> {
            String u=user.getText();
            String p=new String(pass.getPassword());
            String cp=new String(confirm.getPassword());

            if(!p.equals(cp)){
                msg.setText("Passwords mismatch!");
                return;
            }

            users.put(u,p);
            saveUsers();
            msg.setText("Signup successful!");

            user.setText("");
            pass.setText("");
            confirm.setText("");
        });

        f.setVisible(true);
    }

    // 🖥️ MAIN UI
    static void buildUI(){

        frame=new JFrame("Distributed Storage System");
        frame.setSize(1100,650);
        frame.setLayout(new BorderLayout());
        frame.getContentPane().setBackground(new Color(253,251,212));

        // HEADER
        JPanel top=new JPanel(new BorderLayout());
        top.setBackground(new Color(212,175,55));

        JLabel title=new JLabel("Distributed Storage Dashboard",SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI",Font.BOLD,22));
        title.setBorder(BorderFactory.createEmptyBorder(10,0,10,0));

        JLabel userLabel = new JLabel("Welcome, " + currentUser);
        userLabel.setBorder(BorderFactory.createEmptyBorder(0,10,0,10));

        versionLabel=new JLabel("Latest Version: -");
        versionLabel.setBorder(BorderFactory.createEmptyBorder(0,0,0,10));

        top.add(userLabel,BorderLayout.WEST);
        top.add(title,BorderLayout.CENTER);
        top.add(versionLabel,BorderLayout.EAST);

        frame.add(top,BorderLayout.NORTH);

        // OUTPUT
        output=new JTextArea();
        output.setBackground(Color.WHITE);
        output.setForeground(Color.BLACK);
        output.setFont(new Font("Consolas",Font.PLAIN,14));

        output.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200,200,200),1),
            BorderFactory.createEmptyBorder(10,10,10,10)
        ));

        frame.add(new JScrollPane(output),BorderLayout.CENTER);

        // INPUT
        input=new JTextField();
        input.setBorder(BorderFactory.createTitledBorder("Enter Data / Version"));
        frame.add(input,BorderLayout.SOUTH);

        // LEFT PANEL
        JPanel left=new JPanel(new GridLayout(6,2,8,8));
        left.setBackground(new Color(253,251,212));
        left.setBorder(BorderFactory.createEmptyBorder(10,10,10,10));

        JButton write=btn("WRITE");
        JButton readAll=btn("READ ALL");
        JButton readLatest=btn("READ LATEST");
        JButton analytics=btn("ANALYTICS");
        JButton update=btn("UPDATE");
        JButton delete=btn("DELETE");
        JButton status=btn("STATUS");
        JButton recover=btn("RECOVER");
        JButton clear=btn("CLEAR");
        JButton logout=btn("LOGOUT");

        left.add(write); left.add(readAll);
        left.add(readLatest); left.add(analytics);
        left.add(update); left.add(delete);
        left.add(status); left.add(recover);
        left.add(clear); left.add(logout);

        frame.add(left,BorderLayout.WEST);

        // STATUS PANEL
        JEditorPane side=new JEditorPane();
        side.setContentType("text/html");
        side.setEditable(false);
        side.setPreferredSize(new Dimension(250,0));

        frame.add(new JScrollPane(side),BorderLayout.EAST);

        // ACTIONS
        ActionListener action=e->{
            try{
                String cmd="";

                if(e.getSource()==write){
                    String d=input.getText().trim();
                    if(d.isEmpty()){
                        output.setText("Enter data!");
                        return;
                    }
                    cmd="WRITE "+d;
                }

                else if(e.getSource()==readAll) cmd="READ_ALL";
                else if(e.getSource()==readLatest) cmd="READ_LATEST";

                else if(e.getSource()==update){
                    String v=JOptionPane.showInputDialog("Version:");
                    String d=JOptionPane.showInputDialog("New Data:");
                    cmd="UPDATE "+v+" "+d;
                }

                else if(e.getSource()==delete){
                    String v=JOptionPane.showInputDialog("Version:");
                    cmd="DELETE "+v;
                }

                else if(e.getSource()==recover){
                    String p=JOptionPane.showInputDialog("Port:");
                    cmd="RECOVER_NODE "+p;
                }

                else if(e.getSource()==analytics){
                    showAnalytics();
                    return;
                }

                else if(e.getSource()==status){
                    showStatus(side);
                    return;
                }

                else if(e.getSource()==clear){
                    output.setText("");
                    return;
                }

                else if(e.getSource()==logout){
                    frame.dispose();
                    showLogin();
                    return;
                }

                Socket s=new Socket("localhost",5000);
                PrintWriter out=new PrintWriter(s.getOutputStream(),true);
                BufferedReader in=new BufferedReader(new InputStreamReader(s.getInputStream()));

                out.println(currentUser+"|"+cmd);

                output.setText("");

                String line;
                int max=0;

                while((line=in.readLine())!=null){
                    output.append(line+"\n");
                    try{
                        int v=Integer.parseInt(line.split(":")[0].substring(1));
                        if(v>max) max=v;
                    }catch(Exception ex){}
                }

                versionLabel.setText("Latest Version: v"+max);

                s.close();

                JOptionPane.showMessageDialog(frame,"Operation Successful!");

            }catch(Exception ex){
                output.setText("Error: "+ex.getMessage());
            }
        };

        write.addActionListener(action);
        readAll.addActionListener(action);
        readLatest.addActionListener(action);
        update.addActionListener(action);
        delete.addActionListener(action);
        recover.addActionListener(action);
        analytics.addActionListener(action);
        status.addActionListener(action);
        clear.addActionListener(action);
        logout.addActionListener(action);

        frame.setVisible(true);
    }

    static void showAnalytics(){
        try{
            Socket s=new Socket("localhost",5000);
            PrintWriter out=new PrintWriter(s.getOutputStream(),true);
            BufferedReader in=new BufferedReader(new InputStreamReader(s.getInputStream()));

            out.println(currentUser+"|READ_ALL");

            Map<String,Integer> map=new HashMap<>();

            String line;
            while((line=in.readLine())!=null){
                String[] p=line.split(":");
                if(p.length>=2){
                    map.put(p[1],map.getOrDefault(p[1],0)+1);
                }
            }

            StringBuilder sb=new StringBuilder("Client Activity:\n");
            for(String k:map.keySet()){
                sb.append(k+" → "+map.get(k)+"\n");
            }

            JOptionPane.showMessageDialog(frame,sb.toString());

        }catch(Exception e){}
    }

    static void showStatus(JEditorPane panel){
        try{
            Socket s=new Socket("localhost",5000);
            PrintWriter out=new PrintWriter(s.getOutputStream(),true);
            BufferedReader in=new BufferedReader(new InputStreamReader(s.getInputStream()));

            out.println(currentUser+"|STATUS");

            StringBuilder html=new StringBuilder("<html><body><h2 style='color:#CE8946;'>Node Status</h2>");

            String line;
            while((line=in.readLine())!=null){
                if(line.contains("ACTIVE"))
                    html.append("<p style='color:green;'>● ").append(line).append("</p>");
                else
                    html.append("<p style='color:red;'>● ").append(line).append("</p>");
            }

            html.append("</body></html>");
            panel.setText(html.toString());

        }catch(Exception e){}
    }

    static void loadUsers(){
        try{
            File f=new File("users.txt");
            if(!f.exists()) return;

            BufferedReader br=new BufferedReader(new FileReader(f));
            String line;
            while((line=br.readLine())!=null){
                String[] p=line.split(",");
                users.put(p[0],p[1]);
            }
        }catch(Exception e){}
    }

    static void saveUsers(){
        try{
            BufferedWriter bw=new BufferedWriter(new FileWriter("users.txt"));
            for(String u:users.keySet()){
                bw.write(u+","+users.get(u)+"\n");
            }
            bw.close();
        }catch(Exception e){}
    }
}