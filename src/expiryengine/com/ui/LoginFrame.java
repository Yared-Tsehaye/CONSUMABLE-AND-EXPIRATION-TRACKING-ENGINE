package ui;

import com.expiryengine.domain.User;
import com.expiryengine.persistence.AuthService;
import com.expiryengine.persistence.DataStore;
import com.expiryengine.service.Inventory;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.io.File;
import java.util.Arrays;

/**
 * Member 5 (Tilahun Berga) - v2 enhanced login screen.
 * Keeps the same authentication flow; redesigns layout for clarity and NFR-01 usability.
 */
public class LoginFrame extends JFrame {
    private final AuthService authService;
    private final Inventory inventory;
    private final DataStore dataStore;
    private final File dbFile;

    private final JTextField usernameField = new JTextField(18);
    private final JPasswordField passwordField = new JPasswordField(18);
    private final JLabel messageLabel = new JLabel(" ");

    public LoginFrame(AuthService authService, Inventory inventory, DataStore dataStore, File dbFile) {
        this.authService = authService;
        this.inventory = inventory;
        this.dataStore = dataStore;
        this.dbFile = dbFile;

        setTitle("Consumable & Expiration Tracking Engine - Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(760, 420));
        setSize(820, 460);
        setLocationRelativeTo(null);
        initUI();
    }

    private void initUI() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UiTheme.BG);

        root.add(buildBrandPanel(), BorderLayout.WEST);
        root.add(buildFormPanel(), BorderLayout.CENTER);

        add(root);
    }

    private JPanel buildBrandPanel() {
        JPanel brand = new JPanel();
        brand.setPreferredSize(new Dimension(320, 0));
        brand.setBackground(UiTheme.NAVY);
        brand.setLayout(new BoxLayout(brand, BoxLayout.Y_AXIS));
        brand.setBorder(new EmptyBorder(40, 32, 40, 32));

        JLabel eyebrow = new JLabel("SECTION D / GROUP G2");
        eyebrow.setForeground(new Color(170, 190, 220));
        eyebrow.setFont(UiTheme.SMALL);
        eyebrow.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel title = new JLabel("<html>Consumable &amp;<br/>Expiration Tracking<br/>Engine</html>");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("SansSerif", Font.BOLD, 28));
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel subtitle = new JLabel("<html>Track batches by FEFO, block expired sales, and keep inventory decisions visible.</html>");
        subtitle.setForeground(new Color(205, 218, 235));
        subtitle.setFont(UiTheme.BODY);
        subtitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel hint = new JLabel("<html><b>Demo accounts</b><br/>admin / admin123<br/>cashier / cashier123</html>");
        hint.setForeground(new Color(225, 235, 245));
        hint.setFont(UiTheme.BODY);
        hint.setAlignmentX(Component.LEFT_ALIGNMENT);

        brand.add(eyebrow);
        brand.add(Box.createVerticalStrut(18));
        brand.add(title);
        brand.add(Box.createVerticalStrut(18));
        brand.add(subtitle);
        brand.add(Box.createVerticalGlue());
        brand.add(hint);
        return brand;
    }

    private JPanel buildFormPanel() {
        JPanel wrap = new JPanel(new GridBagLayout());
        wrap.setBackground(UiTheme.BG);

        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(UiTheme.CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UiTheme.BORDER),
                new EmptyBorder(28, 28, 24, 28)));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 6, 8, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;

        JLabel heading = new JLabel("Sign in");
        heading.setFont(new Font("SansSerif", Font.BOLD, 24));
        heading.setForeground(UiTheme.TEXT);
        card.add(heading, gbc);

        gbc.gridy++;
        JLabel sub = new JLabel("Use your assigned role account to continue.");
        sub.setFont(UiTheme.BODY);
        sub.setForeground(UiTheme.MUTED);
        card.add(sub, gbc);

        gbc.gridwidth = 1;
        gbc.gridy++;
        card.add(label("Username"), gbc);
        gbc.gridx = 1;
        styleField(usernameField);
        card.add(usernameField, gbc);

        gbc.gridx = 0;
        gbc.gridy++;
        card.add(label("Password"), gbc);
        gbc.gridx = 1;
        styleField(passwordField);
        card.add(passwordField, gbc);

        gbc.gridx = 0;
        gbc.gridy++;
        gbc.gridwidth = 2;
        JButton loginBtn = UiTheme.primaryButton("Login");
        loginBtn.setPreferredSize(new Dimension(140, 36));
        card.add(loginBtn, gbc);

        gbc.gridy++;
        messageLabel.setForeground(UiTheme.DANGER_FG);
        messageLabel.setFont(UiTheme.SMALL);
        card.add(messageLabel, gbc);

        gbc.gridy++;
        JLabel footer = new JLabel("Roles: Admin (full access)  |  Cashier (POS + alerts)");
        footer.setFont(UiTheme.SMALL);
        footer.setForeground(UiTheme.MUTED);
        card.add(footer, gbc);

        loginBtn.addActionListener(e -> handleLogin());
        getRootPane().setDefaultButton(loginBtn);

        wrap.add(card);
        return wrap;
    }

    private JLabel label(String text) {
        JLabel l = new JLabel(text);
        l.setFont(UiTheme.BODY_BOLD);
        l.setForeground(UiTheme.TEXT);
        return l;
    }

    private void styleField(JTextField field) {
        field.setFont(UiTheme.BODY);
        field.setMargin(new Insets(6, 8, 6, 8));
    }

    private void handleLogin() {
        String username = usernameField.getText().trim();
        char[] raw = passwordField.getPassword();
        String password = new String(raw);

        try {
            if (username.isEmpty() || password.isEmpty()) {
                messageLabel.setForeground(UiTheme.DANGER_FG);
                messageLabel.setText("[ERROR] Username and password are required.");
                return;
            }

            User user = authService.authenticate(username, password);
            if (user == null) {
                messageLabel.setForeground(UiTheme.DANGER_FG);
                messageLabel.setText("[ERROR] Invalid credentials. Try admin/admin123 or cashier/cashier123.");
                return;
            }

            saveQuietly();
            DashboardFrame dashboard = new DashboardFrame(user, authService, inventory, dataStore, dbFile);
            dashboard.setVisible(true);
            dispose();
        } catch (Exception ex) {
            messageLabel.setForeground(UiTheme.DANGER_FG);
            messageLabel.setText("[ERROR] Login failed: " + ex.getMessage());
        } finally {
            Arrays.fill(raw, '\0');
            passwordField.setText("");
        }
    }

    private void saveQuietly() {
        try {
            if (dbFile != null) dataStore.save(dbFile);
        } catch (Exception ignored) {
            // Best-effort save on successful login.
        }
    }
}
