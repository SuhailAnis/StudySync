
package account;

import javax.swing.*;
import java.awt.*;
import studysync.Theme;
import studysync.Dashboard;

public class LoginPage extends JFrame {

    private JTextField emailField;
    private JPasswordField passwordField;
    private AccountManager accountManager;

    public LoginPage(AccountManager accountManager) {

        this.accountManager = accountManager;

        setTitle("StudySync - Login");
        setSize(950, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new GridLayout(1, 2));

        // Left branding panel
        JPanel brandingPanel = new JPanel();
        brandingPanel.setBackground(Theme.PRIMARY);
        brandingPanel.setLayout(
            new BoxLayout(brandingPanel, BoxLayout.Y_AXIS)
        );

        brandingPanel.setBorder(
            BorderFactory.createEmptyBorder(40, 40, 40, 40)
        );

        JLabel logo = new JLabel("StudySync");
        logo.setFont(new Font("Segoe UI", Font.BOLD, 42));
        logo.setForeground(Theme.WHITE);

        JLabel slogan = new JLabel(
            "Your smart learning companion."
        );

        slogan.setFont(Theme.BODY_FONT);
        slogan.setForeground(Theme.WHITE);

        brandingPanel.add(Box.createVerticalGlue());
        brandingPanel.add(logo);
        brandingPanel.add(Box.createVerticalStrut(20));
        brandingPanel.add(slogan);
        brandingPanel.add(Box.createVerticalStrut(30));

        String[] messages = {
            "Plan smarter.",
            "Learn better.",
            "Achieve more."
        };

        for (String message : messages) {

            JLabel label = new JLabel(message);
            label.setFont(Theme.HEADING_FONT);
            label.setForeground(Theme.WHITE);

            brandingPanel.add(label);
            brandingPanel.add(Box.createVerticalStrut(10));
        }

        brandingPanel.add(Box.createVerticalGlue());

        // Right login panel
        JPanel loginPanel = new JPanel();
        loginPanel.setBackground(Theme.WHITE);
        loginPanel.setLayout(
            new BoxLayout(loginPanel, BoxLayout.Y_AXIS)
        );

        loginPanel.setBorder(
            BorderFactory.createEmptyBorder(45, 45, 45, 45)
        );

        JLabel title = new JLabel("Welcome back!");
        title.setFont(Theme.TITLE_FONT);
        title.setForeground(Theme.TEXT);

        JLabel subtitle = new JLabel(
            "Sign in to your StudySync account."
        );

        subtitle.setFont(Theme.BODY_FONT);
        subtitle.setForeground(Theme.SECONDARY_TEXT);

        JLabel emailLabel = new JLabel("Email address");
        emailLabel.setFont(Theme.BODY_FONT);

        emailField = new JTextField();
        emailField.setFont(Theme.BODY_FONT);
        emailField.setMaximumSize(
            new Dimension(Integer.MAX_VALUE, 40)
        );

        JLabel passwordLabel = new JLabel("Password");
        passwordLabel.setFont(Theme.BODY_FONT);

        passwordField = new JPasswordField();
        passwordField.setFont(Theme.BODY_FONT);
        passwordField.setMaximumSize(
            new Dimension(Integer.MAX_VALUE, 40)
        );

        // Show password checkbox
        JCheckBox showPassword =
            new JCheckBox("Show password");

        showPassword.setBackground(Theme.WHITE);
        showPassword.setFont(Theme.BODY_FONT);

        char defaultEcho = passwordField.getEchoChar();

        showPassword.addActionListener(e -> {

            if (showPassword.isSelected()) {
                passwordField.setEchoChar((char) 0);
            } else {
                passwordField.setEchoChar(defaultEcho);
            }
        });

        // Login button
        JButton loginButton = Theme.createButton("Sign In");

        loginButton.setMaximumSize(
            new Dimension(Integer.MAX_VALUE, 42)
        );

        loginButton.addActionListener(e -> login());

        // Registration button
        JButton registerButton =
            Theme.createButton("Create Account");

        registerButton.setMaximumSize(
            new Dimension(Integer.MAX_VALUE, 42)
        );

        registerButton.setBackground(Theme.PRIMARY);

        registerButton.addActionListener(e -> {
            RegisterPage registerPage = 
            new RegisterPage(accountManager);
            
            registerPage.setVisible(true); 
            dispose();
        });

        // Add components to login panel
        loginPanel.add(title);
        loginPanel.add(Box.createVerticalStrut(10));
        loginPanel.add(subtitle);
        loginPanel.add(Box.createVerticalStrut(30));

        loginPanel.add(emailLabel);
        loginPanel.add(Box.createVerticalStrut(8));
        loginPanel.add(emailField);
        loginPanel.add(Box.createVerticalStrut(20));

        loginPanel.add(passwordLabel);
        loginPanel.add(Box.createVerticalStrut(8));
        loginPanel.add(passwordField);
        loginPanel.add(Box.createVerticalStrut(10));

        loginPanel.add(showPassword);
        loginPanel.add(Box.createVerticalStrut(20));

        loginPanel.add(loginButton);
        loginPanel.add(Box.createVerticalStrut(20));

        JLabel registerLabel = new JLabel(
            "Don't have an account?"
        );

        registerLabel.setFont(Theme.BODY_FONT);

        loginPanel.add(registerLabel);
        loginPanel.add(Box.createVerticalStrut(10));
        loginPanel.add(registerButton);

        // Align components
        for (Component component :
                loginPanel.getComponents()) {

            if (component instanceof JComponent) {

                ((JComponent) component)
                    .setAlignmentX(Component.LEFT_ALIGNMENT);
            }
        }

        add(brandingPanel);
        add(loginPanel);

        // Allow Enter key to submit login
        getRootPane().setDefaultButton(loginButton);
    }

    // Handle login
    private void login() {

        String email = emailField.getText().trim();

        char[] passwordChars = passwordField.getPassword();
        String password = new String(passwordChars);

        try {

            if (email.isEmpty() || password.isEmpty()) {

                JOptionPane.showMessageDialog(
                    this,
                    "Please enter your email and password.",
                    "Missing Information",
                    JOptionPane.WARNING_MESSAGE
                );

                return;
            }

            Student student =
                accountManager.login(email, password);

            JOptionPane.showMessageDialog(
                this,
                "Welcome, " + student.getName() + "!"
            );

            Dashboard dashboard = new Dashboard(student, accountManager);
            dashboard.setVisible(true);

            dispose();

        } catch (InvalidLoginException e) {

            JOptionPane.showMessageDialog(
                this,
                e.getMessage(),
                "Login Failed",
                JOptionPane.ERROR_MESSAGE
            );

            passwordField.setText("");

        } finally {

            java.util.Arrays.fill(passwordChars, '\0');
        }
    }
}
