import javax.swing.*;
import java.awt.*;
import java.io.*;
import java.net.*;
public class ChatClientGUI extends JFrame {
    private JTextArea chatArea;
    private JTextField messageField;
    private PrintWriter writer;
    private String name;
    public ChatClientGUI() {
        name = JOptionPane.showInputDialog(this, "Enter your name:");
        setTitle("Chat - " + name);
        setSize(400, 500);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        chatArea = new JTextArea();
        chatArea.setEditable(false);
        chatArea.setFont(new Font("Arial", Font.PLAIN, 14));
        JScrollPane scrollPane = new JScrollPane(chatArea);
        messageField = new JTextField();
        JButton sendButton = new JButton("Send");
        JPanel panel = new JPanel(new BorderLayout());
        panel.add(messageField, BorderLayout.CENTER);
        panel.add(sendButton, BorderLayout.EAST);
        add(scrollPane, BorderLayout.CENTER);
        add(panel, BorderLayout.SOUTH);
        setVisible(true);
        connectToServer();
        sendButton.addActionListener(e -> sendMessage());
        messageField.addActionListener(e -> sendMessage());
    }

    private void connectToServer() {
        try {
            Socket socket = new Socket("localhost", 1234);

            BufferedReader reader = new BufferedReader(
                    new InputStreamReader(socket.getInputStream()));
            writer = new PrintWriter(socket.getOutputStream(), true);

            writer.println(name);

            new Thread(() -> {
                String message;
                try {
                    while ((message = reader.readLine()) != null) {
                        chatArea.append(message + "\n");
                    }
                } catch (IOException e) {
                    chatArea.append("Disconnected from server\n");
                }
            }).start();

        } catch (IOException e) {
            chatArea.append("Unable to connect\n");
        }
    }

    private void sendMessage() {
        String message = messageField.getText();

        if (!message.isEmpty()) {
            writer.println(message);
            messageField.setText("");
        }
    }

    public static void main(String[] args) {
        new ChatClientGUI();
    }
}