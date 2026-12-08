package account;

import javax.swing.*;
import java.awt.*;
import studysync.Theme;
import java.io.IOException;

public class RegisterPage extends JFrame {
    private JTextField nameField, emailField;
    private JPasswordField passwordField, confirmPasswordField;
    private final AccountManager accountManager;
    private AccountRole selectedRole = AccountRole.STUDENT;
    private JPasswordField invitationField;
    private JPanel invitationPanel;
    private JButton registerButton;
    private JToggleButton studentRole, teacherRole;

    public RegisterPage(AccountManager accountManager) {
        this.accountManager = accountManager;
        setTitle("StudySync - Registration");
        setSize(1000, 850);
        setMinimumSize(new Dimension(820, 650));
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
        branding.add(label("Start your learning journey.", Theme.BODY_FONT, Theme.LIGHT_SAGE));
        branding.add(Box.createVerticalStrut(25));
        JSeparator line = new JSeparator();
        line.setForeground(Theme.SAGE);
        line.setMaximumSize(new Dimension(280,2));
        branding.add(line);
        branding.add(Box.createVerticalStrut(25));
        for (String message : new String[]{"Organise your studies.", "Track your progress.", "Achieve your goals."}) {
            branding.add(label(message, Theme.HEADING_FONT, Theme.WHITE));
            branding.add(Box.createVerticalStrut(10));
        }
        branding.add(Box.createVerticalGlue());

        JPanel form = column(Theme.BACKGROUND, 30);
        form.add(Box.createVerticalGlue());
        form.add(label("Create Account", Theme.TITLE_FONT, Theme.TEXT));
        form.add(Box.createVerticalStrut(8));
        form.add(label("Join StudySync today.", Theme.BODY_FONT, Theme.SECONDARY_TEXT));
        form.add(Box.createVerticalStrut(18));
        JPanel roles = new JPanel(new GridLayout(1, 2, 12, 0));
        roles.setOpaque(false);
        roles.setMaximumSize(new Dimension(Integer.MAX_VALUE, 76));
        roles.setPreferredSize(new Dimension(360, 76));
        studentRole = roleButton("Student", "Learn &amp; achieve");
        teacherRole = roleButton("Teacher", "Teach &amp; manage");
        ButtonGroup group = new ButtonGroup();
        group.add(studentRole);
        group.add(teacherRole);
        studentRole.setSelected(true);
        studentRole.addActionListener(e -> selectRole(AccountRole.STUDENT));
        teacherRole.addActionListener(e -> selectRole(AccountRole.TEACHER));
        roles.add(studentRole);
        roles.add(teacherRole);
        form.add(roles);
        form.add(Box.createVerticalStrut(16));
        nameField = new JTextField();
        emailField = new JTextField();
        passwordField = new JPasswordField();
        confirmPasswordField = new JPasswordField();
        addField(form, "Full name", nameField);
        addField(form, "Email address", emailField);
        addField(form, "Password", passwordField);
        addField(form, "Confirm password", confirmPasswordField);
        invitationField = new JPasswordField();
        invitationPanel = column(Theme.BACKGROUND, 0);
        addField(invitationPanel, "Teacher invitation code", invitationField);
        invitationPanel.add(label("Required for teacher registration.", Theme.BODY_FONT, Theme.SECONDARY_TEXT));
        invitationPanel.add(Box.createVerticalStrut(10));
        invitationPanel.setVisible(false);
        form.add(invitationPanel);
        JCheckBox showPassword = new JCheckBox("Show passwords");
        showPassword.setOpaque(false);
        showPassword.setForeground(Theme.TEXT);
        showPassword.setFont(Theme.BODY_FONT);
        char defaultEcho = passwordField.getEchoChar();
        showPassword.addActionListener(e -> {
            char echo = showPassword.isSelected() ? (char)0 : defaultEcho;
            passwordField.setEchoChar(echo);
            confirmPasswordField.setEchoChar(echo);
        });
        form.add(showPassword);
        form.add(Box.createVerticalStrut(12));
        registerButton = roundedButton("Create Student Account", false);
        registerButton.addActionListener(e -> register());
        form.add(registerButton);
        form.add(Box.createVerticalStrut(14));
        form.add(label("Already have an account?", Theme.BODY_FONT, Theme.SECONDARY_TEXT));
        form.add(Box.createVerticalStrut(8));
        JButton backButton = roundedButton("Back to Login", true);
        backButton.addActionListener(e -> openLogin());
        form.add(backButton);
        form.add(Box.createVerticalGlue());
        for (Component c : branding.getComponents()) if (c instanceof JComponent) ((JComponent)c).setAlignmentX(Component.LEFT_ALIGNMENT);
        for (Component c : form.getComponents()) if (c instanceof JComponent) ((JComponent)c).setAlignmentX(Component.LEFT_ALIGNMENT);
        add(branding);
        JScrollPane scroll = new JScrollPane(form);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        add(scroll);
        getRootPane().setDefaultButton(registerButton);
    }

    private JToggleButton roleButton(String title, String subtitle) {
        JToggleButton button = new JToggleButton("<html><center><b>" + title + "</b><br>" + subtitle + "</center></html>") {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D p = (Graphics2D) g.create();
                p.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                p.setColor(isSelected() ? Theme.LIGHT_SAGE : Theme.WHITE);
                p.fillRoundRect(1, 1, getWidth()-3, getHeight()-3, 16, 16);
                p.setColor(isSelected() ? Theme.ACCENT : Theme.BORDER);
                p.setStroke(new BasicStroke(isSelected() ? 2f : 1f));
                p.drawRoundRect(1, 1, getWidth()-3, getHeight()-3, 16, 16);
                p.dispose();
                super.paintComponent(g);
            }
        };
        button.setContentAreaFilled(false);
        button.setOpaque(false);
        button.setBorderPainted(false);
        button.setFont(Theme.BODY_FONT);
        button.setForeground(Theme.TEXT);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.getAccessibleContext().setAccessibleName(title);
        return button;
    }

    private void selectRole(AccountRole role) {
        selectedRole = role;
        boolean teacher = role == AccountRole.TEACHER;
        invitationPanel.setVisible(teacher);
        if (!teacher) invitationField.setText("");
        registerButton.setText(teacher ? "Create Teacher Account" : "Create Student Account");
        studentRole.repaint();
        teacherRole.repaint();
        invitationPanel.getParent().revalidate();
        invitationPanel.getParent().repaint();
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

    private void addField(JPanel panel, String text, JTextField input) {
        JLabel caption = label(text, Theme.BODY_FONT, Theme.TEXT);
        caption.setLabelFor(input);
        panel.add(caption);
        panel.add(Box.createVerticalStrut(6));
        panel.add(field(input));
        panel.add(Box.createVerticalStrut(10));
    }

    private void register() {
        String name = nameField.getText().trim();
        String email = emailField.getText().trim();
        char[] passwordChars = passwordField.getPassword();
        char[] confirmChars = confirmPasswordField.getPassword();
        String password = new String(passwordChars);
        String confirmPassword = new String(confirmChars);
        try {
            if (name.isEmpty() || email.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {
                throw new IllegalArgumentException("Please complete all fields.");
            }
            if (!password.equals(confirmPassword)) {
                throw new IllegalArgumentException("Passwords do not match.");
            }
            Account account;
            if (selectedRole == AccountRole.TEACHER) {
                char[] code = invitationField.getPassword();
                try {
                    account = accountManager.registerTeacher(name, email, password, new String(code));
                } finally {
                    java.util.Arrays.fill(code, '\0');
                    invitationField.setText("");
                }
            } else {
                account = accountManager.register(name, email, password);
            }
            JOptionPane.showMessageDialog(this, "Account created successfully!\nYour " + (selectedRole == AccountRole.TEACHER ? "Teacher" : "Student") + " ID: " + account.getAccountId(), "Registration Successful", JOptionPane.INFORMATION_MESSAGE);
            openLogin();
        } catch (IllegalArgumentException | IllegalStateException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Registration Failed", JOptionPane.ERROR_MESSAGE);
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Unable to save account.", "System Error", JOptionPane.ERROR_MESSAGE);
        } finally {
            java.util.Arrays.fill(passwordChars, '\0');
            java.util.Arrays.fill(confirmChars, '\0');
        }
    }

    private void openLogin() {
        LoginPage loginPage = new LoginPage(accountManager);
        loginPage.setVisible(true);
        dispose();
    }
}
