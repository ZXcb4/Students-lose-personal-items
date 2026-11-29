import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

public class MainFrame extends JFrame {
    private JTextField nameField;
    private JTextField locationField;
    private JTextField contactField;
    private JComboBox<String> statusBox;
    private DefaultTableModel tableModel;
    private JTable table;
    private JLabel statusLabel;

    public MainFrame() {
        setTitle("Smart Campus - Lost & Found System");
        setSize(700, 450);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        JPanel formPanel = new JPanel(new GridLayout(5, 2, 5, 5));
        formPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 5, 10));

        formPanel.add(new JLabel("Item Name:"));
        nameField = new JTextField();
        formPanel.add(nameField);

        formPanel.add(new JLabel("Location:"));
        locationField = new JTextField();
        formPanel.add(locationField);

        formPanel.add(new JLabel("Contact:"));
        contactField = new JTextField();
        formPanel.add(contactField);

        formPanel.add(new JLabel("Status:"));
        statusBox = new JComboBox<>(new String[]{"Lost", "Found"});
        formPanel.add(statusBox);

        JButton addBtn = new JButton("Add Item");
        formPanel.add(new JLabel());
        formPanel.add(addBtn);

        add(formPanel, BorderLayout.NORTH);

        tableModel = new DefaultTableModel(new String[]{"ID", "Item Name", "Location", "Contact", "Status"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(tableModel);
        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel(new BorderLayout());
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));

        JButton refreshBtn = new JButton("Refresh");
        JButton deleteBtn = new JButton("Delete Selected");
        JButton searchBtn = new JButton("Search Window");

        btnPanel.add(refreshBtn);
        btnPanel.add(deleteBtn);
        btnPanel.add(searchBtn);

        statusLabel = new JLabel("Ready ");
        bottomPanel.add(btnPanel, BorderLayout.WEST);
        bottomPanel.add(statusLabel, BorderLayout.EAST);

        add(bottomPanel, BorderLayout.SOUTH);

        addBtn.addActionListener(e -> addItem());
        refreshBtn.addActionListener(e -> loadItems());
        deleteBtn.addActionListener(e -> deleteSelectedItem());
        searchBtn.addActionListener(e -> new SearchFrame().setVisible(true));

        loadItems();
        startAutoRefreshThread();
    }

    private void addItem() {
        String name = nameField.getText().trim();
        String loc = locationField.getText().trim();
        String contact = contactField.getText().trim();
        String status = (String) statusBox.getSelectedItem();

        if (name.isEmpty() || loc.isEmpty() || contact.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill all fields");
            return;
        }

        boolean ok = ClientHelper.addItem(new LostItem(name, loc, contact, status));
        if (ok) {
            nameField.setText("");
            locationField.setText("");
            contactField.setText("");
            loadItems();
        } else {
            JOptionPane.showMessageDialog(this, "Cannot connect to server");
        }
    }

    private void deleteSelectedItem() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select an item to delete");
            return;
        }
        int id = (int) tableModel.getValueAt(row, 0);
        if (ClientHelper.deleteItem(id)) {
            loadItems();
        } else {
            JOptionPane.showMessageDialog(this, "Delete failed");
        }
    }

    private void loadItems() {
        List<LostItem> items = ClientHelper.getAllItems();
        SwingUtilities.invokeLater(() -> {
            tableModel.setRowCount(0);
            for (LostItem item : items) {
                tableModel.addRow(new Object[]{
                        item.getId(),
                        item.getItemName(),
                        item.getLocation(),
                        item.getContact(),
                        item.getStatus()
                });
            }
            String time = new SimpleDateFormat("HH:mm:ss").format(new Date());
            statusLabel.setText("Last Updated: " + time + " ");
        });
    }

    private void startAutoRefreshThread() {
        Thread thread = new Thread(() -> {
            while (true) {
                try {
                    Thread.sleep(10000);
                    loadItems();
                } catch (InterruptedException e) {
                    break;
                }
            }
        });
        thread.setDaemon(true);
        thread.start();
    }
}