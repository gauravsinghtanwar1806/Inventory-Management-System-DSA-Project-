import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class InventoryGUI extends JFrame {
    private InventoryManager manager;
    private JTable table;
    private DefaultTableModel model;
    private JTextField searchField;
    private JLabel statusLabel;

    // Highlighting support
    private Set<Integer> highlightRows = new HashSet<>();
    private Color highlightColor = null;

    public InventoryGUI() {
        manager = new InventoryManager();
        setTitle("Inventory Management System");
        setSize(1000, 600);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // Top Panel (Responsive Search + Buttons)
        JPanel topPanel = new JPanel(new BorderLayout());
        JPanel buttonPanel = new JPanel(new GridLayout(1, 7, 10, 5)); // 1 row, 7 columns

        searchField = new JTextField();
        searchField.setToolTipText("Search Product");
        searchField.setPreferredSize(new Dimension(120, 25));
        searchField.putClientProperty("JTextField.placeholderText", "Search Product");

        JButton addBtn = new JButton("Add");
        JButton deleteBtn = new JButton("Delete");
        JButton updateBtn = new JButton("Update");
        JButton sortBtn = new JButton("Sort ▼");
        JButton undoBtn = new JButton("Undo");
        JButton lowStockBtn = new JButton("Low Stock");

        buttonPanel.add(searchField);
        buttonPanel.add(addBtn);
        buttonPanel.add(deleteBtn);
        buttonPanel.add(updateBtn);
        buttonPanel.add(sortBtn);
        buttonPanel.add(undoBtn);
        buttonPanel.add(lowStockBtn);

        topPanel.setBorder(new EmptyBorder(10, 10, 10, 10)); // padding around
        topPanel.add(buttonPanel, BorderLayout.CENTER);

        // Table setup
        String[] columnNames = {"ID", "Name", "Category", "Price", "Quantity"};
        model = new DefaultTableModel(columnNames, 0);
        table = new JTable(model);
        table.setFillsViewportHeight(true);

        // Grid like Excel
        table.setShowGrid(true);
        table.setGridColor(Color.GRAY);
        table.setIntercellSpacing(new Dimension(1, 1));
        table.setOpaque(true);
        table.setBackground(Color.WHITE);

        table.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                clearHighlights();
            }
        });

        // Custom renderer for row highlights
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                                                           boolean isSelected, boolean hasFocus,
                                                           int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                if (highlightRows.contains(row) && highlightColor != null) {
                    c.setBackground(highlightColor);
                } else {
                    c.setBackground(Color.WHITE);
                }
                return c;
            }
        });

        // Header styling
        JTableHeader header = table.getTableHeader();
        header.setBackground(new Color(255, 251, 0));
        header.setForeground(Color.BLACK);
        header.setFont(new Font("SansSerif", Font.BOLD, 13));

        JScrollPane scrollPane = new JScrollPane(table);

        // Status bar
        JPanel statusPanel = new JPanel();
        statusLabel = new JLabel("Ready");
        statusLabel.setHorizontalAlignment(SwingConstants.CENTER);
        statusPanel.setBorder(new EmptyBorder(5, 5, 5, 5));
        statusPanel.setLayout(new BorderLayout());
        statusPanel.add(statusLabel, BorderLayout.CENTER);

        // Add components
        add(topPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(statusPanel, BorderLayout.SOUTH);

        updateTable(manager.getProductList());

        // Button Actions
        addBtn.addActionListener(e -> {
            clearHighlights();
            showAddDialog();
        });

        deleteBtn.addActionListener(e -> {
            clearHighlights();
            showDeleteDialog();
        });

        updateBtn.addActionListener(e -> {
            clearHighlights();
            showUpdateDialog();
        });

        sortBtn.addActionListener(e -> {
            clearHighlights();
            showSortMenu(sortBtn);
        });

        undoBtn.addActionListener(e -> {
            clearHighlights();
            performUndo();
        });

        lowStockBtn.addActionListener(e -> highlightLowStock());
        searchField.addActionListener(e -> searchProduct());
    }

    private void showAddDialog() {
        JTextField name = new JTextField();
        JTextField category = new JTextField();
        JTextField price = new JTextField();
        JTextField quantity = new JTextField();
        Object[] fields = {
                "Name:", name,
                "Category:", category,
                "Price:", price,
                "Quantity:", quantity
        };
        ImageIcon addIcon = new ImageIcon(getClass().getResource("/assets/add.png"));
        int opt = JOptionPane.showConfirmDialog(this, fields, "Add Product", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE, addIcon);
        if (opt == JOptionPane.OK_OPTION) {
            try {
                manager.addProduct(name.getText(), category.getText(),
                        Double.parseDouble(price.getText()),
                        Integer.parseInt(quantity.getText()));
                updateTable(manager.getProductList());
                showMessage("Product added successfully.");
            } catch (Exception e) {
                showError("Invalid input.");
            }
        }
    }

    private void showDeleteDialog() {
        ImageIcon deleteIcon = new ImageIcon(getClass().getResource("/assets/delete.png"));
        String idStr = (String) JOptionPane.showInputDialog(this, "Enter Product ID to delete:", "Delete Product",
                JOptionPane.PLAIN_MESSAGE, deleteIcon, null, "");
        try {
            int id = Integer.parseInt(idStr);
            manager.deleteByProductID(id);
            updateTable(manager.getProductList());
            showMessage("Product deleted.");
        } catch (Exception e) {
            showError("Invalid ID.");
        }
    }

    private void showUpdateDialog() {
        JTextField idField = new JTextField();
        JTextField name = new JTextField();
        JTextField category = new JTextField();
        JTextField price = new JTextField();
        JTextField quantity = new JTextField();
        Object[] fields = {
                "Product ID:", idField,
                "New Name:", name,
                "New Category:", category,
                "New Price:", price,
                "New Quantity:", quantity
        };
        ImageIcon updateIcon = new ImageIcon(getClass().getResource("/assets/update.png"));
        int opt = JOptionPane.showConfirmDialog(this, fields, "Update Product", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE, updateIcon);
        if (opt == JOptionPane.OK_OPTION) {
            try {
                manager.updateProduct(
                        idField.getText(),
                        name.getText(), category.getText(),
                        Double.parseDouble(price.getText()),
                        Integer.parseInt(quantity.getText()));
                updateTable(manager.getProductList());
                showMessage("Product updated.");
            } catch (Exception e) {
                showError("Invalid input.");
            }
        }
    }

    private void showSortMenu(Component btn) {
        JPopupMenu menu = new JPopupMenu();
        ButtonGroup group = new ButtonGroup();
        JRadioButtonMenuItem nameSort = new JRadioButtonMenuItem("Sort by Name");
        JRadioButtonMenuItem priceSort = new JRadioButtonMenuItem("Sort by Price");
        JButton reset = new JButton("Reset");

        group.add(nameSort);
        group.add(priceSort);

        nameSort.addActionListener(e -> {
            manager.sortByName();
            updateTable(manager.getProductList());
            showMessage("Sorted by name.");
        });
        priceSort.addActionListener(e -> {
            manager.sortByPrice();
            updateTable(manager.getProductList());
            showMessage("Sorted by price.");
        });
        reset.addActionListener(e -> {
            manager.resetSortByID();
            updateTable(manager.getProductList());
            showMessage("Reset to ID order.");
        });

        menu.add(nameSort);
        menu.add(priceSort);
        menu.addSeparator();
        JPanel resetPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        resetPanel.add(reset);
        resetPanel.setOpaque(false);
        menu.add(resetPanel);

        menu.show(btn, 0, btn.getHeight());
    }

    private void performUndo() {
        boolean success = manager.undo();
        if (success) {
            updateTable(manager.getProductList());
            showMessage("Undo successful.");
        } else showError("Nothing to undo.");
    }

    private void highlightLowStock() {
        List<Product> products = manager.getProductList();
        updateTable(products);

        highlightRows.clear();
        highlightColor = new Color(253, 86, 86);

        for (int i = 0; i < products.size(); i++) {
            if (products.get(i).quantity < 20) {
                highlightRows.add(i);
            }
        }

        if (!highlightRows.isEmpty()) {
            table.repaint();
            showMessage("Highlighted low stock items.");
        } else {
            showError("No low stock items.");
        }
    }

    private void searchProduct() {
        String keyword = searchField.getText().trim().toLowerCase();
        highlightRows.clear();
        highlightColor = Color.GREEN;

        for (int i = 0; i < model.getRowCount(); i++) {
            if (model.getValueAt(i, 1).toString().toLowerCase().contains(keyword)) {
                highlightRows.add(i);
            }
        }

        if (!highlightRows.isEmpty()) {
            table.repaint();
            showMessage("Product(s) found.");
        } else {
            highlightColor = null;
            showError("Product not found.");
        }
    }

    private void updateTable(List<Product> products) {
        // Clear highlights on every update (except in search/low stock)
        highlightRows.clear();
        highlightColor = null;

        model.setRowCount(0);
        for (Product p : products) {
            model.addRow(new Object[]{p.id, p.name, p.category, p.price, p.quantity});
        }
        table.repaint();
    }

    private void clearHighlights() {
        highlightRows.clear();
        highlightColor = null;
        table.repaint();
    }

    private void showMessage(String msg) {
        JOptionPane.showMessageDialog(this, msg);
        statusLabel.setText(msg);
    }

    private void showError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE);
        statusLabel.setText(msg);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new InventoryGUI().setVisible(true));
    }
}
