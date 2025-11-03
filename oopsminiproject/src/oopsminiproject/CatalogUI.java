package oopsminiproject;


import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class CatalogUI extends JFrame {

    // Database connection
    private Connection conn;
    private JTable productTable;
    private DefaultTableModel model;
    private JTextField nameField, categoryField, priceField, imagePathField;
    private JTextArea descriptionField;

    // ---- MAIN METHOD ----
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new CatalogUI().setVisible(true));
    }

    // ---- CONSTRUCTOR ----
    public CatalogUI() {
        setTitle("🛍️ E-Commerce Product Catalog");
        setSize(1000, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(15, 15));
        getContentPane().setBackground(new Color(245, 245, 255));

        connectToDB();

        // Header
        JLabel titleLabel = new JLabel("E-Commerce Product Catalog", JLabel.CENTER);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 30));
        titleLabel.setForeground(new Color(60, 90, 180));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));
        add(titleLabel, BorderLayout.NORTH);

        // Table
        model = new DefaultTableModel(new String[]{"ID", "Name", "Category", "Price", "Description", "Image Path"}, 0);
        productTable = new JTable(model);
        productTable.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        productTable.setRowHeight(28);
        productTable.setGridColor(new Color(220, 220, 255));
        productTable.setSelectionBackground(new Color(230, 240, 255));
        JScrollPane tableScroll = new JScrollPane(productTable);
        add(tableScroll, BorderLayout.CENTER);

        // Form Panel (Add Product)
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(new Color(240, 240, 255));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.anchor = GridBagConstraints.WEST;

        Font inputFont = new Font("Segoe UI", Font.PLAIN, 15);

        gbc.gridx = 0; gbc.gridy = 0; formPanel.add(new JLabel("Name:"), gbc);
        gbc.gridx = 1; nameField = new JTextField(15); nameField.setFont(inputFont); formPanel.add(nameField, gbc);

        gbc.gridx = 0; gbc.gridy = 1; formPanel.add(new JLabel("Category:"), gbc);
        gbc.gridx = 1; categoryField = new JTextField(15); categoryField.setFont(inputFont); formPanel.add(categoryField, gbc);

        gbc.gridx = 0; gbc.gridy = 2; formPanel.add(new JLabel("Price:"), gbc);
        gbc.gridx = 1; priceField = new JTextField(15); priceField.setFont(inputFont); formPanel.add(priceField, gbc);

        gbc.gridx = 0; gbc.gridy = 3; formPanel.add(new JLabel("Description:"), gbc);
        gbc.gridx = 1; descriptionField = new JTextArea(3, 15);
        descriptionField.setLineWrap(true);
        descriptionField.setWrapStyleWord(true);
        descriptionField.setFont(inputFont);
        formPanel.add(new JScrollPane(descriptionField), gbc);

        gbc.gridx = 0; gbc.gridy = 4; formPanel.add(new JLabel("Image Path:"), gbc);
        gbc.gridx = 1; imagePathField = new JTextField(15); imagePathField.setFont(inputFont); formPanel.add(imagePathField, gbc);

        // Buttons
        JPanel buttonPanel = new JPanel();
        buttonPanel.setBackground(new Color(230, 230, 250));

        JButton addButton = new JButton("➕ Add Product");
        addButton.setBackground(new Color(85, 170, 85));
        addButton.setForeground(Color.WHITE);
        addButton.setFont(new Font("Segoe UI", Font.BOLD, 14));

        JButton removeButton = new JButton("🗑️ Remove Selected");
        removeButton.setBackground(new Color(200, 60, 60));
        removeButton.setForeground(Color.WHITE);
        removeButton.setFont(new Font("Segoe UI", Font.BOLD, 14));

        JButton refreshButton = new JButton("🔄 Refresh");
        refreshButton.setBackground(new Color(70, 130, 180));
        refreshButton.setForeground(Color.WHITE);
        refreshButton.setFont(new Font("Segoe UI", Font.BOLD, 14));

        buttonPanel.add(addButton);
        buttonPanel.add(removeButton);
        buttonPanel.add(refreshButton);

        gbc.gridx = 0; gbc.gridy = 5; gbc.gridwidth = 2;
        formPanel.add(buttonPanel, gbc);

        add(formPanel, BorderLayout.EAST);

        loadProducts();

        // Button actions
        addButton.addActionListener(e -> addProduct());
        removeButton.addActionListener(e -> removeProduct());
        refreshButton.addActionListener(e -> loadProducts());
    }

    // ---- CONNECT TO MYSQL ----
    private void connectToDB() {
        try {
            conn = DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/ecommerce_catalog",
                "root",
                "Hema@2007"  // <-- change this to your MySQL password
            );
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "❌ Database connection failed: " + e.getMessage());
        }
    }

    // ---- LOAD PRODUCTS ----
    private void loadProducts() {
        model.setRowCount(0);
        try {
            Statement st = conn.createStatement();
            ResultSet rs = st.executeQuery("SELECT * FROM products");
            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getInt("id"),
                    rs.getString("name"),
                    rs.getString("category"),
                    rs.getDouble("price"),
                    rs.getString("description"),
                    rs.getString("image_path")
                });
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "⚠️ Error loading products: " + e.getMessage());
        }
    }

    // ---- ADD PRODUCT ----
    private void addProduct() {
        String name = nameField.getText().trim();
        String category = categoryField.getText().trim();
        String priceText = priceField.getText().trim();
        String description = descriptionField.getText().trim();
        String imagePath = imagePathField.getText().trim();

        if (name.isEmpty() || category.isEmpty() || priceText.isEmpty() || description.isEmpty()) {
            JOptionPane.showMessageDialog(this, "⚠️ Please fill all fields!");
            return;
        }

        try {
            double price = Double.parseDouble(priceText);
            PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO products (name, category, price, description, image_path) VALUES (?, ?, ?, ?, ?)"
            );
            ps.setString(1, name);
            ps.setString(2, category);
            ps.setDouble(3, price);
            ps.setString(4, description);
            ps.setString(5, imagePath);
            ps.executeUpdate();

            JOptionPane.showMessageDialog(this, "✅ Product added successfully!");
            clearFields();
            loadProducts();
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "❌ Invalid price! Please enter a valid number.");
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "❌ Database error: " + e.getMessage());
        }
    }

    // ---- REMOVE PRODUCT ----
    private void removeProduct() {
        int selectedRow = productTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a product to remove.");
            return;
        }

        int productId = (int) model.getValueAt(selectedRow, 0);
        try {
            PreparedStatement ps = conn.prepareStatement("DELETE FROM products WHERE id = ?");
            ps.setInt(1, productId);
            ps.executeUpdate();

            JOptionPane.showMessageDialog(this, "🗑️ Product removed successfully!");
            loadProducts();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error removing product: " + e.getMessage());
        }
    }

    private void clearFields() {
        nameField.setText("");
        categoryField.setText("");
        priceField.setText("");
        descriptionField.setText("");
        imagePathField.setText("");
    }
}
