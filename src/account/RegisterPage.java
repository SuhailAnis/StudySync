
package account;

import javax.swing.*;
import java.awt.*;
import java.io.IOException;
import studysync.Theme;

public class RegisterPage extends JFrame {

    private JTextField nameField;
    private JTextField emailField;
    private JPasswordField passwordField;
    private JPasswordField confirmPasswordField;

    private AccountManager accountManager;

    public RegisterPage(AccountManager accountManager) {

        this.accountManager = accountManager;

        setTitle("StudySync - Registration");
        setSize(950, 720);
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
            "Start your learning journey."
        );

        slogan.setFont(Theme.BODY_FONT);
        slogan.setForeground(Theme.WHITE);

        brandingPanel.add(Box.createVerticalGlue());
        brandingPanel.add(logo);
        brandingPanel.add(Box.createVerticalStrut(20));
        brandingPanel.add(slogan);
        brandingPanel.add(Box.createVerticalStrut(30));

        String[] messages = {
            "Organise your studies.",
            "Track your progress.",
            "Achieve your goals."
        };

        for (String message : messages) {

            JLabel label = new JLabel(message);
            label.setFont(Theme.HEADING_FONT);
            label.setForeground(Theme.WHITE);

            brandingPanel.add(label);
            brandingPanel.add(Box.createVerticalStrut(10));
        }

        brandingPanel.add(Box.createVerticalGlue());

        // Right registration panel
        JPanel registerPanel = new JPanel();

        registerPanel.setBackground(Theme.WHITE);
        registerPanel.setLayout(
            new BoxLayout(registerPanel, BoxLayout.Y_AXIS)
        );

        registerPanel.setBorder(
            BorderFactory.createEmptyBorder(30, 45, 30, 45)
        );

        JLabel title = new JLabel("Create Account");
        title.setFont(Theme.TITLE_FONT);
        title.setForeground(Theme.TEXT);

        JLabel subtitle = new JLabel(
            "Join StudySync today."
        );

        subtitle.setFont(Theme.BODY_FONT);
        subtitle.setForeground(Theme.SECONDARY_TEXT);

        registerPanel.add(title);
        registerPanel.add(Box.createVerticalStrut(10));
        registerPanel.add(subtitle);
        registerPanel.add(Box.createVerticalStrut(20));

        // Full name
        nameField = new JTextField();

        addField(registerPanel, "Full name", nameField);

        // Email
        emailField = new JTextField();

        addField(registerPanel, "Email address", emailField);

        // Password
        passwordField = new JPasswordField();

        addField(registerPanel, "Password", passwordField);

        // Confirm password
        confirmPasswordField = new JPasswordField();

        addField(
            registerPanel,
            "Confirm password",
            confirmPasswordField
        );

        // Show passwords
        JCheckBox showPassword =
            new JCheckBox("Show passwords");

        showPassword.setBackground(Theme.WHITE);
        showPassword.setFont(Theme.BODY_FONT);

        char defaultEcho = passwordField.getEchoChar();

        showPassword.addActionListener(e -> {

            char echo = showPassword.isSelected()
                        ? (char) 0 : defaultEcho;

            passwordField.setEchoChar(echo);
            confirmPasswordField.setEchoChar(echo);
        });

        registerPanel.add(showPassword);
        registerPanel.add(Box.createVerticalStrut(15));

        // Create account button
        JButton registerButton =
            Theme.createButton("Create Account");

        registerButton.setMaximumSize(
            new Dimension(Integer.MAX_VALUE, 42)
        );

        registerButton.addActionListener(e -> register());

        registerPanel.add(registerButton);
        registerPanel.add(Box.createVerticalStrut(15));

        // Back to login
        JLabel loginLabel = new JLabel(
            "Already have an account?"
        );

        loginLabel.setFont(Theme.BODY_FONT);

        registerPanel.add(loginLabel);
        registerPanel.add(Box.createVerticalStrut(8));

        JButton backButton =
            Theme.createButton("Back to Login");

        backButton.setBackground(Theme.PRIMARY);

        backButton.setMaximumSize(
            new Dimension(Integer.MAX_VALUE, 42)
        );

        backButton.addActionListener(e -> openLogin());

        registerPanel.add(backButton);

        // Align components
        for (Component component :
                registerPanel.getComponents()) {

            if (component instanceof JComponent) {

                ((JComponent) component)
                    .setAlignmentX(Component.LEFT_ALIGNMENT);
            }
        }

        add(brandingPanel);
        add(registerPanel);

        getRootPane().setDefaultButton(registerButton);
    }

    // Reusable input field design
    private void addField(JPanel panel, String text,
                          JTextField field) {

        JLabel label = new JLabel(text);
        label.setFont(Theme.BODY_FONT);
        label.setForeground(Theme.TEXT);

        field.setFont(Theme.BODY_FONT);

        field.setMaximumSize(
            new Dimension(Integer.MAX_VALUE, 38)
        );

        panel.add(label);
        panel.add(Box.createVerticalStrut(6));
        panel.add(field);
        panel.add(Box.createVerticalStrut(12));
    }

    // Handle registration
    private void register() {

        String name = nameField.getText().trim();
        String email = emailField.getText().trim();

        char[] passwordChars = passwordField.getPassword();
        char[] confirmChars =
            confirmPasswordField.getPassword();

        String password = new String(passwordChars);
        String confirmPassword = new String(confirmChars);

        try {

            if (name.isEmpty() || email.isEmpty()
                    || password.isEmpty()
                    || confirmPassword.isEmpty()) {

                throw new IllegalArgumentException(
                    "Please complete all fields."
                );
            }

            if (!password.equals(confirmPassword)) {

                throw new IllegalArgumentException(
                    "Passwords do not match."
                );
            }

            Student student = accountManager.register(
                name, email, password
            );

            JOptionPane.showMessageDialog(
                this,
                "Account created successfully!\n"
                + "Your Student ID: "
                + student.getStudentId(),
                "Registration Successful",
                JOptionPane.INFORMATION_MESSAGE
            );

            openLogin();

        } catch (IllegalArgumentException |
                 IllegalStateException e) {

            JOptionPane.showMessageDialog(
                this,
                e.getMessage(),
                "Registration Failed",
                JOptionPane.ERROR_MESSAGE
            );

        } catch (IOException e) {

            JOptionPane.showMessageDialog(
                this,
                "Unable to save student account.",
                "System Error",
                JOptionPane.ERROR_MESSAGE
            );

        } finally {

            java.util.Arrays.fill(passwordChars, '\0');
            java.util.Arrays.fill(confirmChars, '\0');
        }
    }

    // Return to login page
    private void openLogin() {

        LoginPage loginPage =
            new LoginPage(accountManager);

        loginPage.setVisible(true);

        dispose();
    }
}
