package com.projectwarehouse.ui;

import com.projectwarehouse.db.DatabaseConnection;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.net.URL;

/**
 * Swing form for managing musical instruments (Warehouse Alat Musik).
 *
 * Features:
 * - Input fields: Instrument ID, Instrument Name, Type, Quantity, Price
 * - Buttons: New, Save, Edit, Delete, Search, Reset
 * - JTable below the form to display search results (from table `barang`)
 * - Uses `DatabaseConnection.getConnection()` for DB access (reads env or properties)
 * - Basic validation: prevents empty fields on Save/Edit
 *
 * Assumptions about DB table `barang` (create if needed):
 *
 * CREATE TABLE barang (
 *   id VARCHAR(50) PRIMARY KEY,
 *   nama VARCHAR(255),
 *   jenis VARCHAR(100),
 *   jumlah INT,
 *   harga DECIMAL(12,2)
 * );
 *
 * If your schema differs, adapt SQL or column names accordingly.
 */
public class InstrumentForm extends JFrame {

    // Form fields
    private final JTextField txtId = new JTextField();
    private final JTextField txtName = new JTextField();
    private final JTextField txtType = new JTextField();
    private final JTextField txtQuantity = new JTextField();
    private final JTextField txtPrice = new JTextField();

    // Buttons (use RoundedButton for modern rounded appearance)
    private final RoundedButton btnNew = new RoundedButton("New");
    private final RoundedButton btnSave = new RoundedButton("Save");
    private final RoundedButton btnEdit = new RoundedButton("Edit");
    private final RoundedButton btnDelete = new RoundedButton("Delete");
    private final RoundedButton btnSearch = new RoundedButton("Search");
    private final RoundedButton btnReset = new RoundedButton("Reset");

    // Table to display search results
    private final DefaultTableModel tableModel = new DefaultTableModel(
            new String[]{"ID", "Name", "Type", "Quantity", "Price"}, 0);
    private final JTable table = new JTable(tableModel);

    // Optional icons (load from resources/images/*.png)
    private ImageIcon iconNew, iconSave, iconEdit, iconDelete, iconSearch, iconReset, bannerIcon;
    // Overlay and main toolbar buttons (so inputs can be hidden initially)
    private JPanel formOverlay;
    private JPanel tableOverlay;
    private RoundedButton btnNewMain, btnSaveMain, btnSearchMain, btnResetMain;

    public InstrumentForm() {
        super("Warehouse Alat Musik - Instrument Manager");
        initComponents();
        attachHandlers();
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(800, 600);
        setLocationRelativeTo(null); // center
    }

    private void initComponents() {
        // Try load icons from resources; if not present, UI will still work with text-only buttons
        loadIcons();

        // Apply modern styles to buttons (colors chosen for a Gen-Z palette)
        styleButton(btnNew, iconNew, new Color(20, 184, 166));      // teal
        styleButton(btnSave, iconSave, new Color(129, 72, 255));     // purple
        styleButton(btnEdit, iconEdit, new Color(255, 159, 67));     // orange
        styleButton(btnDelete, iconDelete, new Color(239, 68, 68));  // red
        styleButton(btnSearch, iconSearch, new Color(59, 130, 246)); // blue
        styleButton(btnReset, iconReset, new Color(107, 114, 128));  // gray

        // Background: paint the banner image stretched to fill the window if available
        JPanel backgroundPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                if (bannerIcon != null) {
                    Image img = bannerIcon.getImage();
                    // draw scaled to full panel size so the picture is the app background
                    g2.drawImage(img, 0, 0, getWidth(), getHeight(), this);
                } else {
                    // fallback gradient
                    Color c1 = new Color(129, 72, 255); // purple
                    Color c2 = new Color(255, 84, 145); // pink
                    GradientPaint gp = new GradientPaint(0, 0, c1, getWidth(), getHeight(), c2);
                    g2.setPaint(gp);
                    g2.fillRect(0, 0, getWidth(), getHeight());
                }
                g2.dispose();
            }
        };
        backgroundPanel.setLayout(new BorderLayout(8, 8));
        // Create labels
        JLabel lblId = new JLabel("Instrument ID:");
        JLabel lblName = new JLabel("Instrument Name:");
        JLabel lblType = new JLabel("Type:");
        JLabel lblQuantity = new JLabel("Quantity:");
        JLabel lblPrice = new JLabel("Price:");

    // Put form fields on a rounded card using GridBagLayout so labels/fields align in a grid
    // and resize nicely. We use a RoundedPanel to provide soft shadow and rounded corners.
    Font uiFont = new Font("Segoe UI", Font.PLAIN, 14);
    lblId.setFont(uiFont);
    lblName.setFont(uiFont);
    lblType.setFont(uiFont);
    lblQuantity.setFont(uiFont);
    lblPrice.setFont(uiFont);
    txtId.setFont(uiFont);
    txtName.setFont(uiFont);
    txtType.setFont(uiFont);
    txtQuantity.setFont(uiFont);
    txtPrice.setFont(uiFont);

    RoundedPanel formCard = new RoundedPanel(16);
    formCard.setLayout(new GridBagLayout());
    formCard.setBackground(new Color(255,255,255,230));
    GridBagConstraints gbc = new GridBagConstraints();
    gbc.insets = new Insets(8, 12, 8, 12);
    gbc.fill = GridBagConstraints.HORIZONTAL;

    // Labels column (right-aligned)
    gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0; gbc.anchor = GridBagConstraints.EAST;
    formCard.add(lblId, gbc);
    gbc.gridy++; formCard.add(lblName, gbc);
    gbc.gridy++; formCard.add(lblType, gbc);
    gbc.gridy++; formCard.add(lblQuantity, gbc);
    gbc.gridy++; formCard.add(lblPrice, gbc);

    // Fields column (expandable)
    gbc.gridx = 1; gbc.gridy = 0; gbc.weightx = 1.0; gbc.anchor = GridBagConstraints.WEST;
    formCard.add(txtId, gbc);
    gbc.gridy++; formCard.add(txtName, gbc);
    gbc.gridy++; formCard.add(txtType, gbc);
    gbc.gridy++; formCard.add(txtQuantity, gbc);
    gbc.gridy++; formCard.add(txtPrice, gbc);

    // Action buttons row (below fields) - we create a horizontal button row with equal sized rounded buttons
    JPanel actionsRow = new JPanel(new GridLayout(1, 3, 12, 0));
    actionsRow.setOpaque(false);
    // Use rounded appearance for form buttons as well
    styleButton(btnSave, iconSave, new Color(120,160,255));
    styleButton(btnReset, iconReset, new Color(180,180,200));
    styleButton(btnDelete, iconDelete, new Color(240,120,120));
    actionsRow.add(btnSave);
    actionsRow.add(btnReset);
    actionsRow.add(btnDelete);

    gbc.gridx = 0; gbc.gridy++; gbc.gridwidth = 2; gbc.weightx = 1.0; gbc.anchor = GridBagConstraints.CENTER;
    formCard.add(actionsRow, gbc);

        // Put table inside a scroll pane
        JScrollPane tableScroll = new JScrollPane(table);
    // Table styling: modern look
    table.setRowHeight(28);
    table.setFillsViewportHeight(true);
    table.setShowGrid(false);
    table.setIntercellSpacing(new Dimension(0, 0));
    table.setSelectionBackground(new Color(129, 72, 255));
    table.getTableHeader().setBackground(new Color(240, 240, 240));
    table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
    table.setFont(new Font("Segoe UI", Font.PLAIN, 12));

    // Create a translucent overlay panel (center) that holds the form and the table
    JPanel overlay = new JPanel(new BorderLayout(10, 10));
    overlay.setOpaque(false);

    // Create a top button bar that is always visible (Save/Search/New/Reset)
    JPanel buttonBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
    buttonBar.setOpaque(false);
    btnNewMain = new RoundedButton("New");
    btnSaveMain = new RoundedButton("Save");
    btnSearchMain = new RoundedButton("Search");
    btnResetMain = new RoundedButton("Reset");
    styleButton(btnNewMain, iconNew, new Color(20, 184, 166));
    styleButton(btnSaveMain, iconSave, new Color(129, 72, 255));
    styleButton(btnSearchMain, iconSearch, new Color(59, 130, 246));
    styleButton(btnResetMain, iconReset, new Color(107, 114, 128));
    buttonBar.add(btnNewMain);
    buttonBar.add(btnSaveMain);
    buttonBar.add(btnSearchMain);
    buttonBar.add(btnResetMain);

    // Create a semi-transparent panel for the form area so inputs are readable but background shows through
    formOverlay = new JPanel(new BorderLayout());
    formOverlay.setOpaque(true);
    formOverlay.setBackground(new Color(255, 255, 255, 200)); // translucent white
    formOverlay.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
    // Put the rounded form card into the overlay (provides shadow + rounded corner visual)
    formOverlay.add(formCard, BorderLayout.NORTH);
    // Start hidden — inputs only appear when user clicks Save or Search from the top bar
    formOverlay.setVisible(false);

    // Create a semi-transparent panel for the table area (hidden by default)
    tableOverlay = new JPanel(new BorderLayout());
    tableOverlay.setOpaque(true);
    tableOverlay.setBackground(new Color(255, 255, 255, 180));
    tableOverlay.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
    tableOverlay.add(tableScroll, BorderLayout.CENTER);
    tableOverlay.setVisible(false); // hide results until user searches or saves

    overlay.add(formOverlay, BorderLayout.NORTH);
    overlay.add(tableOverlay, BorderLayout.CENTER);

    // Main content - set the frame content pane to the background panel and add overlay on top center
    Container content = getContentPane();
    content.setLayout(new BorderLayout());
    content.add(backgroundPanel, BorderLayout.CENTER);
    // Put button bar at top and overlay in the center of backgroundPanel so the background remains visible around it
    backgroundPanel.add(buttonBar, BorderLayout.NORTH);
    backgroundPanel.add(overlay, BorderLayout.CENTER);
    }

    // Load ImageIcons from classpath resources/images or leave null if not found
    private void loadIcons() {
        iconNew = loadIconFromResource("/images/new.png");
        iconSave = loadIconFromResource("/images/save.png");
        iconEdit = loadIconFromResource("/images/edit.png");
        iconDelete = loadIconFromResource("/images/delete.png");
        iconSearch = loadIconFromResource("/images/search.png");
        iconReset = loadIconFromResource("/images/reset.png");
        bannerIcon = loadIconFromResource("/images/banner.png");
    }

    private ImageIcon loadIconFromResource(String path) {
        try {
            URL res = getClass().getResource(path);
            if (res != null) return new ImageIcon(res);
        } catch (Exception ignored) {
        }
        return null;
    }

    // Apply modern styles to buttons (called when building UI)
    private void styleButton(JButton b, ImageIcon icon, Color bg) {
        if (icon != null) b.setIcon(icon);
        b.setBackground(bg);
        b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setFont(new Font("Segoe UI", Font.BOLD, 12));
        b.setOpaque(true);
    }

    private void attachHandlers() {
        // New clears fields for entry
        btnNew.addActionListener(e -> clearFields());
        // top bar new
        btnNewMain.addActionListener(e -> {
            formOverlay.setVisible(true);
            clearFields();
            txtId.requestFocus();
        });

        // Save inserts a new row into `barang` table
        btnSave.addActionListener(this::onSave);
        // top bar save: if form hidden -> show it; otherwise perform save
        btnSaveMain.addActionListener(e -> {
            if (!formOverlay.isVisible()) {
                formOverlay.setVisible(true);
                txtId.requestFocus();
            } else {
                onSave((ActionEvent) e);
            }
        });

        // Edit updates an existing record by ID
        btnEdit.addActionListener(this::onEdit);

        // Delete removes a record by ID
        btnDelete.addActionListener(this::onDelete);

        // Search queries the table and shows results in the JTable
        btnSearch.addActionListener(this::onSearch);
        // top bar search: show form if hidden, else perform search
        btnSearchMain.addActionListener(e -> {
            if (!formOverlay.isVisible()) {
                formOverlay.setVisible(true);
                txtId.requestFocus();
            } else {
                onSearch((ActionEvent) e);
            }
        });

        // Reset clears fields and reloads table
        btnReset.addActionListener(e -> {
            clearFields();
            loadAll();
        });
        btnResetMain.addActionListener(e -> {
            clearFields();
            loadAll();
            formOverlay.setVisible(false);
        });

        // Double-click on table row to populate fields for editing
        table.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                if (evt.getClickCount() == 2) {
                    int row = table.getSelectedRow();
                    if (row >= 0) {
                        txtId.setText((String) tableModel.getValueAt(row, 0));
                        txtName.setText((String) tableModel.getValueAt(row, 1));
                        txtType.setText((String) tableModel.getValueAt(row, 2));
                        txtQuantity.setText(String.valueOf(tableModel.getValueAt(row, 3)));
                        txtPrice.setText(String.valueOf(tableModel.getValueAt(row, 4)));
                    }
                }
            }
        });

        // Load all records initially
        loadAll();
    }

    // Clear form input fields
    private void clearFields() {
        txtId.setText("");
        txtName.setText("");
        txtType.setText("");
        txtQuantity.setText("");
        txtPrice.setText("");
    }

    // Validate that required fields are not empty
    private boolean validateFields(boolean requireId) {
        if (requireId && txtId.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Instrument ID is required.", "Validation", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        if (txtName.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Instrument Name is required.", "Validation", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        if (txtType.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Type is required.", "Validation", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        if (txtQuantity.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Quantity is required.", "Validation", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        if (txtPrice.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Price is required.", "Validation", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        try {
            Integer.parseInt(txtQuantity.getText().trim());
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Quantity must be an integer.", "Validation", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        try {
            Double.parseDouble(txtPrice.getText().trim());
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Price must be a number.", "Validation", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        return true;
    }

    // Handler for Save button: inserts a new record
    private void onSave(ActionEvent e) {
        if (!validateFields(true)) return;

        String id = txtId.getText().trim();
        String name = txtName.getText().trim();
        String type = txtType.getText().trim();
        int qty = Integer.parseInt(txtQuantity.getText().trim());
        double price = Double.parseDouble(txtPrice.getText().trim());

        String sql = "INSERT INTO barang (id, nama, jenis, jumlah, harga) VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, id);
            ps.setString(2, name);
            ps.setString(3, type);
            ps.setInt(4, qty);
            ps.setDouble(5, price);
            int affected = ps.executeUpdate();
            if (affected > 0) {
                JOptionPane.showMessageDialog(this, "Record saved.", "Success", JOptionPane.INFORMATION_MESSAGE);
                loadAll();
                // show results table after saving
                if (tableOverlay != null) tableOverlay.setVisible(true);
            } else {
                JOptionPane.showMessageDialog(this, "No rows inserted.", "Info", JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error saving record: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // Handler for Edit button: updates record by ID
    private void onEdit(ActionEvent e) {
        if (!validateFields(true)) return;

        String id = txtId.getText().trim();
        String name = txtName.getText().trim();
        String type = txtType.getText().trim();
        int qty = Integer.parseInt(txtQuantity.getText().trim());
        double price = Double.parseDouble(txtPrice.getText().trim());

        String sql = "UPDATE barang SET nama = ?, jenis = ?, jumlah = ?, harga = ? WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, name);
            ps.setString(2, type);
            ps.setInt(3, qty);
            ps.setDouble(4, price);
            ps.setString(5, id);
            int affected = ps.executeUpdate();
            if (affected > 0) {
                JOptionPane.showMessageDialog(this, "Record updated.", "Success", JOptionPane.INFORMATION_MESSAGE);
                loadAll();
            } else {
                JOptionPane.showMessageDialog(this, "No rows updated (check ID).", "Info", JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error updating record: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // Handler for Delete button: deletes record by ID
    private void onDelete(ActionEvent e) {
        String id = txtId.getText().trim();
        if (id.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Instrument ID is required to delete.", "Validation", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this, "Delete record with ID='" + id + "'?", "Confirm Delete", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;

        String sql = "DELETE FROM barang WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, id);
            int affected = ps.executeUpdate();
            if (affected > 0) {
                JOptionPane.showMessageDialog(this, "Record deleted.", "Success", JOptionPane.INFORMATION_MESSAGE);
                loadAll();
                clearFields();
            } else {
                JOptionPane.showMessageDialog(this, "No rows deleted (check ID).", "Info", JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error deleting record: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // Handler for Search button: queries the database and fills the JTable
    private void onSearch(ActionEvent e) {
        String id = txtId.getText().trim();
        String name = txtName.getText().trim();
        String type = txtType.getText().trim();

        // Build a flexible query: if all empty, select all
        StringBuilder sql = new StringBuilder("SELECT id, nama, jenis, jumlah, harga FROM barang");
        boolean whereAdded = false;
        if (!id.isEmpty()) {
            sql.append(" WHERE id LIKE ?");
            whereAdded = true;
        }
        if (!name.isEmpty()) {
            sql.append(whereAdded ? " AND nama LIKE ?" : " WHERE nama LIKE ?");
            whereAdded = true;
        }
        if (!type.isEmpty()) {
            sql.append(whereAdded ? " AND jenis LIKE ?" : " WHERE jenis LIKE ?");
        }

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {

            int idx = 1;
            if (!id.isEmpty()) ps.setString(idx++, "%" + id + "%");
            if (!name.isEmpty()) ps.setString(idx++, "%" + name + "%");
            if (!type.isEmpty()) ps.setString(idx++, "%" + type + "%");

            ResultSet rs = ps.executeQuery();
            populateTable(rs);
            // show results table after search
            if (tableOverlay != null) tableOverlay.setVisible(true);

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Search error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // Load all records into table
    private void loadAll() {
        String sql = "SELECT id, nama, jenis, jumlah, harga FROM barang";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            populateTable(rs);
        } catch (SQLException ex) {
            // Show error but don't crash GUI
            System.err.println("Error loading data: " + ex.getMessage());
        }
    }

    // Populate table model from ResultSet
    private void populateTable(ResultSet rs) throws SQLException {
        // Clear existing rows
        tableModel.setRowCount(0);
        while (rs.next()) {
            String id = rs.getString("id");
            String name = rs.getString("nama");
            String jenis = rs.getString("jenis");
            int jumlah = rs.getInt("jumlah");
            double harga = rs.getDouble("harga");
            tableModel.addRow(new Object[]{id, name, jenis, jumlah, harga});
        }
    }

    // Main launcher for the Swing app
    public static void main(String[] args) {
        // Use system look and feel for a modern appearance when possible
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
        }

        SwingUtilities.invokeLater(() -> {
            InstrumentForm form = new InstrumentForm();
            form.setVisible(true);
        });
    }

    /**
     * RoundedButton: simple JButton subclass that paints a rounded rectangle background.
     * This is used to achieve modern rounded buttons with consistent padding and colors.
     */
    private static class RoundedButton extends JButton {
        private final int radius = 12;

        public RoundedButton(String text) {
            super(text);
            setContentAreaFilled(false);
            setFocusPainted(false);
            setBorderPainted(false);
            setOpaque(false);
            setForeground(Color.WHITE);
            setFont(new Font("Segoe UI", Font.BOLD, 13));
            setMargin(new Insets(8, 14, 8, 14));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            Color bg = getBackground();
            if (getModel().isPressed()) {
                bg = bg.darker();
            }
            // Draw rounded background
            g2.setColor(bg);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), radius, radius);
            super.paintComponent(g2);
            g2.dispose();
        }

        // Ensure text is painted on top of our rounded background
        @Override
        public void paintBorder(Graphics g) {
            // no border
        }
    }

    /**
     * RoundedPanel draws a soft shadow and rounded rectangle background to create a card-like surface
     * that contrasts with the app background. It helps inputs remain readable while keeping the
     * background image visible around the card.
     */
    private static class RoundedPanel extends JPanel {
        private final int radius;

        public RoundedPanel(int radius) {
            this.radius = radius;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            int w = getWidth();
            int h = getHeight();
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            // Soft shadow (drawn as a semi-transparent rounded rect slightly offset)
            g2.setColor(new Color(0, 0, 0, 30));
            g2.fillRoundRect(6, 6, w - 12, h - 12, radius, radius);

            // Main card background
            g2.setColor(getBackground());
            g2.fillRoundRect(0, 0, w - 12, h - 12, radius, radius);
            g2.dispose();

            super.paintComponent(g);
        }
    }
}
