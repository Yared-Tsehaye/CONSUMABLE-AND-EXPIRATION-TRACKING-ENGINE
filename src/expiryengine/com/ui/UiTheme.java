package ui;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import java.awt.*;

/**
 * Member 5 (Tilahun Berga) - Shared UI theme for the v2 enhanced Swing UI.
 * Centralizes colors, fonts, and small styling helpers for a consistent look.
 */
public final class UiTheme {
    // Brand / surface colors
    public static final Color NAVY = new Color(28, 45, 72);
    public static final Color NAVY_DARK = new Color(20, 33, 54);
    public static final Color ACCENT = new Color(46, 125, 210);
    public static final Color ACCENT_SOFT = new Color(225, 238, 252);
    public static final Color BG = new Color(245, 247, 250);
    public static final Color CARD = Color.WHITE;
    public static final Color BORDER = new Color(214, 220, 228);
    public static final Color TEXT = new Color(35, 40, 48);
    public static final Color MUTED = new Color(100, 110, 125);

    // Status colors (always paired with text labels)
    public static final Color DANGER_BG = new Color(255, 226, 226);
    public static final Color DANGER_FG = new Color(150, 30, 30);
    public static final Color WARN_BG = new Color(255, 244, 214);
    public static final Color WARN_FG = new Color(140, 85, 0);
    public static final Color OK_BG = new Color(223, 245, 226);
    public static final Color OK_FG = new Color(20, 110, 55);

    public static final Font TITLE = new Font("SansSerif", Font.BOLD, 20);
    public static final Font SUBTITLE = new Font("SansSerif", Font.PLAIN, 13);
    public static final Font H2 = new Font("SansSerif", Font.BOLD, 15);
    public static final Font BODY = new Font("SansSerif", Font.PLAIN, 13);
    public static final Font BODY_BOLD = new Font("SansSerif", Font.BOLD, 13);
    public static final Font SMALL = new Font("SansSerif", Font.PLAIN, 12);

    private UiTheme() {}

    public static void applyNimbusTweaks() {
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception ignored) {
            // Fall back to default LAF.
        }
        UIManager.put("control", BG);
        UIManager.put("text", TEXT);
        UIManager.put("nimbusBase", new Color(60, 90, 130));
        UIManager.put("nimbusBlueGrey", new Color(210, 218, 228));
        UIManager.put("nimbusSelectionBackground", ACCENT);
        UIManager.put("Table.showGrid", false);
        UIManager.put("Table.intercellSpacing", new Dimension(0, 1));
    }

    public static JPanel card() {
        JPanel p = new JPanel();
        p.setBackground(CARD);
        p.setBorder(cardBorder());
        return p;
    }

    public static Border cardBorder() {
        return BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                BorderFactory.createEmptyBorder(12, 14, 12, 14));
    }

    public static JButton primaryButton(String text) {
        JButton b = new JButton(text);
        b.setBackground(ACCENT);
        b.setForeground(Color.WHITE);
        b.setFont(BODY_BOLD);
        b.setFocusPainted(false);
        return b;
    }

    public static JButton ghostButton(String text) {
        JButton b = new JButton(text);
        b.setFont(BODY);
        b.setFocusPainted(false);
        return b;
    }

    public static JButton navButton(String text) {
        JButton b = new JButton(text);
        b.setHorizontalAlignment(SwingConstants.LEFT);
        b.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        b.setBackground(NAVY);
        b.setForeground(Color.WHITE);
        b.setFont(BODY_BOLD);
        b.setFocusPainted(false);
        b.setBorder(BorderFactory.createEmptyBorder(8, 14, 8, 10));
        return b;
    }

    public static void styleTable(JTable table) {
        table.setFont(BODY);
        table.setRowHeight(26);
        table.setFillsViewportHeight(true);
        table.setSelectionBackground(ACCENT_SOFT);
        table.setSelectionForeground(TEXT);
        table.setGridColor(new Color(230, 234, 238));
        table.setShowHorizontalLines(true);
        table.setShowVerticalLines(false);
        JTableHeader header = table.getTableHeader();
        header.setFont(BODY_BOLD);
        header.setBackground(new Color(240, 243, 247));
        header.setForeground(TEXT);
        header.setReorderingAllowed(false);
    }

    public static JLabel sectionTitle(String text) {
        JLabel l = new JLabel(text);
        l.setFont(H2);
        l.setForeground(TEXT);
        return l;
    }

    public static JLabel muted(String text) {
        JLabel l = new JLabel(text);
        l.setFont(SMALL);
        l.setForeground(MUTED);
        return l;
    }

    public static void showError(Component parent, String msg) {
        JOptionPane.showMessageDialog(parent, msg, "Validation / Error", JOptionPane.ERROR_MESSAGE);
    }

    public static void showInfo(Component parent, String msg) {
        JOptionPane.showMessageDialog(parent, msg, "Info", JOptionPane.INFORMATION_MESSAGE);
    }

    /** Color + text renderer so status is never conveyed by color alone. */
    public static class StatusRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                       boolean hasFocus, int row, int column) {
            Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            String text = value == null ? "" : value.toString();
            if (!isSelected) {
                if (containsAny(text, "EXPIRED", "BLOCKED", "ERROR")) {
                    c.setBackground(DANGER_BG);
                    c.setForeground(DANGER_FG);
                } else if (containsAny(text, "NEAR", "LOW", "WARN")) {
                    c.setBackground(WARN_BG);
                    c.setForeground(WARN_FG);
                } else if (containsAny(text, "SAFE", "OK", "SUCCESS", "ACTIVE")) {
                    c.setBackground(OK_BG);
                    c.setForeground(OK_FG);
                } else {
                    c.setBackground(Color.WHITE);
                    c.setForeground(TEXT);
                }
            }
            setFont(BODY_BOLD);
            return c;
        }

        private boolean containsAny(String text, String... needles) {
            for (String n : needles) {
                if (text.toUpperCase().contains(n)) return true;
            }
            return false;
        }
    }
}
