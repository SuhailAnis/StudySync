
package account;

import javax.swing.*;
import java.awt.*;
import studysync.Theme;
import studysync.Dashboard;
import studysync.TeacherDashboard;

public class LoginPage extends JFrame {

    private JTextField emailField;
    private JPasswordField passwordField;

    private final AccountManager accountManager;

    private AccountRole selectedRole = AccountRole.STUDENT;

    private JButton studentButton;
    private JButton teacherButton;
    private JButton loginButton;

    public LoginPage(AccountManager accountManager) {

        this.accountManager = accountManager;

        setTitle("StudySync - Login");
        setSize(1000, 760);
        setMinimumSize(new Dimension(850, 720));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new GridLayout(1, 2));

        // Branding panel
        JPanel branding = column(Theme.PRIMARY, 40);

        branding.add(Box.createVerticalGlue());

        JComponent cap = new JComponent() {

            @Override
            protected void paintComponent(Graphics g) {

                Graphics2D p = (Graphics2D) g.create();

                p.setRenderingHint(
                        RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);

                p.setColor(Theme.LIGHT_SAGE);

                p.setStroke(new BasicStroke(
                        3,
                        BasicStroke.CAP_ROUND,
                        BasicStroke.JOIN_ROUND));

                p.drawPolygon(
                        new int[]{3, 34, 65, 34},
                        new int[]{21, 6, 21, 36}, 4);

                p.drawPolyline(
                        new int[]{15, 15, 34, 53, 53},
                        new int[]{27, 42, 50, 42, 27}, 5);

                p.drawLine(65, 21, 65, 43);

                p.dispose();
            }
        };

        cap.setPreferredSize(new Dimension(72, 60));
        cap.setMaximumSize(new Dimension(72, 60));

        branding.add(cap);
        branding.add(Box.createVerticalStrut(15));

        branding.add(label(
                "StudySync",
                new Font("Segoe UI", Font.BOLD, 42),
                Theme.WHITE));

        branding.add(Box.createVerticalStrut(12));

        branding.add(label(
                "Your smart learning companion.",
                Theme.BODY_FONT,
                Theme.LIGHT_SAGE));

        branding.add(Box.createVerticalStrut(25));

        JSeparator line = new JSeparator();

        line.setForeground(Theme.SAGE);
        line.setMaximumSize(new Dimension(280, 2));

        branding.add(line);
        branding.add(Box.createVerticalStrut(25));

        String[] messages = {
                "Plan smarter.",
                "Learn better.",
                "Achieve more."
        };

        for (String message : messages) {

            branding.add(label(
                    message,
                    Theme.HEADING_FONT,
                    Theme.WHITE));

            branding.add(Box.createVerticalStrut(10));
        }

        branding.add(Box.createVerticalGlue());

        // Login form
        JPanel form = column(Theme.BACKGROUND, 40);

        form.add(Box.createVerticalGlue());

        form.add(label(
                "Welcome back!",
                Theme.TITLE_FONT,
                Theme.TEXT));

        form.add(Box.createVerticalStrut(8));

        form.add(label(
                "Sign in to your StudySync account.",
                Theme.BODY_FONT,
                Theme.SECONDARY_TEXT));

        form.add(Box.createVerticalStrut(22));

        // Account type selection
        form.add(label(
                "Choose your account type",
                Theme.BODY_FONT,
                Theme.TEXT));

        form.add(Box.createVerticalStrut(10));

        JPanel rolePanel = new JPanel(
                new GridLayout(1, 2, 12, 0));

        rolePanel.setOpaque(false);

        rolePanel.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 105));

        rolePanel.setPreferredSize(
                new Dimension(360, 105));

        studentButton = createRoleButton(
                "Student",
                "Learn & achieve",
                AccountRole.STUDENT);

        teacherButton = createRoleButton(
                "Teacher",
                "Teach & manage",
                AccountRole.TEACHER);

        rolePanel.add(studentButton);
        rolePanel.add(teacherButton);

        form.add(rolePanel);
        form.add(Box.createVerticalStrut(20));

        // Email
        JLabel emailLabel = label(
                "Email address",
                Theme.BODY_FONT,
                Theme.TEXT);

        emailField = new JTextField();

        emailLabel.setLabelFor(emailField);

        form.add(emailLabel);
        form.add(Box.createVerticalStrut(7));
        form.add(field(emailField));
        form.add(Box.createVerticalStrut(16));

        // Password
        JLabel passwordLabel = label(
                "Password",
                Theme.BODY_FONT,
                Theme.TEXT);

        passwordField = new JPasswordField();

        passwordLabel.setLabelFor(passwordField);

        form.add(passwordLabel);
        form.add(Box.createVerticalStrut(7));
        form.add(field(passwordField));
        form.add(Box.createVerticalStrut(8));

        JCheckBox showPassword =
                new JCheckBox("Show password");

        showPassword.setOpaque(false);
        showPassword.setForeground(Theme.TEXT);
        showPassword.setFont(Theme.BODY_FONT);

        char defaultEcho = passwordField.getEchoChar();

        showPassword.addActionListener(e ->
                passwordField.setEchoChar(
                        showPassword.isSelected()
                                ? (char) 0
                                : defaultEcho));

        form.add(showPassword);
        form.add(Box.createVerticalStrut(18));

        // Login button
        loginButton = roundedButton(
                "Sign In as Student", false);

        loginButton.addActionListener(e -> login());

        form.add(loginButton);
        form.add(Box.createVerticalStrut(20));

        form.add(label(
                "Don't have an account?",
                Theme.BODY_FONT,
                Theme.SECONDARY_TEXT));

        form.add(Box.createVerticalStrut(8));

        JButton registerButton =
                roundedButton("Create Account", true);

        registerButton.addActionListener(e -> {

            RegisterPage registerPage =
                    new RegisterPage(accountManager);

            registerPage.setVisible(true);

            dispose();
        });

        form.add(registerButton);
        form.add(Box.createVerticalGlue());

        // Align components
        for (Component c : branding.getComponents()) {

            if (c instanceof JComponent) {

                ((JComponent) c).setAlignmentX(
                        Component.LEFT_ALIGNMENT);
            }
        }

        for (Component c : form.getComponents()) {

            if (c instanceof JComponent) {

                ((JComponent) c).setAlignmentX(
                        Component.LEFT_ALIGNMENT);
            }
        }

        add(branding);
        add(form);

        getRootPane().setDefaultButton(loginButton);

        updateRoleSelection();
    }

    // ==========================================
    // ACCOUNT ROLE CARDS
    // ==========================================

    private JButton createRoleButton(
            String title,
            String subtitle,
            AccountRole role) {

        JButton button = new JButton() {

            @Override
            protected void paintComponent(Graphics g) {

                Graphics2D p = (Graphics2D) g.create();

                p.setRenderingHint(
                        RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);

                boolean selected = selectedRole == role;

                p.setColor(selected
                        ? Theme.LIGHT_SAGE
                        : Theme.WHITE);

                p.fillRoundRect(
                        1, 1,
                        getWidth() - 3,
                        getHeight() - 3,
                        16, 16);

                p.setColor(selected
                        ? Theme.ACCENT
                        : Theme.BORDER);

                p.setStroke(new BasicStroke(
                        selected ? 2f : 1f));

                p.drawRoundRect(
                        1, 1,
                        getWidth() - 3,
                        getHeight() - 3,
                        16, 16);

                // Draw role icon
                p.setColor(Theme.ACCENT);
                p.setStroke(new BasicStroke(2f));

                int x = getWidth() / 2 - 14;
                int y = 12;

                if (role == AccountRole.STUDENT) {

                    p.drawPolygon(
                            new int[]{
                                    x, x + 14,
                                    x + 28, x + 14},
                            new int[]{
                                    y + 8, y,
                                    y + 8, y + 16},
                            4);

                    p.drawPolyline(
                            new int[]{
                                    x + 5, x + 5,
                                    x + 14, x + 23,
                                    x + 23},
                            new int[]{
                                    y + 11, y + 19,
                                    y + 23, y + 19,
                                    y + 11},
                            5);

                } else {

                    p.drawRoundRect(
                            x, y, 28, 19, 4, 4);

                    p.drawLine(
                            x + 14, y + 19,
                            x + 14, y + 26);

                    p.drawLine(
                            x + 6, y + 26,
                            x + 22, y + 26);

                    p.drawLine(
                            x + 5, y + 14,
                            x + 11, y + 8);

                    p.drawLine(
                            x + 11, y + 8,
                            x + 17, y + 12);

                    p.drawLine(
                            x + 17, y + 12,
                            x + 23, y + 5);
                }

                // Role title
                p.setFont(new Font(
                        "Segoe UI", Font.BOLD, 16));

                p.setColor(Theme.TEXT);

                FontMetrics fm = p.getFontMetrics();

                p.drawString(
                        title,
                        (getWidth()
                                - fm.stringWidth(title)) / 2,
                        57);

                // Role subtitle
                p.setFont(new Font(
                        "Segoe UI", Font.PLAIN, 12));

                p.setColor(Theme.SECONDARY_TEXT);

                fm = p.getFontMetrics();

                p.drawString(
                        subtitle,
                        (getWidth()
                                - fm.stringWidth(subtitle)) / 2,
                        77);

                // Selected indicator
                if (selected) {

                    p.setColor(Theme.ACCENT);

                    p.fillOval(
                            getWidth() - 22,
                            8, 14, 14);

                    p.setColor(Theme.WHITE);

                    p.drawLine(
                            getWidth() - 19, 15,
                            getWidth() - 16, 18);

                    p.drawLine(
                            getWidth() - 16, 18,
                            getWidth() - 11, 12);
                }

                // Keyboard focus indicator
                if (hasFocus()) {

                    p.setColor(Theme.ACCENT);

                    p.drawRoundRect(
                            5, 5,
                            getWidth() - 11,
                            getHeight() - 11,
                            12, 12);
                }

                p.dispose();
            }
        };

        button.setContentAreaFilled(false);
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setOpaque(false);

        button.setCursor(
                Cursor.getPredefinedCursor(
                        Cursor.HAND_CURSOR));

        button.getAccessibleContext()
                .setAccessibleName(title);

        button.addActionListener(e -> {

            selectedRole = role;

            updateRoleSelection();
        });

        return button;
    }

    private void updateRoleSelection() {

        studentButton.repaint();
        teacherButton.repaint();

        loginButton.setText(
                selectedRole == AccountRole.STUDENT
                        ? "Sign In as Student"
                        : "Sign In as Teacher");
    }

    // ==========================================
    // LOGIN AUTHENTICATION
    // ==========================================

    private void login() {

        String email = emailField.getText().trim();

        char[] passwordChars =
                passwordField.getPassword();

        String password = new String(passwordChars);

        try {

            if (email.isEmpty() || password.isEmpty()) {

                JOptionPane.showMessageDialog(
                        this,
                        "Please enter your email and password.",
                        "Missing Information",
                        JOptionPane.WARNING_MESSAGE);

                return;
            }

            Account account = accountManager.loginAccount(
                    email,
                    password,
                    selectedRole);

            // Open the correct dashboard
            if (account instanceof Student student) {

                Dashboard dashboard =
                        new Dashboard(
                                student,
                                accountManager);

                dashboard.setVisible(true);

            } else if (account instanceof Teacher teacher) {

                TeacherDashboard dashboard =
                        new TeacherDashboard(
                                teacher,
                                accountManager);

                dashboard.setVisible(true);

            } else {

                throw new InvalidLoginException(
                        "Unsupported account type.");
            }

            dispose();

        } catch (InvalidLoginException e) {

            JOptionPane.showMessageDialog(
                    this,
                    e.getMessage(),
                    "Login Failed",
                    JOptionPane.ERROR_MESSAGE);

            passwordField.setText("");

        } finally {

            java.util.Arrays.fill(
                    passwordChars, '\0');
        }
    }

    // ==========================================
    // REUSABLE GUI COMPONENTS
    // ==========================================

    private JPanel column(Color background, int padding) {

        JPanel panel = new JPanel();

        panel.setLayout(
                new BoxLayout(panel, BoxLayout.Y_AXIS));

        panel.setBackground(background);

        panel.setBorder(
                BorderFactory.createEmptyBorder(
                        padding, padding,
                        padding, padding));

        return panel;
    }

    private JLabel label(
            String text, Font font, Color color) {

        JLabel label = new JLabel(text);

        label.setFont(font);
        label.setForeground(color);

        return label;
    }

    private JPanel field(JTextField input) {

        JPanel wrapper = new JPanel(new BorderLayout()) {

            @Override
            protected void paintComponent(Graphics g) {

                super.paintComponent(g);

                Graphics2D p = (Graphics2D) g.create();

                p.setRenderingHint(
                        RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);

                p.setColor(Theme.WHITE);

                p.fillRoundRect(
                        0, 0,
                        getWidth() - 1,
                        getHeight() - 1,
                        14, 14);

                p.setColor(input.hasFocus()
                        ? Theme.ACCENT
                        : Theme.BORDER);

                p.drawRoundRect(
                        0, 0,
                        getWidth() - 1,
                        getHeight() - 1,
                        14, 14);

                p.dispose();
            }
        };

        wrapper.setOpaque(false);

        wrapper.setBorder(
                BorderFactory.createEmptyBorder(
                        6, 12, 6, 12));

        wrapper.setPreferredSize(
                new Dimension(280, 44));

        wrapper.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 44));

        input.setFont(Theme.BODY_FONT);
        input.setForeground(Theme.TEXT);
        input.setOpaque(false);

        input.setBorder(
                BorderFactory.createEmptyBorder());

        input.addFocusListener(
                new java.awt.event.FocusAdapter() {

                    @Override
                    public void focusGained(
                            java.awt.event.FocusEvent e) {

                        wrapper.repaint();
                    }

                    @Override
                    public void focusLost(
                            java.awt.event.FocusEvent e) {

                        wrapper.repaint();
                    }
                });

        wrapper.add(input);

        return wrapper;
    }

    private JButton roundedButton(
            String text, boolean outlined) {

        JButton button = new JButton(text) {

            @Override
            protected void paintComponent(Graphics g) {

                Graphics2D p = (Graphics2D) g.create();

                p.setRenderingHint(
                        RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);

                p.setColor(outlined
                        ? (getModel().isRollover()
                            ? Theme.LIGHT_SAGE
                            : Theme.BACKGROUND)
                        : (getModel().isRollover()
                            ? Theme.HOVER
                            : Theme.ACCENT));

                p.fillRoundRect(
                        0, 0,
                        getWidth() - 1,
                        getHeight() - 1,
                        14, 14);

                if (outlined || hasFocus()) {

                    p.setColor(outlined
                            ? Theme.ACCENT
                            : Theme.LIGHT_SAGE);

                    p.drawRoundRect(
                            1, 1,
                            getWidth() - 3,
                            getHeight() - 3,
                            14, 14);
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

        button.setForeground(outlined
                ? Theme.ACCENT
                : Theme.WHITE);

        button.setFont(Theme.BUTTON_FONT);

        button.setCursor(
                Cursor.getPredefinedCursor(
                        Cursor.HAND_CURSOR));

        button.setPreferredSize(
                new Dimension(280, 44));

        button.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 44));

        return button;
    }
}
