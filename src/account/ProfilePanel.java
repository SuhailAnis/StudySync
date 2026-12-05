
package account;

import javax.swing.*;
import java.awt.*;
import java.io.IOException;
import studysync.Theme;

public class ProfilePanel extends JPanel {

    private Student student;
    private AccountManager accountManager;

    private JTextField nameField;
    private JTextField emailField;
    private JLabel studentName;

    public ProfilePanel(Student student,
                        AccountManager accountManager) {

        this.student = student;
        this.accountManager = accountManager;

        setLayout(new BorderLayout(20, 20));
        setBackground(Theme.BACKGROUND);

        setBorder(
            BorderFactory.createEmptyBorder(30, 30, 30, 30)
        );

        // Page heading
        JPanel header = new JPanel();
        header.setLayout(
            new BoxLayout(header, BoxLayout.Y_AXIS)
        );
        header.setOpaque(false);

        JLabel title = new JLabel("My Profile");
        title.setFont(Theme.TITLE_FONT);
        title.setForeground(Theme.TEXT);

        JLabel subtitle = new JLabel(
            "Manage your personal information."
        );

        subtitle.setFont(Theme.BODY_FONT);
        subtitle.setForeground(Theme.SECONDARY_TEXT);

        header.add(title);
        header.add(Box.createVerticalStrut(8));
        header.add(subtitle);

        // Profile card
        JPanel profileCard = new JPanel();

        profileCard.setBackground(Theme.WHITE);
        profileCard.setLayout(
            new BoxLayout(profileCard, BoxLayout.Y_AXIS)
        );

        profileCard.setBorder(
            BorderFactory.createEmptyBorder(30, 30, 30, 30)
        );

        studentName = new JLabel(student.getName());
        studentName.setFont(Theme.HEADING_FONT);
        studentName.setForeground(Theme.ACCENT);

        profileCard.add(studentName);
        profileCard.add(Box.createVerticalStrut(20));

        // Student ID - cannot be edited
        JTextField idField = new JTextField(
            student.getStudentId()
        );

        idField.setEditable(false);
        idField.setBackground(Theme.BACKGROUND);

        addField(profileCard, "Student ID", idField);

        // Full name
        nameField = new JTextField(student.getName());

        addField(profileCard, "Full name", nameField);

        // Email address
        emailField = new JTextField(student.getEmail());

        addField(profileCard, "Email address", emailField);

        // Save button
        JButton saveButton =
            Theme.createButton("Save Changes");

        saveButton.addActionListener(e -> saveProfile());

        profileCard.add(saveButton);
        profileCard.add(Box.createVerticalGlue());

        // Align components
        for (Component component :
                profileCard.getComponents()) {

            if (component instanceof JComponent) {

                ((JComponent) component)
                    .setAlignmentX(Component.LEFT_ALIGNMENT);
            }
        }

        add(header, BorderLayout.NORTH);
        add(profileCard, BorderLayout.CENTER);
    }

    // Reusable input field
    private void addField(JPanel panel, String text,
                          JTextField field) {

        JLabel label = new JLabel(text);

        label.setFont(Theme.BODY_FONT);
        label.setForeground(Theme.TEXT);

        field.setFont(Theme.BODY_FONT);

        field.setMaximumSize(
            new Dimension(500, 40)
        );

        panel.add(label);
        panel.add(Box.createVerticalStrut(8));
        panel.add(field);
        panel.add(Box.createVerticalStrut(20));
    }

    // Save updated profile
    private void saveProfile() {

        try {

            accountManager.updateProfile(
                student,
                nameField.getText(),
                emailField.getText()
            );

            studentName.setText(student.getName());

            nameField.setText(student.getName());
            emailField.setText(student.getEmail());

            JOptionPane.showMessageDialog(
                this,
                "Profile updated successfully!",
                "Success",
                JOptionPane.INFORMATION_MESSAGE
            );

        } catch (IllegalArgumentException e) {

            JOptionPane.showMessageDialog(
                this,
                e.getMessage(),
                "Invalid Information",
                JOptionPane.ERROR_MESSAGE
            );

        } catch (IOException e) {

            JOptionPane.showMessageDialog(
                this,
                "Unable to save profile changes.",
                "System Error",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }
}
