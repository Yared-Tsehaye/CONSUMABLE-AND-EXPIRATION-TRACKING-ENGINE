package ui;

import com.expiryengine.domain.*;
import com.expiryengine.persistence.AuthService;
import com.expiryengine.persistence.DataStore;
import com.expiryengine.service.Inventory;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;
import java.time.LocalDate;
import java.util.List;

public class DashboardFrame extends JFrame {
    private final User currentUser;
    private final AuthService authService;
    private final Inventory inventory;
    private final DataStore dataStore;
    private final File dbFile;

    private final JTabbedPane tabs = new JTabbedPane();

    // Admin Dashboard counters
    private final JLabel totalBatchesLabel = new JLabel("Total Batches: 0");
    private final JLabel nearExpiryLabel = new JLabel("Near Expiry: 0");
    private final JLabel expiredLabel = new JLabel("Expired: 0");
    private final JLabel lowStockLabel = new JLabel("Low Stock Items: 0");

    // FEFO Table
    private final DefaultTableModel fefoModel = new DefaultTableModel(
            new String[]{"Item ID", "Item Name", "Batch No", "Qty", "Mfg Date", "Exp Date", "Status"}, 0
    ) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    // Alerts Table
    private final DefaultTableModel alertsModel = new DefaultTableModel(
            new String[]{"Level", "Batch Ref", "Item", "Details"}, 0
    ) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    // POS Controls
    private final JTextField itemQueryField = new JTextField(16);
    private final JTextField qtyField = new JTextField(8);
    private final JLabel posMessageLabel = new JLabel("[READY] Enter Item ID or Barcode and Quantity.");

    public DashboardFrame(User currentUser, AuthService authService,
                          Inventory inventory, DataStore dataStore, File dbFile) {
        this.currentUser = currentUser;
        this.authService = authService;
        this.inventory = inventory;
        this.dataStore = dataStore;
        this.dbFile = dbFile;

        setTitle("Consumable & Expiration Tracking Engine - " + currentUser.getRole() + " (" + currentUser.getUsername() + ")");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(980, 620);
        setLocationRelativeTo(null);

        initUI();
        refreshAll();
    }

    private void initUI() {
        setLayout(new BorderLayout());

        // Top bar for <= 3-click reach across core workflows
        JPanel nav = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        JButton adminTabBtn = new JButton("Admin Dashboard");
        JButton posTabBtn = new JButton("Cashier POS");
        JButton alertsTabBtn = new JButton("Alerts");
        JButton refreshBtn = new JButton("Refresh");
        JButton logoutBtn = new JButton("Logout");

        nav.add(adminTabBtn);
        nav.add(posTabBtn);
        nav.add(alertsTabBtn);
        nav.add(refreshBtn);
        nav.add(logoutBtn);
        add(nav, BorderLayout.NORTH);

        tabs.addTab("Admin Dashboard (FEFO)", buildAdminDashboard());
        tabs.addTab("Cashier POS", buildPosPanel());
        tabs.addTab("Alerts", buildAlertsPanel());
        add(tabs, BorderLayout.CENTER);

        if (currentUser.getRole() == Role.CASHIER) {
            tabs.setSelectedIndex(1);
            adminTabBtn.setEnabled(false);
        }

        adminTabBtn.addActionListener(e -> tabs.setSelectedIndex(0));
        posTabBtn.addActionListener(e -> tabs.setSelectedIndex(1));
        alertsTabBtn.addActionListener(e -> tabs.setSelectedIndex(2));
        refreshBtn.addActionListener(e -> refreshAll());
        logoutBtn.addActionListener(e -> {
            new LoginFrame(authService, inventory, dataStore, dbFile).setVisible(true);
            dispose();
        });
    }

    private JPanel buildAdminDashboard() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel counters = new JPanel(new GridLayout(1, 4, 10, 10));
        counters.add(createCounterCard(totalBatchesLabel, new Color(230, 240, 255)));
        counters.add(createCounterCard(nearExpiryLabel, new Color(255, 243, 205)));
        counters.add(createCounterCard(expiredLabel, new Color(255, 220, 220)));
        counters.add(createCounterCard(lowStockLabel, new Color(255, 232, 210)));
        panel.add(counters, BorderLayout.NORTH);

        JTable fefoTable = new JTable(fefoModel);
        fefoTable.getColumnModel().getColumn(6).setCellRenderer(new ColorTextStatusRenderer());
        panel.add(new JScrollPane(fefoTable), BorderLayout.CENTER);

        return panel;
    }

    private JPanel buildPosPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        JPanel form = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        form.add(new JLabel("Item ID or Barcode:"));
        form.add(itemQueryField);
        form.add(new JLabel("Quantity:"));
        form.add(qtyField);

        JButton sellBtn = new JButton("Commit Sale (FEFO)");
        form.add(sellBtn);

        panel.add(form, BorderLayout.NORTH);
        panel.add(posMessageLabel, BorderLayout.SOUTH);

        sellBtn.addActionListener(e -> handlePosSale());
        return panel;
    }

    private JPanel buildAlertsPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JTable alertsTable = new JTable(alertsModel);
        alertsTable.getColumnModel().getColumn(0).setCellRenderer(new ColorTextStatusRenderer());
        panel.add(new JScrollPane(alertsTable), BorderLayout.CENTER);

        return panel;
    }

    private JPanel createCounterCard(JLabel label, Color bg) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(bg);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Color.GRAY),
                BorderFactory.createEmptyBorder(12, 12, 12, 12)
        ));
        label.setFont(new Font("SansSerif", Font.BOLD, 14));
        card.add(label, BorderLayout.CENTER);
        return card;
    }

    private void handlePosSale() {
        String query = itemQueryField.getText().trim();
        String qtyStr = qtyField.getText().trim();

        if (query.isEmpty()) {
            setPosMessage("[ERROR] Please enter an Item ID or Barcode.", new Color(180, 0, 0));
            return;
        }

        double qty;
        try {
            qty = Double.parseDouble(qtyStr);
            if (qty <= 0) {
                setPosMessage("[ERROR] Quantity must be greater than 0.", new Color(180, 0, 0));
                return;
            }
        } catch (NumberFormatException ex) {
            setPosMessage("[ERROR] Quantity must be a valid number.", new Color(180, 0, 0));
            return;
        }

        Item item = inventory.findItem(query)
                .orElseGet(() -> inventory.findByBarcode(query).orElse(null));
        if (item == null) {
            setPosMessage("[ERROR] Item not found: " + query, new Color(180, 0, 0));
            return;
        }

        try {
            // Deduct from earliest-expiry batches via FEFO while blocking expired batches
            double remaining = qty;
            List<Batch> fefoBatches = inventory.fefoSort(item.getItemId());
            LocalDate today = LocalDate.now();

            double availableSafeQty = 0;
            for (Batch b : fefoBatches) {
                if (inventory.checkExpiry(b, today) != ExpiryStatus.EXPIRED && b.getQty() > 0) {
                    availableSafeQty += b.getQty();
                }
            }
            if (availableSafeQty < qty) {
                setPosMessage("[BLOCKED] Insufficient non-expired stock (Available: " + availableSafeQty + ").", new Color(180, 0, 0));
                return;
            }

            for (Batch b : fefoBatches) {
                if (remaining <= 0) break;
                if (inventory.checkExpiry(b, today) == ExpiryStatus.EXPIRED || b.getQty() <= 0) continue;
                double take = Math.min(b.getQty(), remaining);
                b.adjustQty(-take);
                remaining -= take;
            }

            Sale sale = new Sale(currentUser.getUserId());
            dataStore.getSales().add(sale);
            dataStore.refreshAlerts();
            if (dbFile != null) dataStore.save(dbFile);

            setPosMessage("[SUCCESS] Sold " + qty + " of " + item.getName() + " (FEFO applied).", new Color(0, 120, 0));
            itemQueryField.setText("");
            qtyField.setText("");
            refreshAll();
        } catch (Exception ex) {
            setPosMessage("[BLOCKED / ERROR] " + ex.getMessage(), new Color(180, 0, 0));
        }
    }

    private void setPosMessage(String text, Color color) {
        posMessageLabel.setText(text);
        posMessageLabel.setForeground(color);
    }

    public void refreshAll() {
        LocalDate today = LocalDate.now();
        fefoModel.setRowCount(0);
        alertsModel.setRowCount(0);

        List<Batch> sortedBatches = inventory.fefoSortAll();
        int nearCount = 0;
        int expiredCount = 0;

        for (Batch b : sortedBatches) {
            ExpiryStatus st = inventory.checkExpiry(b, today);
            if (st == ExpiryStatus.NEAR_EXPIRY) nearCount++;
            if (st == ExpiryStatus.EXPIRED) expiredCount++;

            String itemName = inventory.findItem(b.getItemId()).map(Item::getName).orElse("Unknown");
            fefoModel.addRow(new Object[]{
                    b.getItemId(),
                    itemName,
                    b.getBatchNo(),
                    b.getQty(),
                    b.getMfgDate(),
                    b.getExpDate(),
                    formatStatusBadge(st)
            });
        }

        dataStore.refreshAlerts();
        List<Alert> alerts = dataStore.getAlerts();
        for (Alert a : alerts) {
            alertsModel.addRow(new Object[]{
                    "[" + a.getLevel().name() + "]",
                    a.getBatchRef(),
                    a.getItemName(),
                    a.getMessage()
            });
        }

        totalBatchesLabel.setText("Total Batches: " + sortedBatches.size());
        nearExpiryLabel.setText("Near Expiry: " + nearCount);
        expiredLabel.setText("Expired: " + expiredCount);
        lowStockLabel.setText("Low Stock Items: " + inventory.lowStock().size());
    }

    private String formatStatusBadge(ExpiryStatus st) {
        if (st == ExpiryStatus.EXPIRED) return "[EXPIRED]";
        if (st == ExpiryStatus.NEAR_EXPIRY) return "[NEAR EXPIRY]";
        return "[SAFE]";
    }

    // Color + text renderer so status is never conveyed by color alone
    private static class ColorTextStatusRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                       boolean hasFocus, int row, int column) {
            Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            String text = value == null ? "" : value.toString();

            if (!isSelected) {
                if (text.contains("EXPIRED")) {
                    c.setBackground(new Color(255, 210, 210));
                    c.setForeground(new Color(150, 0, 0));
                } else if (text.contains("NEAR") || text.contains("LOW")) {
                    c.setBackground(new Color(255, 240, 200));
                    c.setForeground(new Color(150, 90, 0));
                } else {
                    c.setBackground(new Color(215, 245, 215));
                    c.setForeground(new Color(0, 110, 0));
                }
            }
            return c;
        }
    }
}