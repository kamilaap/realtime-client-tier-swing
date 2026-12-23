package view;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.plaf.basic.BasicButtonUI;

import net.miginfocom.swing.MigLayout;

public class LoginPanel extends JPanel {
    private static final Color BRAND = new Color(5, 15, 40);
    private static final Color BLUE = new Color(37, 99, 235);
    private static final Color PAGE = new Color(8, 22, 55);
    private static final Color PANEL = new Color(12, 32, 70);
    private static final Color FIELD = new Color(9, 27, 61);
    private static final Color BORDER = new Color(65, 113, 180, 150);
    private static final Color INK = new Color(235, 243, 255);
    private static final Color MUTED = new Color(167, 190, 222);
    private static final Color CYAN = new Color(35, 190, 205);

    private final JTextField emailField = new PlaceholderTextField("Masukkan email Anda");
    private final JPasswordField passwordField = new PlaceholderPasswordField("Masukkan kata sandi");
    private final JButton loginButton = new JButton("Masuk");
    private final JLabel statusLabel = new JLabel(" ");

    public LoginPanel() {
        setLayout(new MigLayout("fill, insets 0", "[310:36%:440][grow]", "[grow]"));
        setBackground(PAGE);
        add(createBrandPanel(), "grow");
        add(createFormPanel(), "grow");
    }

    private JPanel createBrandPanel() {
        JPanel panel = new JPanel(new MigLayout("fill, insets 48", "[grow]", "[pref!][grow][pref!]"));
        panel.setBackground(BRAND);

        JLabel brand = new JLabel("BOOGOR");
        brand.setForeground(Color.WHITE);
        brand.setFont(new Font("Segoe UI", Font.BOLD, 26));

        JLabel subtitle = new JLabel("MANAJEMEN GOR");
        subtitle.setForeground(MUTED);
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 10));

        JPanel brandMark = new JPanel(new MigLayout("insets 0, gap 0", "[grow]", "[]2[]"));
        brandMark.setOpaque(false);
        brandMark.add(brand, "wrap");
        brandMark.add(subtitle);
        panel.add(brandMark, "wrap");

        JPanel message = new JPanel(new MigLayout("insets 0, gap 0", "[grow]", "[]12[]"));
        message.setOpaque(false);
        JLabel headline = new JLabel("<html>Kelola GOR<br> dalam satu tempat.</html>");
        headline.setForeground(Color.WHITE);
        headline.setFont(new Font("Segoe UI", Font.BOLD, 29));
        JLabel description = new JLabel("<html>Pantau booking, pembayaran, dan kondisi<br>lapangan dari satu dashboard.</html>");
        description.setForeground(MUTED);
        description.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        message.add(headline, "wrap");
        message.add(description);
        panel.add(message, "growy, pushy, wrap");

        JPanel footer = new JPanel(new MigLayout("insets 0, gap 0", "[grow]", "[]5[]"));
        footer.setOpaque(false);
        JLabel venue = new JLabel("GOR Arena Utama");
        venue.setForeground(INK);
        venue.setFont(new Font("Segoe UI", Font.BOLD, 12));
        JLabel location = new JLabel("Bandung · Admin desktop");
        location.setForeground(MUTED);
        location.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        footer.add(venue, "wrap");
        footer.add(location);
        panel.add(footer, "bottom, wrap");

        return panel;
    }

    private JPanel createFormPanel() {
        JPanel page = new JPanel(new MigLayout("fill, insets 32", "[grow][320:370:420][grow]", "[grow][pref!][grow]"));
        page.setBackground(PAGE);

        JPanel card = new JPanel(new MigLayout("fillx, insets 30", "[grow]", "[]8[]18[]6[]12[]6[]14[]8[]18[]"));
        card.setBackground(PANEL);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER),
                new EmptyBorder(0, 0, 0, 0)));

        JLabel title = new JLabel("Masuk ke BOOGOR");
        title.setForeground(INK);
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        JLabel description = new JLabel("<html>Gunakan akun administrator untuk mengakses<br>dashboard.</html>");
        description.setForeground(MUTED);
        description.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        JLabel emailLabel = fieldLabel("Email");
        JLabel passwordLabel = fieldLabel("Kata sandi");
        styleField(emailField);
        styleField(passwordField);

        loginButton.setUI(new BasicButtonUI());
        loginButton.setBackground(BLUE);
        loginButton.setForeground(Color.WHITE);
        loginButton.setFont(new Font("Segoe UI", Font.BOLD, 13));
        loginButton.setFocusPainted(false);
        loginButton.setBorder(BorderFactory.createEmptyBorder(11, 12, 11, 12));
        loginButton.setOpaque(true);
        loginButton.setContentAreaFilled(true);
        loginButton.setBorderPainted(false);

        statusLabel.setForeground(new Color(255, 120, 120));
        statusLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        statusLabel.setHorizontalAlignment(SwingConstants.LEFT);

        card.add(title, "wrap");
        card.add(description, "wrap");
        card.add(emailLabel, "wrap");
        card.add(emailField, "growx, h 42!, wrap");
        card.add(passwordLabel, "wrap");
        card.add(passwordField, "growx, h 42!, wrap");
        card.add(statusLabel, "growx, h 18!, wrap");
        card.add(loginButton, "growx, h 42!");

        page.add(card, "cell 1 1, growx, w 100%");
        return page;
    }

    private JLabel fieldLabel(String text) {
        JLabel label = new JLabel(text);
        label.setForeground(INK);
        label.setFont(new Font("Segoe UI", Font.BOLD, 12));
        return label;
    }

    private void styleField(JTextField field) {
        field.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        field.setForeground(INK);
        field.setCaretColor(INK);
        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER),
                new EmptyBorder(0, 11, 0, 11)));
        field.setBackground(FIELD);
    }

    public String getEmail() {
        return emailField.getText().trim();
    }

    public String getPassword() {
        return new String(passwordField.getPassword());
    }

    public JButton getLoginButton() {
        return loginButton;
    }

    public void setSubmitting(boolean submitting) {
        loginButton.setEnabled(!submitting);
        emailField.setEnabled(!submitting);
        passwordField.setEnabled(!submitting);
        loginButton.setText(submitting ? "Memproses..." : "Masuk");
    }

    public void showMessage(String message, boolean error) {
        statusLabel.setForeground(error ? new Color(255, 120, 120) : CYAN);
        statusLabel.setText(message == null || message.isBlank() ? " " : message);
    }

    public void clearCredentials() {
        emailField.setText("");
        passwordField.setText("");
        showMessage(" ", false);
    }

    private static class PlaceholderTextField extends JTextField {
        private final String placeholder;

        PlaceholderTextField(String placeholder) {
            this.placeholder = placeholder;
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            if (getText().isEmpty()) {
                paintPlaceholder(graphics, placeholder);
            }
        }
    }

    private static class PlaceholderPasswordField extends JPasswordField {
        private final String placeholder;

        PlaceholderPasswordField(String placeholder) {
            this.placeholder = placeholder;
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            if (getPassword().length == 0) {
                paintPlaceholder(graphics, placeholder);
            }
        }
    }

    private static void paintPlaceholder(Graphics graphics, String text) {
        Graphics2D copy = (Graphics2D) graphics.create();
        copy.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        copy.setColor(MUTED);
        copy.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        copy.drawString(text, 12, 25);
        copy.dispose();
    }
}