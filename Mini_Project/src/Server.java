import java.io.*;
import java.net.*;
import java.util.List;

public class Server {
    private static final int PORT = 5000;
    private static DatabaseHelper db = new DatabaseHelper();

    public static void main(String[] args) {
        System.out.println("Server started on port " + PORT);
        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            while (true) {
                Socket clientSocket = serverSocket.accept();
                new Thread(new ClientHandler(clientSocket)).start();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private static class ClientHandler implements Runnable {
        private Socket socket;

        public ClientHandler(Socket socket) {
            this.socket = socket;
        }

        @Override
        public void run() {
            try (
                BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                PrintWriter out = new PrintWriter(socket.getOutputStream(), true)
            ) {
                String request = in.readLine();
                if (request == null) {
                    return;
                }
                String[] parts = request.split("\\|", -1);
                String command = parts[0];

                if ("ADD".equals(command) && parts.length >= 5) {
                    db.addItem(new LostItem(parts[1], parts[2], parts[3], parts[4]));
                    out.println("OK");
                } else if ("VIEW".equals(command)) {
                    List<LostItem> items = db.getAllItems();
                    for (LostItem item : items) {
                        out.println(item.getId() + "|" + item.getItemName() + "|"
                                + item.getLocation() + "|" + item.getContact() + "|" + item.getStatus());
                    }
                    out.println("END");
                } else if ("SEARCH".equals(command) && parts.length >= 2) {
                    List<LostItem> items = db.searchItems(parts[1]);
                    for (LostItem item : items) {
                        out.println(item.getId() + "|" + item.getItemName() + "|"
                                + item.getLocation() + "|" + item.getContact() + "|" + item.getStatus());
                    }
                    out.println("END");
                } else if ("DELETE".equals(command) && parts.length >= 2) {
                    db.deleteItem(Integer.parseInt(parts[1]));
                    out.println("OK");
                }
            } catch (Exception e) {
                e.printStackTrace();
            } finally {
                try {
                    socket.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
    }
}