package view;

import controller.LoginController;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JSeparator;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagLayout;
import java.awt.RenderingHints;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;

public class LoginFrame extends JFrame {
    private static final Color BG_OUTER = new Color(243, 245, 248);
    private static final Color CARD_BG = Color.WHITE;
    private static final Color BORDER_GRAY = new Color(216, 222, 229);
    private static final Color PRIMARY_BLUE = new Color(24, 72, 108);
    private static final Color PRIMARY_BLUE_HOVER = new Color(17, 54, 82);
    private static final Color TEXT_DARK = new Color(33, 41, 52);
    private static final Color TEXT_MUTED = new Color(115, 125, 136);

    private final JTextField txtUsername = new JTextField();
    private final JPasswordField txtPassword = new JPasswordField();
    private final JButton btnMasuk = new JButton("Masuk");
    private final LoginController controller;

    public LoginFrame() {
        this.controller = new LoginController(this);

        setTitle("BENGKELIN - Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(980, 680);
        setMinimumSize(new Dimension(500, 480));
        setLocationRelativeTo(null);

        JPanel rootPanel = new JPanel(new GridBagLayout());
        rootPanel.setBackground(BG_OUTER);

        JPanel cardPanel = new JPanel();
        cardPanel.setLayout(new BoxLayout(cardPanel, BoxLayout.Y_AXIS));
        cardPanel.setBackground(CARD_BG);
        cardPanel.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(BORDER_GRAY, 1, true),
                new EmptyBorder(28, 28, 22, 28)
        ));
        cardPanel.setPreferredSize(new Dimension(350, 415));
        cardPanel.setMaximumSize(new Dimension(350, 415));

        JPanel logoBox = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                g2.setColor(PRIMARY_BLUE);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 10, 10));

                g2.setColor(Color.WHITE);
                g2.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                int cx = getWidth() / 2;
                int cy = getHeight() / 2;
                g2.drawOval(cx - 7, cy - 7, 14, 14);
                g2.drawOval(cx - 3, cy - 3, 6, 6);
                g2.drawLine(cx, cy - 10, cx, cy - 7);
                g2.drawLine(cx, cy + 7, cx, cy + 10);
                g2.drawLine(cx - 10, cy, cx - 7, cy);
                g2.drawLine(cx + 7, cy, cx + 10, cy);
                g2.dispose();
            }
        };
        logoBox.setPreferredSize(new Dimension(40, 40));
        logoBox.setMaximumSize(new Dimension(40, 40));
        logoBox.setOpaque(false);
        logoBox.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel lblBrand = new JLabel("BENGKELIN");
        lblBrand.setFont(new Font("SansSerif", Font.BOLD, 17));
        lblBrand.setForeground(PRIMARY_BLUE);
        lblBrand.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel lblSubtitle = new JLabel("Sistem Pelayanan Ban");
        lblSubtitle.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblSubtitle.setForeground(TEXT_MUTED);
        lblSubtitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel lblUsername = createLabel("Username");
        setupTextPlaceholder(txtUsername, "Masukkan username");

        JLabel lblPassword = createLabel("Password");
        setupPasswordPlaceholder(txtPassword, "Masukkan password");

        btnMasuk.setBackground(PRIMARY_BLUE);
        btnMasuk.setForeground(Color.WHITE);
        btnMasuk.setFont(new Font("SansSerif", Font.BOLD, 12));
        btnMasuk.setFocusPainted(false);
        btnMasuk.setBorderPainted(false);
        btnMasuk.setOpaque(true);
        btnMasuk.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnMasuk.setPreferredSize(new Dimension(294, 36));
        btnMasuk.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        btnMasuk.setAlignmentX(Component.CENTER_ALIGNMENT);

        btnMasuk.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (btnMasuk.isEnabled()) {
                    btnMasuk.setBackground(PRIMARY_BLUE_HOVER);
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                btnMasuk.setBackground(PRIMARY_BLUE);
            }
        });

        JSeparator separator = new JSeparator();
        separator.setForeground(new Color(236, 240, 244));
        separator.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));

        JLabel lblHint = new JLabel("Tekan Enter untuk masuk");
        lblHint.setFont(new Font("SansSerif", Font.PLAIN, 11));
        lblHint.setForeground(TEXT_MUTED);
        lblHint.setAlignmentX(Component.CENTER_ALIGNMENT);

        cardPanel.add(logoBox);
        cardPanel.add(Box.createVerticalStrut(10));
        cardPanel.add(lblBrand);
        cardPanel.add(Box.createVerticalStrut(3));
        cardPanel.add(lblSubtitle);
        cardPanel.add(Box.createVerticalStrut(18));

        cardPanel.add(lblUsername);
        cardPanel.add(Box.createVerticalStrut(5));
        cardPanel.add(txtUsername);
        cardPanel.add(Box.createVerticalStrut(12));

        cardPanel.add(lblPassword);
        cardPanel.add(Box.createVerticalStrut(5));
        cardPanel.add(txtPassword);
        cardPanel.add(Box.createVerticalStrut(16));

        cardPanel.add(btnMasuk);
        cardPanel.add(Box.createVerticalStrut(16));
        cardPanel.add(separator);
        cardPanel.add(Box.createVerticalStrut(10));
        cardPanel.add(lblHint);

        rootPanel.add(cardPanel);
        setContentPane(rootPanel);

        getRootPane().setDefaultButton(btnMasuk);
        txtUsername.addActionListener(e -> submitLogin());
        txtPassword.addActionListener(e -> submitLogin());
        btnMasuk.addActionListener(e -> submitLogin());
    }

    private JLabel createLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("SansSerif", Font.BOLD, 12));
        label.setForeground(TEXT_DARK);
        label.setAlignmentX(Component.CENTER_ALIGNMENT);
        label.setMaximumSize(new Dimension(Integer.MAX_VALUE, 18));
        return label;
    }

    private void applyBaseFieldStyle(JTextField field) {
        field.setFont(new Font("SansSerif", Font.PLAIN, 12));
        field.setPreferredSize(new Dimension(294, 34));
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        field.setAlignmentX(Component.CENTER_ALIGNMENT);
        field.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(BORDER_GRAY, 1, true),
                new EmptyBorder(6, 10, 6, 10)
        ));
    }

    private void setupTextPlaceholder(JTextField field, String placeholder) {
        applyBaseFieldStyle(field);
        field.setText(placeholder);
        field.setForeground(TEXT_MUTED);

        field.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                if (field.getText().equals(placeholder)) {
                    field.setText("");
                    field.setForeground(TEXT_DARK);
                }
            }

            @Override
            public void focusLost(FocusEvent e) {
                if (field.getText().trim().isEmpty()) {
                    field.setText(placeholder);
                    field.setForeground(TEXT_MUTED);
                }
            }
        });
    }

    private void setupPasswordPlaceholder(JPasswordField field, String placeholder) {
        applyBaseFieldStyle(field);
        field.setEchoChar((char) 0);
        field.setText(placeholder);
        field.setForeground(TEXT_MUTED);

        field.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                String current = new String(field.getPassword());
                if (current.equals(placeholder)) {
                    field.setText("");
                    field.setEchoChar('•');
                    field.setForeground(TEXT_DARK);
                }
            }

            @Override
            public void focusLost(FocusEvent e) {
                String current = new String(field.getPassword());
                if (current.isEmpty()) {
                    field.setEchoChar((char) 0);
                    field.setText(placeholder);
                    field.setForeground(TEXT_MUTED);
                }
            }
        });
    }

    private void submitLogin() {
        String userText = txtUsername.getText().trim();
        if (userText.equals("Masukkan username")) {
            userText = "";
        }

        String passText = new String(txtPassword.getPassword());
        if (passText.equals("Masukkan password")) {
            passText = "";
        }

        controller.login(userText, passText);
    }

    public void setLoading(boolean loading) {
        btnMasuk.setEnabled(!loading);
        txtUsername.setEnabled(!loading);
        txtPassword.setEnabled(!loading);
        btnMasuk.setText(loading ? "Memproses..." : "Masuk");
    }
}