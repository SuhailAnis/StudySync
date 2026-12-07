package account;

import javax.swing.*;
import java.awt.*;
import studysync.Theme;
import studysync.Dashboard;

public class LoginPage extends JFrame {
    private JTextField emailField;
    private JPasswordField passwordField;
    private final AccountManager accountManager;

    public LoginPage(AccountManager accountManager) {
        this.accountManager = accountManager;
        setTitle("StudySync - Login");
        setSize(950, 650);
        setMinimumSize(new Dimension(820, 600));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new GridLayout(1, 2));

        JPanel branding = column(Theme.PRIMARY, 40);
        branding.add(Box.createVerticalGlue());
        JComponent cap = new JComponent() {
            protected void paintComponent(Graphics g) {
                Graphics2D p = (Graphics2D) g.create();
                p.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                p.setColor(Theme.LIGHT_SAGE);
                p.setStroke(new BasicStroke(3, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                p.drawPolygon(new int[]{3,34,65,34}, new int[]{21,6,21,36}, 4);
                p.drawPolyline(new int[]{15,15,34,53,53}, new int[]{27,42,50,42,27}, 5);
                p.drawLine(65,21,65,43);
                p.dispose();
            }
        };
        cap.setPreferredSize(new Dimension(72,60));
        cap.setMaximumSize(new Dimension(72,60));
        branding.add(cap);
        branding.add(Box.createVerticalStrut(15));
        branding.add(label("StudySync", new Font("Segoe UI", Font.BOLD,42), Theme.WHITE));
        branding.add(Box.createVerticalStrut(12));
        branding.add(label("Your smart learning companion.", Theme.BODY_FONT, Theme.LIGHT_SAGE));
        branding.add(Box.createVerticalStrut(25));
        JSeparator line = new JSeparator();
        line.setForeground(Theme.SAGE);
        line.setMaximumSize(new Dimension(280,2));
        branding.add(line);
        branding.add(Box.createVerticalStrut(25));
        for (String message : new String[]{"Plan smarter.", "Learn better.", "Achieve more."}) {
            branding.add(label(message, Theme.HEADING_FONT, Theme.WHITE));
            branding.add(Box.createVerticalStrut(10));
        }
        branding.add(Box.createVerticalGlue());

        JPanel form = column(Theme.BACKGROUND, 40);
        form.add(Box.createVerticalGlue());
        form.add(label("Welcome back!", Theme.TITLE_FONT, Theme.TEXT));
        form.add(Box.createVerticalStrut(8));
        form.add(label("Sign in to your StudySync account.", Theme.BODY_FONT, Theme.SECONDARY_TEXT));
        form.add(Box.createVerticalStrut(25));
        JLabel emailLabel = label("Email address", Theme.BODY_FONT, Theme.TEXT);
        emailField = new JTextField();
        emailLabel.setLabelFor(emailField);
        form.add(emailLabel);
        form.add(Box.createVerticalStrut(7));
        form.add(field(emailField));
        form.add(Box.createVerticalStrut(18));
        JLabel passwordLabel = label("Password", Theme.BODY_FONT, Theme.TEXT);
        passwordField = new JPasswordField();
        passwordLabel.setLabelFor(passwordField);
        form.add(passwordLabel);
        form.add(Box.createVerticalStrut(7));
        form.add(field(passwordField));
        form.add(Box.createVerticalStrut(8));
        JCheckBox showPassword = new JCheckBox("Show password");
        showPassword.setOpaque(false);
        showPassword.setForeground(Theme.TEXT);
        showPassword.setFont(Theme.BODY_FONT);
        char defaultEcho = passwordField.getEchoChar();
        showPassword.addActionListener(e -> passwordField.setEchoChar(showPassword.isSelected() ? (char)0 : defaultEcho));
        form.add(showPassword);
        form.add(Box.createVerticalStrut(18));
        JButton loginButton = roundedButton("Sign In", false);
        loginButton.addActionListener(e -> login());
        form.add(loginButton);
        form.add(Box.createVerticalStrut(20));
        form.add(label("Don't have an account?", Theme.BODY_FONT, Theme.SECONDARY_TEXT));
        form.add(Box.createVerticalStrut(8));
        JButton registerButton = roundedButton("Create Account", true);
        registerButton.addActionListener(e -> {
            RegisterPage registerPage = new RegisterPage(accountManager);
            registerPage.setVisible(true);
            dispose();
        });
        form.add(registerButton);
        form.add(Box.createVerticalGlue());
        for (Component c : branding.getComponents()) if (c instanceof JComponent) ((JComponent)c).setAlignmentX(Component.LEFT_ALIGNMENT);
        for (Component c : form.getComponents()) if (c instanceof JComponent) ((JComponent)c).setAlignmentX(Component.LEFT_ALIGNMENT);
        add(branding);
        add(form);
        getRootPane().setDefaultButton(loginButton);
    }

    private JPanel column(Color background, int padding) {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(background);
        panel.setBorder(BorderFactory.createEmptyBorder(padding,padding,padding,padding));
        return panel;
    }

    private JLabel label(String text, Font font, Color color) {
        JLabel label = new JLabel(text);
        label.setFont(font);
        label.setForeground(color);
        return label;
    }

    private JPanel field(JTextField input) {
        JPanel wrapper = new JPanel(new BorderLayout()) {
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D p = (Graphics2D)g.create();
                p.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                p.setColor(Theme.WHITE);
                p.fillRoundRect(0,0,getWidth()-1,getHeight()-1,14,14);
                p.setColor(input.hasFocus() ? Theme.ACCENT : Theme.BORDER);
                p.drawRoundRect(0,0,getWidth()-1,getHeight()-1,14,14);
                p.dispose();
            }
        };
        wrapper.setOpaque(false);
        wrapper.setBorder(BorderFactory.createEmptyBorder(6,12,6,12));
        wrapper.setPreferredSize(new Dimension(280,44));
        wrapper.setMaximumSize(new Dimension(Integer.MAX_VALUE,44));
        input.setFont(Theme.BODY_FONT);
        input.setForeground(Theme.TEXT);
        input.setOpaque(false);
        input.setBorder(BorderFactory.createEmptyBorder());
        input.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusGained(java.awt.event.FocusEvent e) { wrapper.repaint(); }
            public void focusLost(java.awt.event.FocusEvent e) { wrapper.repaint(); }
        });
        wrapper.add(input);
        return wrapper;
    }

    private JButton roundedButton(String text, boolean outlined) {
        JButton button = new JButton(text) {
            protected void paintComponent(Graphics g) {
                Graphics2D p = (Graphics2D)g.create();
                p.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                p.setColor(outlined ? (getModel().isRollover() ? Theme.LIGHT_SAGE : Theme.BACKGROUND) : (getModel().isRollover() ? Theme.HOVER : Theme.ACCENT));
                p.fillRoundRect(0,0,getWidth()-1,getHeight()-1,14,14);
                if (outlined || hasFocus()) {
                    p.setColor(outlined ? Theme.ACCENT : Theme.LIGHT_SAGE);
                    p.drawRoundRect(1,1,getWidth()-3,getHeight()-3,14,14);
                }
                p.dispose();
                super.paintComponent(g);
            }
        };
        button.setContentAreaFilled(false);
        button.setOpaque(false);
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setRolloverEnabled(true);
        button.setForeground(outlined ? Theme.ACCENT : Theme.WHITE);
        button.setFont(Theme.BUTTON_FONT);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setPreferredSize(new Dimension(280,44));
        button.setMaximumSize(new Dimension(Integer.MAX_VALUE,44));
        return button;
    }

    private void login() {
        String email = emailField.getText().trim();
        char[] passwordChars = passwordField.getPassword();
        String password = new String(passwordChars);
        try {
            if (email.isEmpty() || password.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please enter your email and password.", "Missing Information", JOptionPane.WARNING_MESSAGE);
                return;
            }
            Student student = accountManager.login(email, password);
            JOptionPane.showMessageDialog(this, "Welcome, " + student.getName() + "!");
            Dashboard dashboard = new Dashboard(student, accountManager);
            dashboard.setVisible(true);
            dispose();
        } catch (InvalidLoginException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Login Failed", JOptionPane.ERROR_MESSAGE);
            passwordField.setText("");
        } finally {
            java.util.Arrays.fill(passwordChars, '\0');
        }
    }
}
