import java.io.*;
import java.net.*;
import java.util.ArrayList;
import java.util.List;

public class ClientHelper {
    private static final String HOST = "localhost";
    private static final int PORT = 5000;

    public static boolean addItem(LostItem item) {
        try (
            Socket socket = new Socket(HOST, PORT);
            PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
            BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()))
        ) {
            String name = item.getItemName().replace("|", "-");
            String loc = item.getLocation().replace("|", "-");
            String contact = item.getContact().replace("|", "-");
            String status = item.getStatus().replace("|", "-");
            out.println("ADD|" + name + "|" + loc + "|" + contact + "|" + status);
            return "OK".equals(in.readLine());
        } catch (IOException e) {
            return false;
        }
    }

    public static List<LostItem> getAllItems() {
        return fetchList("VIEW");
    }

    public static List<LostItem> searchItems(String keyword) {
        return fetchList("SEARCH|" + keyword.replace("|", ""));
    }

    public static boolean deleteItem(int id) {
        try (
            Socket socket = new Socket(HOST, PORT);
            PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
            BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()))
        ) {
            out.println("DELETE|" + id);
            return "OK".equals(in.readLine());
        } catch (IOException e) {
            return false;
        }
    }

    private static List<LostItem> fetchList(String command) {
        List<LostItem> list = new ArrayList<>();
        try (
            Socket socket = new Socket(HOST, PORT);
            PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
            BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()))
        ) {
            out.println(command);
            String line;
            while ((line = in.readLine()) != null && !"END".equals(line)) {
                String[] p = line.split("\\|", -1);
                if (p.length >= 5) {
                    list.add(new LostItem(Integer.parseInt(p[0]), p[1], p[2], p[3], p[4]));
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return list;
    }
}