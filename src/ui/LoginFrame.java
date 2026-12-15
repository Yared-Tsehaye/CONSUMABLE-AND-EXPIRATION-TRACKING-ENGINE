package ui;

import com.expiryengine.domain.User;
import com.expiryengine.persistence.AuthService;
import com.expiryengine.persistence.DataStore;
import com.expiryengine.service.Inventory;

import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.util.Arrays;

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
        setSize(430, 270);
        setLocationRelativeTo(null);
        initUI();
    }

    private void initUI() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel title = new JLabel("Expiration & Inventory System", SwingConstants.CENTER);
        title.setFont(new Font("SansSerif", Font.BOLD, 17));
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        panel.add(title, gbc);

        gbc.gridwidth = 1;
        gbc.gridx = 0; gbc.gridy = 1;
        panel.add(new JLabel("Username:"), gbc);
        gbc.gridx = 1;
        panel.add(usernameField, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        panel.add(new JLabel("Password:"), gbc);
        gbc.gridx = 1;
        panel.add(passwordField, gbc);

        JButton loginBtn = new JButton("Login");
        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 2;
        panel.add(loginBtn, gbc);

        messageLabel.setForeground(new Color(180, 0, 0));
        gbc.gridx = 0; gbc.gridy = 4; gbc.gridwidth = 2;
        panel.add(messageLabel, gbc);

        loginBtn.addActionListener(e -> handleLogin());
        getRootPane().setDefaultButton(loginBtn);
        add(panel);
    }

    private void handleLogin() {
        String username = usernameField.getText().trim();
        char[] raw = passwordField.getPassword();
        String password = new String(raw);

        try {
            if (username.isEmpty() || password.isEmpty()) {
                messageLabel.setText("[ERROR] Username and password are required.");
                return;
            }

            User user = authService.authenticate(username, password);
            if (user == null) {
                messageLabel.setText("[ERROR] Invalid credentials. Try admin/admin123 or cashier/cashier123.");
                return;
            }

            saveQuietly();
            DashboardFrame dashboard = new DashboardFrame(user, authService, inventory, dataStore, dbFile);
            dashboard.setVisible(true);
            dispose();
        } catch (Exception ex) {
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
        }
    }
}