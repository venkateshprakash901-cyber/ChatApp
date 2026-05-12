import java.io.*;
import java.net.*;
import java.util.*;
public class ChatServer {
    private static final int PORT = 1234;
    private static Set<ClientHandler> clients = new HashSet<>();
    public static void main(String[] args) {
        System.out.println("Server Started...");
        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            while (true) {
                Socket socket = serverSocket.accept();
                System.out.println("New Client Connected");
                ClientHandler client = new ClientHandler(socket);
                clients.add(client);

                new Thread(client).start();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static void broadcast(String message) {
        for (ClientHandler client : clients) {
            client.sendMessage(message);
        }
    }
    public static void removeClient(ClientHandler client) {
        clients.remove(client);
    }
}
class ClientHandler implements Runnable {
    private Socket socket;
    private BufferedReader reader;
    private PrintWriter writer;
    private String name;
    public ClientHandler(Socket socket) {
        this.socket = socket;
    }
    public void run() {
        try {
            reader = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            writer = new PrintWriter(socket.getOutputStream(), true);
            name = reader.readLine();
            ChatServer.broadcast(name + " joined the chat");
            String message;
            while ((message = reader.readLine()) != null) {
                ChatServer.broadcast(name + ": " + message);
            }
        } catch (IOException e) {
            System.out.println("Client disconnected");
        } finally {
            ChatServer.removeClient(this);
            ChatServer.broadcast(name + " left the chat");
        }
    }
    public void sendMessage(String message) {
        writer.println(message);
    }
}