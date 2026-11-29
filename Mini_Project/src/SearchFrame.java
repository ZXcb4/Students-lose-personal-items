import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class SearchFrame extends JFrame {
    private JTextField searchField;
    private DefaultTableModel tableModel;

    public SearchFrame() {
        setTitle("Search Lost Items");
        setSize(550, 350);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        JPanel topPanel = new JPanel(new BorderLayout(5, 5));
        topPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 5, 10));

        searchField = new JTextField();
        JButton searchBtn = new JButton("Search");

        topPanel.add(new JLabel("Keyword:"), BorderLayout.WEST);
        topPanel.add(searchField, BorderLayout.CENTER);
        topPanel.add(searchBtn, BorderLayout.EAST);

        add(topPanel, BorderLayout.NORTH);

        tableModel = new DefaultTableModel(new String[]{"ID", "Item Name", "Location", "Contact", "Status"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable table = new JTable(tableModel);
        add(new JScrollPane(table), BorderLayout.CENTER);

        searchBtn.addActionListener(e -> search());
    }

    private void search() {
        String keyword = searchField.getText().trim();
        List<LostItem> results = ClientHelper.searchItems(keyword);
        tableModel.setRowCount(0);
        for (LostItem item : results) {
            tableModel.addRow(new Object[]{
                    item.getId(),
                    item.getItemName(),
                    item.getLocation(),
                    item.getContact(),
                    item.getStatus()
            });
        }
    }
}