package ui;

import com.expiryengine.domain.*;
import com.expiryengine.persistence.AuthService;
import com.expiryengine.persistence.CsvUtil;
import com.expiryengine.persistence.DataStore;
import com.expiryengine.service.Inventory;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;
import java.time.LocalDate;
import java.util.List;

/**
 * Member 5 (Tilahun Berga) - v2 enhanced Swing dashboard.
 * Features: sidebar navigation, KPI cards, 9 sections, dialogs, and status renderers.
 * Integration rule: UI only calls Inventory/AuthService/DataStore/CsvUtil (existing APIs).
 */
public class DashboardFrame extends JFrame {
    private final User currentUser;
    private final AuthService authService;
    private final Inventory inventory;
    private final DataStore dataStore;
    private final File dbFile;

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel content = new JPanel(cardLayout);
    private final JLabel statusBar = new JLabel("Ready.");

    // KPI labels
    private final JLabel kpiBatches = new JLabel("0");
    private final JLabel kpiNear = new JLabel("0");
    private final JLabel kpiExpired = new JLabel("0");
    private final JLabel kpiLowStock = new JLabel("0");
    private final JLabel kpiItems = new JLabel("0");
    private final JLabel kpiAlerts = new JLabel("0");

    // Tables
    private final DefaultTableModel fefoModel = model("Item ID", "Item Name", "Batch No", "Qty", "Mfg Date", "Exp Date", "Status");
    private final DefaultTableModel itemsModel = model("Item ID", "Name", "Category", "Barcode", "Mode", "Unit Price", "Min Stock", "Supplier ID");
    private final DefaultTableModel batchesModel = model("Batch No", "Item ID", "Item Name", "Qty", "Mfg Date", "Exp Date", "Location", "Status");
    private final DefaultTableModel alertsModel = model("Level", "Batch Ref", "Item", "Details", "Ack");
    private final DefaultTableModel suppliersModel = model("Supplier ID", "Name", "Phone", "Lead Time (days)");
    private final DefaultTableModel usersModel = model("User ID", "Username", "Role");
    private final DefaultTableModel salesModel = model("Sale ID", "Date/Time", "Cashier User ID", "Lines");

    // POS
    private final JTextField itemQueryField = new JTextField(18);
    private final JTextField qtyField = new JTextField(8);
    private final JLabel posMessageLabel = new JLabel("[READY] Scan barcode or enter Item ID, then quantity.");

    // Reports
    private final JTextArea reportArea = new JTextArea(14, 60);

    public DashboardFrame(User currentUser, AuthService authService,
                          Inventory inventory, DataStore dataStore, File dbFile) {
        this.currentUser = currentUser;
        this.authService = authService;
        this.inventory = inventory;
        this.dataStore = dataStore;
        this.dbFile = dbFile;

        setTitle("Consumable & Expiration Tracking Engine - " + currentUser.getRole() + " (" + currentUser.getUsername() + ")");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1180, 700));
        setSize(1280, 760);
        setLocationRelativeTo(null);

        initUI();
        refreshAll();
        showSection(isAdmin() ? "Dashboard" : "POS");
    }

    private void initUI() {
        setLayout(new BorderLayout());
        getContentPane().setBackground(UiTheme.BG);

        add(buildHeader(), BorderLayout.NORTH);
        add(buildSidebar(), BorderLayout.WEST);
        add(buildContent(), BorderLayout.CENTER);
        add(buildStatusBar(), BorderLayout.SOUTH);
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(UiTheme.CARD);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, UiTheme.BORDER),
                new EmptyBorder(10, 16, 10, 16)));

        JLabel title = new JLabel("Expiry Tracking Engine");
        title.setFont(new Font("SansSerif", Font.BOLD, 20));
        title.setForeground(UiTheme.NAVY);

        JLabel sub = new JLabel("  |  " + currentUser.getRole() + " workspace  •  3-click reach navigation");
        sub.setFont(UiTheme.BODY);
        sub.setForeground(UiTheme.MUTED);

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        left.setOpaque(false);
        left.add(title);
        left.add(sub);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        right.setOpaque(false);
        JLabel userLabel = new JLabel("Signed in: " + currentUser.getUsername() + " (" + currentUser.getRole() + ")");
        userLabel.setFont(UiTheme.BODY);
        userLabel.setForeground(UiTheme.TEXT);
        JButton refreshBtn = UiTheme.ghostButton("Refresh");
        JButton logoutBtn = UiTheme.primaryButton("Logout");
        refreshBtn.addActionListener(e -> refreshAll());
        logoutBtn.addActionListener(e -> logout());
        right.add(userLabel);
        right.add(refreshBtn);
        right.add(logoutBtn);

        header.add(left, BorderLayout.WEST);
        header.add(right, BorderLayout.EAST);
        return header;
    }

    private JPanel buildSidebar() {
        JPanel side = new JPanel();
        side.setLayout(new BoxLayout(side, BoxLayout.Y_AXIS));
        side.setBackground(UiTheme.NAVY);
        side.setPreferredSize(new Dimension(220, 0));
        side.setBorder(new EmptyBorder(14, 10, 14, 10));

        JLabel navTitle = new JLabel("NAVIGATION");
        navTitle.setForeground(new Color(170, 190, 220));
        navTitle.setFont(UiTheme.SMALL);
        navTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        side.add(navTitle);
        side.add(Box.createVerticalStrut(10));

        // 9 sections
        addNav(side, "Dashboard", "Dashboard");
        addNav(side, "Items", "Items");
        addNav(side, "Batches", "Batches");
        addNav(side, "POS / Sales", "POS");
        addNav(side, "Alerts", "Alerts");
        addNav(side, "Suppliers", "Suppliers");
        addNav(side, "Users", "Users");
        addNav(side, "Reports", "Reports");
        addNav(side, "Import / Export", "ImportExport");

        side.add(Box.createVerticalGlue());
        JLabel tip = new JLabel("<html><div style='width:170px;color:#b7c8df;'>Tip: use the sidebar for 1-click access to every core workflow.</div></html>");
        tip.setFont(UiTheme.SMALL);
        tip.setAlignmentX(Component.LEFT_ALIGNMENT);
        side.add(tip);
        return side;
    }

    private void addNav(JPanel side, String label, String sectionKey) {
        JButton btn = UiTheme.navButton(label);
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
        btn.addActionListener(e -> showSection(sectionKey));
        // Role-based visibility: cashier gets POS + Alerts + Dashboard(read-only view) + Reports basic
        if (!isAdmin() && !(sectionKey.equals("POS") || sectionKey.equals("Alerts") || sectionKey.equals("Dashboard") || sectionKey.equals("Reports"))) {
            btn.setEnabled(false);
            btn.setToolTipText("Admin role required");
        }
        side.add(btn);
        side.add(Box.createVerticalStrut(6));
    }

    private JPanel buildContent() {
        content.setBackground(UiTheme.BG);
        content.setBorder(new EmptyBorder(14, 14, 14, 14));

        content.add(buildDashboardSection(), "Dashboard");
        content.add(buildItemsSection(), "Items");
        content.add(buildBatchesSection(), "Batches");
        content.add(buildPosSection(), "POS");
        content.add(buildAlertsSection(), "Alerts");
        content.add(buildSuppliersSection(), "Suppliers");
        content.add(buildUsersSection(), "Users");
        content.add(buildReportsSection(), "Reports");
        content.add(buildImportExportSection(), "ImportExport");
        return content;
    }

    private JPanel buildStatusBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(new Color(240, 243, 247));
        bar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, UiTheme.BORDER),
                new EmptyBorder(6, 12, 6, 12)));
        statusBar.setFont(UiTheme.SMALL);
        statusBar.setForeground(UiTheme.MUTED);
        bar.add(statusBar, BorderLayout.WEST);
        bar.add(new JLabel("FEFO enforced  •  Color + text status labels"), BorderLayout.EAST);
        return bar;
    }

    // -------------------- Sections --------------------

    private JPanel buildDashboardSection() {
        JPanel panel = page();
        panel.add(sectionHeader("Dashboard", "Live overview of batches, expiry risk, and FEFO order."), BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout(12, 12));
        body.setOpaque(false);

        JPanel kpis = new JPanel(new GridLayout(1, 6, 10, 10));
        kpis.setOpaque(false);
        kpis.add(kpiCard("Total Batches", kpiBatches, new Color(230, 240, 255)));
        kpis.add(kpiCard("Near Expiry", kpiNear, UiTheme.WARN_BG));
        kpis.add(kpiCard("Expired", kpiExpired, UiTheme.DANGER_BG));
        kpis.add(kpiCard("Low Stock Items", kpiLowStock, new Color(255, 236, 220)));
        kpis.add(kpiCard("Total Items", kpiItems, new Color(232, 245, 255)));
        kpis.add(kpiCard("Active Alerts", kpiAlerts, new Color(243, 236, 255)));
        body.add(kpis, BorderLayout.NORTH);

        JTable table = new JTable(fefoModel);
        UiTheme.styleTable(table);
        table.getColumnModel().getColumn(6).setCellRenderer(new UiTheme.StatusRenderer());
        JPanel tableCard = wrapTable("FEFO Batch Queue (earliest expiry first)", table,
                "This view is the admin control point: review risk and act before expiry.");
        body.add(tableCard, BorderLayout.CENTER);

        panel.add(body, BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildItemsSection() {
        JPanel panel = page();
        panel.add(sectionHeader("Items", "Manage catalog items. Pricing and barcode are validated by the domain model."), BorderLayout.NORTH);
        JTable table = new JTable(itemsModel);
        UiTheme.styleTable(table);
        JPanel card = wrapTable("Item Catalog", table, "Use Add Item to register a new product (perishable or non-perishable).");
        panel.add(card, BorderLayout.CENTER);

        JPanel actions = actionsBar();
        JButton add = UiTheme.primaryButton("Add Item");
        JButton remove = UiTheme.ghostButton("Remove Selected");
        add.addActionListener(e -> { if (requireAdmin()) { showAddItemDialog(); } });
        remove.addActionListener(e -> { if (requireAdmin()) { removeSelectedItem(table); } });
        actions.add(add);
        actions.add(remove);
        panel.add(actions, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel buildBatchesSection() {
        JPanel panel = page();
        panel.add(sectionHeader("Batches", "Track batch quantity, manufacturing and expiry dates (FEFO source of truth)."), BorderLayout.NORTH);
        JTable table = new JTable(batchesModel);
        UiTheme.styleTable(table);
        table.getColumnModel().getColumn(7).setCellRenderer(new UiTheme.StatusRenderer());
        panel.add(wrapTable("Batches (FEFO sorted)", table, "Expired batches are blocked from POS sales."), BorderLayout.CENTER);

        JPanel actions = actionsBar();
        JButton add = UiTheme.primaryButton("Add Batch");
        add.addActionListener(e -> { if (requireAdmin()) { showAddBatchDialog(); } });
        actions.add(add);
        panel.add(actions, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel buildPosSection() {
        JPanel panel = page();
        panel.add(sectionHeader("Cashier POS", "Scan/enter barcode or item ID, enter quantity, and commit a FEFO sale."), BorderLayout.NORTH);

        JPanel card = UiTheme.card();
        card.setLayout(new GridBagLayout());
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(8, 8, 8, 8);
        g.anchor = GridBagConstraints.WEST;

        g.gridx = 0; g.gridy = 0;
        card.add(label("Item ID or Barcode (scanner-friendly):"), g);
        g.gridx = 1;
        itemQueryField.setFont(UiTheme.BODY);
        itemQueryField.setMargin(new Insets(6, 8, 6, 8));
        card.add(itemQueryField, g);

        g.gridx = 0; g.gridy = 1;
        card.add(label("Quantity:"), g);
        g.gridx = 1;
        qtyField.setFont(UiTheme.BODY);
        qtyField.setMargin(new Insets(6, 8, 6, 8));
        card.add(qtyField, g);

        g.gridx = 1; g.gridy = 2;
        JButton sellBtn = UiTheme.primaryButton("Commit Sale (FEFO)");
        card.add(sellBtn, g);

        g.gridx = 0; g.gridy = 3; g.gridwidth = 2; g.fill = GridBagConstraints.HORIZONTAL;
        posMessageLabel.setFont(UiTheme.BODY_BOLD);
        posMessageLabel.setForeground(UiTheme.MUTED);
        card.add(posMessageLabel, g);

        sellBtn.addActionListener(e -> handlePosSale());
        // Scanner wedge friendly: Enter in qty field commits.
        qtyField.addActionListener(e -> handlePosSale());
        itemQueryField.addActionListener(e -> qtyField.requestFocusInWindow());

        JPanel body = new JPanel(new BorderLayout());
        body.setOpaque(false);
        body.add(card, BorderLayout.NORTH);

        // Small recent sales table for visibility
        JTable salesTable = new JTable(salesModel);
        UiTheme.styleTable(salesTable);
        body.add(wrapTable("Recent Sales (session/store)", salesTable, "Sales are recorded in the data store after a successful FEFO commit."), BorderLayout.CENTER);
        panel.add(body, BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildAlertsSection() {
        JPanel panel = page();
        panel.add(sectionHeader("Alerts", "Expiry and low-stock alerts. Acknowledge alerts after action is taken."), BorderLayout.NORTH);
        JTable table = new JTable(alertsModel);
        UiTheme.styleTable(table);
        table.getColumnModel().getColumn(0).setCellRenderer(new UiTheme.StatusRenderer());
        panel.add(wrapTable("Active Alerts", table, "Alerts are refreshed from inventory state (expiry + low stock)."), BorderLayout.CENTER);

        JPanel actions = actionsBar();
        JButton ack = UiTheme.primaryButton("Acknowledge Selected");
        JButton refresh = UiTheme.ghostButton("Refresh Alerts");
        ack.addActionListener(e -> acknowledgeSelectedAlert(table));
        refresh.addActionListener(e -> { dataStore.refreshAlerts(); refreshAll(); setStatus("Alerts refreshed."); });
        actions.add(ack);
        actions.add(refresh);
        panel.add(actions, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel buildSuppliersSection() {
        JPanel panel = page();
        panel.add(sectionHeader("Suppliers", "Supplier reference data used for reorder planning and traceability."), BorderLayout.NORTH);
        JTable table = new JTable(suppliersModel);
        UiTheme.styleTable(table);
        panel.add(wrapTable("Suppliers", table, "Keep supplier contact and lead time up to date."), BorderLayout.CENTER);
        JPanel actions = actionsBar();
        JButton add = UiTheme.primaryButton("Add Supplier");
        add.addActionListener(e -> { if (requireAdmin()) { showAddSupplierDialog(); } });
        actions.add(add);
        panel.add(actions, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel buildUsersSection() {
        JPanel panel = page();
        panel.add(sectionHeader("Users", "User accounts and roles. Admin manages access; Cashier operates POS."), BorderLayout.NORTH);
        JTable table = new JTable(usersModel);
        UiTheme.styleTable(table);
        panel.add(wrapTable("Registered Users", table, "Demo: admin/admin123, cashier/cashier123. User creation is handled by AuthService/Main setup in this version."), BorderLayout.CENTER);

        JPanel actions = actionsBar();
        JButton audit = UiTheme.ghostButton("View Audit Log");
        audit.addActionListener(e -> showAuditLog());
        actions.add(audit);
        panel.add(actions, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel buildReportsSection() {
        JPanel panel = page();
        panel.add(sectionHeader("Reports", "Operational summary for stock, expiry, wastage risk, and sales activity."), BorderLayout.NORTH);

        reportArea.setEditable(false);
        reportArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        reportArea.setMargin(new Insets(10, 10, 10, 10));
        JPanel card = UiTheme.card();
        card.setLayout(new BorderLayout(8, 8));
        card.add(UiTheme.sectionTitle("Summary Report"), BorderLayout.NORTH);
        card.add(new JScrollPane(reportArea), BorderLayout.CENTER);
        panel.add(card, BorderLayout.CENTER);

        JPanel actions = actionsBar();
        JButton generate = UiTheme.primaryButton("Generate Report");
        JButton exportItems = UiTheme.ghostButton("Export Items CSV");
        JButton exportBatches = UiTheme.ghostButton("Export Batches CSV");
        generate.addActionListener(e -> generateReport());
        exportItems.addActionListener(e -> exportItemsCsv());
        exportBatches.addActionListener(e -> exportBatchesCsv());
        actions.add(generate);
        actions.add(exportItems);
        actions.add(exportBatches);
        panel.add(actions, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel buildImportExportSection() {
        JPanel panel = page();
        panel.add(sectionHeader("Import / Export", "CSV import/export. Import validates the full file and rejects on any error."), BorderLayout.NORTH);

        JPanel card = UiTheme.card();
        card.setLayout(new GridLayout(0, 1, 10, 10));
        card.add(UiTheme.muted("Exports use the current in-memory inventory. Batch import requires matching item barcodes."));

        JButton importBatches = UiTheme.primaryButton("Import Batches CSV...");
        JButton exportItems = UiTheme.ghostButton("Export Items CSV...");
        JButton exportBatches = UiTheme.ghostButton("Export Batches CSV...");
        importBatches.addActionListener(e -> { if (requireAdmin()) { importBatchesCsv(); } });
        exportItems.addActionListener(e -> exportItemsCsv());
        exportBatches.addActionListener(e -> exportBatchesCsv());

        JPanel row1 = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        row1.setOpaque(false);
        row1.add(importBatches);
        row1.add(exportBatches);
        row1.add(exportItems);
        card.add(row1);

        JLabel fmt = new JLabel("<html><b>Expected batch CSV columns:</b> batchNo,itemBarcode,mfg,exp,qty,location<br/>"
                + "<b>Item export columns:</b> name,category,barcode,mode,price,supplierId,minStock</html>");
        fmt.setFont(UiTheme.SMALL);
        fmt.setForeground(UiTheme.TEXT);
        card.add(fmt);

        panel.add(card, BorderLayout.NORTH);
        return panel;
    }

    // -------------------- Actions / dialogs --------------------

    private void handlePosSale() {
        String query = itemQueryField.getText().trim();
        String qtyStr = qtyField.getText().trim();
        if (query.isEmpty()) {
            setPosMessage("[ERROR] Please enter an Item ID or Barcode.", UiTheme.DANGER_FG);
            return;
        }

        double qty;
        try {
            qty = Double.parseDouble(qtyStr);
            if (qty <= 0) {
                setPosMessage("[ERROR] Quantity must be greater than 0.", UiTheme.DANGER_FG);
                return;
            }
        } catch (NumberFormatException ex) {
            setPosMessage("[ERROR] Quantity must be a valid number.", UiTheme.DANGER_FG);
            return;
        }

        Item item = inventory.findItem(query).orElseGet(() -> inventory.findByBarcode(query).orElse(null));
        if (item == null) {
            setPosMessage("[ERROR] Item not found: " + query, UiTheme.DANGER_FG);
            return;
        }

        try {
            // Expiry gate + FEFO deduction (uses existing Inventory/DataStore APIs).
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
                setPosMessage("[BLOCKED] Insufficient non-expired stock (Available: " + availableSafeQty + ").", UiTheme.DANGER_FG);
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
            double lineTotal = item.calculatePrice(qty);
            sale.addLine(new SaleLine(item.getItemId(), "FEFO", item.getName(), qty, lineTotal));
            sale.commit();
            dataStore.getSales().add(sale);
            dataStore.refreshAlerts();
            saveQuietly();

            setPosMessage("[SUCCESS] Sold " + qty + " of " + item.getName() + " (FEFO applied).", UiTheme.OK_FG);
            itemQueryField.setText("");
            qtyField.setText("");
            itemQueryField.requestFocusInWindow();
            refreshAll();
        } catch (Exception ex) {
            setPosMessage("[BLOCKED / ERROR] " + ex.getMessage(), UiTheme.DANGER_FG);
        }
    }

    private void showAddItemDialog() {
        JTextField name = new JTextField();
        JTextField category = new JTextField("General");
        JTextField barcode = new JTextField();
        JComboBox<PricingMode> mode = new JComboBox<>(PricingMode.values());
        JTextField price = new JTextField("0");
        JTextField minStock = new JTextField("0");
        JTextField supplierId = new JTextField();
        JComboBox<String> type = new JComboBox<>(new String[]{"Perishable", "Non-Perishable"});
        JTextField storage = new JTextField("Room");
        JTextField threshold = new JTextField("30");

        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        form.add(new JLabel("Type:")); form.add(type);
        form.add(new JLabel("Name*:")); form.add(name);
        form.add(new JLabel("Category:")); form.add(category);
        form.add(new JLabel("Barcode* (>=4 chars):")); form.add(barcode);
        form.add(new JLabel("Pricing Mode:")); form.add(mode);
        form.add(new JLabel("Unit Price*:")); form.add(price);
        form.add(new JLabel("Min Stock Level:")); form.add(minStock);
        form.add(new JLabel("Supplier ID:")); form.add(supplierId);
        form.add(new JLabel("Storage Temp (perishable):")); form.add(storage);
        form.add(new JLabel("Threshold Days (perishable):")); form.add(threshold);

        int res = JOptionPane.showConfirmDialog(this, form, "Add Item", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (res != JOptionPane.OK_OPTION) return;
        try {
            PricingMode pm = (PricingMode) mode.getSelectedItem();
            double p = Double.parseDouble(price.getText().trim());
            double ms = Double.parseDouble(minStock.getText().trim());
            String sid = supplierId.getText().trim().isEmpty() ? null : supplierId.getText().trim();
            Item item;
            if ("Perishable".equals(type.getSelectedItem())) {
                int th = Integer.parseInt(threshold.getText().trim());
                item = new PerishableItem(name.getText(), category.getText(), barcode.getText(), pm, p, sid, ms, storage.getText(), th);
            } else {
                item = new NonPerishableItem(name.getText(), category.getText(), barcode.getText(), pm, p, sid, ms);
            }
            inventory.addItem(item);
            saveQuietly();
            refreshAll();
            setStatus("Item added: " + item.getName());
        } catch (Exception ex) {
            UiTheme.showError(this, "Could not add item: " + ex.getMessage());
        }
    }

    private void removeSelectedItem(JTable table) {
        int row = table.getSelectedRow();
        if (row < 0) {
            UiTheme.showError(this, "Select an item row first.");
            return;
        }
        String itemId = String.valueOf(itemsModel.getValueAt(row, 0));
        String name = String.valueOf(itemsModel.getValueAt(row, 1));
        int confirm = JOptionPane.showConfirmDialog(this, "Remove item '" + name + "' and its batches?", "Confirm Remove", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;
        try {
            inventory.removeItem(itemId);
            dataStore.refreshAlerts();
            saveQuietly();
            refreshAll();
            setStatus("Removed item: " + name);
        } catch (Exception ex) {
            UiTheme.showError(this, "Could not remove item: " + ex.getMessage());
        }
    }

    private void showAddBatchDialog() {
        if (inventory.getItems().isEmpty()) {
            UiTheme.showError(this, "Add an item first before creating batches.");
            return;
        }
        JTextField batchNo = new JTextField();
        JTextField itemIdOrBarcode = new JTextField();
        JTextField mfg = new JTextField(LocalDate.now().minusDays(1).toString());
        JTextField exp = new JTextField(LocalDate.now().plusMonths(6).toString());
        JTextField qty = new JTextField("1");
        JTextField location = new JTextField("Shelf-A");

        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        form.add(new JLabel("Batch No*:")); form.add(batchNo);
        form.add(new JLabel("Item ID or Barcode*:")); form.add(itemIdOrBarcode);
        form.add(new JLabel("Mfg Date (YYYY-MM-DD)*:")); form.add(mfg);
        form.add(new JLabel("Exp Date (YYYY-MM-DD)*:")); form.add(exp);
        form.add(new JLabel("Quantity* (>0):")); form.add(qty);
        form.add(new JLabel("Location:")); form.add(location);

        int res = JOptionPane.showConfirmDialog(this, form, "Add Batch", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (res != JOptionPane.OK_OPTION) return;
        try {
            String key = itemIdOrBarcode.getText().trim();
            Item item = inventory.findItem(key).orElseGet(() -> inventory.findByBarcode(key).orElse(null));
            if (item == null) throw new IllegalArgumentException("Item not found for: " + key);
            Batch b = new Batch(batchNo.getText(), item.getItemId(),
                    LocalDate.parse(mfg.getText().trim()),
                    LocalDate.parse(exp.getText().trim()),
                    Double.parseDouble(qty.getText().trim()),
                    location.getText());
            inventory.addBatch(b);
            dataStore.refreshAlerts();
            saveQuietly();
            refreshAll();
            setStatus("Batch added: " + b.getBatchNo() + " for " + item.getName());
        } catch (Exception ex) {
            UiTheme.showError(this, "Could not add batch: " + ex.getMessage());
        }
    }

    private void showAddSupplierDialog() {
        JTextField name = new JTextField();
        JTextField phone = new JTextField();
        JTextField lead = new JTextField("3");
        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        form.add(new JLabel("Name*:")); form.add(name);
        form.add(new JLabel("Phone:")); form.add(phone);
        form.add(new JLabel("Lead Time (days):")); form.add(lead);
        int res = JOptionPane.showConfirmDialog(this, form, "Add Supplier", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (res != JOptionPane.OK_OPTION) return;
        try {
            Supplier s = new Supplier(name.getText(), phone.getText(), Integer.parseInt(lead.getText().trim()));
            dataStore.getSuppliers().add(s);
            saveQuietly();
            refreshAll();
            setStatus("Supplier added: " + s.getName());
        } catch (Exception ex) {
            UiTheme.showError(this, "Could not add supplier: " + ex.getMessage());
        }
    }

    private void acknowledgeSelectedAlert(JTable table) {
        int row = table.getSelectedRow();
        if (row < 0) {
            UiTheme.showError(this, "Select an alert row first.");
            return;
        }
        String reason = JOptionPane.showInputDialog(this, "Acknowledgement reason / action taken:", "Acknowledge Alert", JOptionPane.PLAIN_MESSAGE);
        if (reason == null) return; // cancelled
        if (reason.trim().isEmpty()) {
            UiTheme.showError(this, "A reason is required to acknowledge an alert.");
            return;
        }
        try {
            // Match by batchRef+item+message in current alert list order-safe enough for this UI.
            String batchRef = String.valueOf(alertsModel.getValueAt(row, 1));
            String itemName = String.valueOf(alertsModel.getValueAt(row, 2));
            String details = String.valueOf(alertsModel.getValueAt(row, 3));
            for (Alert a : dataStore.getAlerts()) {
                if (!a.isAck()
                        && String.valueOf(a.getBatchRef()).equals(batchRef)
                        && String.valueOf(a.getItemName()).equals(itemName)
                        && String.valueOf(a.getMessage()).equals(details)) {
                    a.acknowledge(reason.trim());
                    break;
                }
            }
            saveQuietly();
            refreshAll();
            setStatus("Alert acknowledged.");
        } catch (Exception ex) {
            UiTheme.showError(this, "Could not acknowledge alert: " + ex.getMessage());
        }
    }

    private void showAuditLog() {
        List<String> log = authService.getAuditLog();
        JTextArea area = new JTextArea(18, 60);
        area.setEditable(false);
        area.setFont(new Font("Monospaced", Font.PLAIN, 12));
        if (log.isEmpty()) {
            area.setText("(No audit entries yet)");
        } else {
            StringBuilder sb = new StringBuilder();
            for (String e : log) sb.append(e).append('\n');
            area.setText(sb.toString());
        }
        JOptionPane.showMessageDialog(this, new JScrollPane(area), "Audit Log", JOptionPane.INFORMATION_MESSAGE);
    }

    private void generateReport() {
        LocalDate today = LocalDate.now();
        StringBuilder sb = new StringBuilder();
        sb.append("=== Consumable & Expiration Tracking Engine Report ===\n");
        sb.append("Date: ").append(today).append('\n');
        sb.append("User: ").append(currentUser.getUsername()).append(" (").append(currentUser.getRole()).append(")\n\n");

        List<Batch> all = inventory.fefoSortAll();
        int near = 0, expired = 0;
        double totalUnits = 0;
        for (Batch b : all) {
            ExpiryStatus st = inventory.checkExpiry(b, today);
            if (st == ExpiryStatus.NEAR_EXPIRY) near++;
            if (st == ExpiryStatus.EXPIRED) expired++;
            totalUnits += b.getQty();
        }
        sb.append("Stock summary:\n");
        sb.append("  Items: ").append(inventory.getItems().size()).append('\n');
        sb.append("  Batches: ").append(all.size()).append('\n');
        sb.append("  Total qty on hand: ").append(round2(totalUnits)).append('\n');
        sb.append("  Near-expiry batches: ").append(near).append('\n');
        sb.append("  Expired batches: ").append(expired).append('\n');
        sb.append("  Low-stock items: ").append(inventory.lowStock().size()).append('\n');

        sb.append("\nLow-stock items:\n");
        for (Item i : inventory.lowStock()) {
            sb.append("  - ").append(i.getName()).append(" (").append(i.getBarcode()).append(") qty=")
                    .append(round2(inventory.totalQty(i.getItemId()))).append(" min=").append(i.getMinStockLevel()).append('\n');
        }
        if (inventory.lowStock().isEmpty()) sb.append("  (none)\n");

        sb.append("\nExpired / near-expiry batches (FEFO risk):\n");
        for (Batch b : all) {
            ExpiryStatus st = inventory.checkExpiry(b, today);
            if (st == ExpiryStatus.EXPIRED || st == ExpiryStatus.NEAR_EXPIRY) {
                String iname = inventory.findItem(b.getItemId()).map(Item::getName).orElse("Unknown");
                sb.append("  - [").append(st).append("] ").append(iname).append(" batch=").append(b.getBatchNo())
                        .append(" qty=").append(b.getQty()).append(" exp=").append(b.getExpDate()).append('\n');
            }
        }

        sb.append("\nSales summary:\n");
        sb.append("  Total sales recorded: ").append(dataStore.getSales().size()).append('\n');
        sb.append("  (Detailed line totals require SaleService integration; this view uses available DataStore sales.)\n");

        reportArea.setText(sb.toString());
        reportArea.setCaretPosition(0);
        setStatus("Report generated.");
    }

    private void exportItemsCsv() {
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new File("items_export.csv"));
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;
        try {
            CsvUtil.exportItems(chooser.getSelectedFile(), inventory);
            setStatus("Items exported to " + chooser.getSelectedFile().getName());
            UiTheme.showInfo(this, "Items exported successfully.");
        } catch (Exception ex) {
            UiTheme.showError(this, "Export failed: " + ex.getMessage());
        }
    }

    private void exportBatchesCsv() {
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new File("batches_export.csv"));
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;
        try {
            CsvUtil.exportBatches(chooser.getSelectedFile(), inventory);
            setStatus("Batches exported to " + chooser.getSelectedFile().getName());
            UiTheme.showInfo(this, "Batches exported successfully.");
        } catch (Exception ex) {
            UiTheme.showError(this, "Export failed: " + ex.getMessage());
        }
    }

    private void importBatchesCsv() {
        JFileChooser chooser = new JFileChooser();
        if (chooser.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) return;
        try {
            CsvUtil.importBatches(chooser.getSelectedFile(), inventory);
            dataStore.refreshAlerts();
            saveQuietly();
            refreshAll();
            setStatus("Batches imported from " + chooser.getSelectedFile().getName());
            UiTheme.showInfo(this, "Batches imported successfully (full-file validation passed).");
        } catch (Exception ex) {
            UiTheme.showError(this, "Import rejected: " + ex.getMessage());
        }
    }

    // -------------------- Refresh / helpers --------------------

    public void refreshAll() {
        LocalDate today = LocalDate.now();
        fefoModel.setRowCount(0);
        itemsModel.setRowCount(0);
        batchesModel.setRowCount(0);
        alertsModel.setRowCount(0);
        suppliersModel.setRowCount(0);
        usersModel.setRowCount(0);
        salesModel.setRowCount(0);

        List<Batch> sortedBatches = inventory.fefoSortAll();
        int nearCount = 0;
        int expiredCount = 0;

        for (Batch b : sortedBatches) {
            ExpiryStatus st = inventory.checkExpiry(b, today);
            if (st == ExpiryStatus.NEAR_EXPIRY) nearCount++;
            if (st == ExpiryStatus.EXPIRED) expiredCount++;
            String itemName = inventory.findItem(b.getItemId()).map(Item::getName).orElse("Unknown");

            fefoModel.addRow(new Object[]{
                    b.getItemId(), itemName, b.getBatchNo(), b.getQty(),
                    b.getMfgDate(), b.getExpDate(), formatStatusBadge(st)
            });
            batchesModel.addRow(new Object[]{
                    b.getBatchNo(), b.getItemId(), itemName, b.getQty(),
                    b.getMfgDate(), b.getExpDate(), b.getLocation(), formatStatusBadge(st)
            });
        }

        for (Item item : inventory.getItems()) {
            itemsModel.addRow(new Object[]{
                    item.getItemId(), item.getName(), item.getCategory(), item.getBarcode(),
                    item.getPricingMode(), item.getUnitPrice(), item.getMinStockLevel(),
                    item.getSupplierId() == null ? "" : item.getSupplierId()
            });
        }

        dataStore.refreshAlerts();
        for (Alert a : dataStore.getAlerts()) {
            alertsModel.addRow(new Object[]{
                    "[" + a.getLevel().name() + "]",
                    a.getBatchRef(),
                    a.getItemName(),
                    a.getMessage(),
                    a.isAck() ? "YES" : "NO"
            });
        }

        for (Supplier s : dataStore.getSuppliers()) {
            suppliersModel.addRow(new Object[]{
                    s.getSupplierId(), s.getName(), s.getPhone(), s.getLeadTimeDays()
            });
        }

        for (User u : authService.allUsers()) {
            usersModel.addRow(new Object[]{u.getUserId(), u.getUsername(), u.getRole()});
        }

        List<Sale> sales = dataStore.getSales();
        int start = Math.max(0, sales.size() - 20);
        for (int i = sales.size() - 1; i >= start; i--) {
            Sale s = sales.get(i);
            salesModel.addRow(new Object[]{s.getSaleId(), s.getDate(), s.getCashierId(), s.getLines().size()});
        }

        kpiBatches.setText(String.valueOf(sortedBatches.size()));
        kpiNear.setText(String.valueOf(nearCount));
        kpiExpired.setText(String.valueOf(expiredCount));
        kpiLowStock.setText(String.valueOf(inventory.lowStock().size()));
        kpiItems.setText(String.valueOf(inventory.getItems().size()));
        kpiAlerts.setText(String.valueOf(dataStore.getAlerts().size()));

        statusBar.setText("Last refresh: " + java.time.LocalTime.now().withNano(0) + " | Batches: " + sortedBatches.size() + " | Alerts: " + dataStore.getAlerts().size());
    }

    private void showSection(String key) {
        cardLayout.show(content, key);
        setStatus("Section: " + key + " (1 click from sidebar).");
        if ("POS".equals(key)) {
            SwingUtilities.invokeLater(itemQueryField::requestFocusInWindow);
        }
    }

    private void logout() {
        saveQuietly();
        new LoginFrame(authService, inventory, dataStore, dbFile).setVisible(true);
        dispose();
    }

    private void setPosMessage(String text, Color color) {
        posMessageLabel.setText(text);
        posMessageLabel.setForeground(color);
        setStatus(text);
    }

    private void setStatus(String text) {
        statusBar.setText(text);
    }

    private void saveQuietly() {
        try {
            if (dbFile != null) dataStore.save(dbFile);
        } catch (Exception ignored) {
            // Best-effort save; UI should not crash on persistence failure.
        }
    }

    private boolean isAdmin() {
        return currentUser.getRole() == Role.ADMIN;
    }

    private boolean requireAdmin() {
        if (!isAdmin()) {
            UiTheme.showError(this, "Admin role required for this action.");
            return false;
        }
        return true;
    }

    private static DefaultTableModel model(String... cols) {
        return new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    private JPanel page() {
        JPanel p = new JPanel(new BorderLayout(12, 12));
        p.setOpaque(false);
        return p;
    }

    private JPanel sectionHeader(String title, String subtitle) {
        JPanel p = new JPanel(new BorderLayout(4, 4));
        p.setOpaque(false);
        JLabel t = new JLabel(title);
        t.setFont(new Font("SansSerif", Font.BOLD, 22));
        t.setForeground(UiTheme.TEXT);
        JLabel s = UiTheme.muted(subtitle);
        p.add(t, BorderLayout.NORTH);
        p.add(s, BorderLayout.SOUTH);
        p.setBorder(new EmptyBorder(0, 2, 8, 2));
        return p;
    }

    private JPanel kpiCard(String title, JLabel value, Color bg) {
        JPanel card = new JPanel(new BorderLayout(4, 4));
        card.setBackground(bg);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UiTheme.BORDER),
                new EmptyBorder(12, 12, 12, 12)));
        JLabel t = new JLabel(title);
        t.setFont(UiTheme.SMALL);
        t.setForeground(UiTheme.MUTED);
        value.setFont(new Font("SansSerif", Font.BOLD, 24));
        value.setForeground(UiTheme.TEXT);
        card.add(t, BorderLayout.NORTH);
        card.add(value, BorderLayout.CENTER);
        return card;
    }

    private JPanel wrapTable(String title, JTable table, String hint) {
        JPanel card = UiTheme.card();
        card.setLayout(new BorderLayout(8, 8));
        JPanel head = new JPanel(new BorderLayout());
        head.setOpaque(false);
        head.add(UiTheme.sectionTitle(title), BorderLayout.NORTH);
        head.add(UiTheme.muted(hint), BorderLayout.SOUTH);
        card.add(head, BorderLayout.NORTH);
        card.add(new JScrollPane(table), BorderLayout.CENTER);
        return card;
    }

    private JPanel actionsBar() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        p.setOpaque(false);
        return p;
    }

    private JLabel label(String text) {
        JLabel l = new JLabel(text);
        l.setFont(UiTheme.BODY_BOLD);
        l.setForeground(UiTheme.TEXT);
        return l;
    }

    private String formatStatusBadge(ExpiryStatus st) {
        if (st == ExpiryStatus.EXPIRED) return "[EXPIRED]";
        if (st == ExpiryStatus.NEAR_EXPIRY) return "[NEAR EXPIRY]";
        return "[SAFE]";
    }

    private double round2(double v) {
        return Math.round(v * 100.0) / 100.0;
    }
}
