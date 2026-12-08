package account;

import javax.swing.*;
import java.awt.*;
import java.io.IOException;
import studysync.Theme;

public class ProfilePanel extends JPanel {
    private final Student student;
    private final AccountManager accountManager;
    private final JTextField nameField;
    private final JTextField emailField;
    private final JLabel studentName = new JLabel();
    private final JLabel studentEmail = new JLabel();
    private final JLabel avatar = new JLabel("", SwingConstants.CENTER) {
        @Override protected void paintComponent(Graphics g) {
            Graphics2D a = (Graphics2D) g.create();
            a.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            a.setColor(Theme.LIGHT_SAGE);
            a.fillOval(0, 0, getWidth(), getHeight());
            a.dispose();
            super.paintComponent(g);
        }
    };

    public ProfilePanel(Student student, AccountManager accountManager) {
        this.student = student;
        this.accountManager = accountManager;
        setLayout(new BorderLayout(20, 20));
        setBackground(Theme.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));

        JPanel header = verticalPanel();
        header.add(label("My Profile", Theme.TITLE_FONT, Theme.TEXT));
        header.add(Box.createVerticalStrut(8));
        header.add(label("Manage your account and personal information.", Theme.BODY_FONT, Theme.SECONDARY_TEXT));
        add(header, BorderLayout.NORTH);

        JPanel content = verticalPanel();
        JPanel identity = card();
        identity.setLayout(new BorderLayout(20, 0));
        avatar.setPreferredSize(new Dimension(80, 80));
        avatar.setFont(new Font("Segoe UI", Font.BOLD, 28));
        avatar.setForeground(Theme.ACCENT);
        JPanel avatarHolder = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        avatarHolder.setOpaque(false);
        avatarHolder.add(avatar);
        identity.add(avatarHolder, BorderLayout.WEST);
        JPanel details = verticalPanel();
        studentName.setFont(Theme.HEADING_FONT);
        studentName.setForeground(Theme.TEXT);
        studentEmail.setFont(Theme.BODY_FONT);
        studentEmail.setForeground(Theme.SECONDARY_TEXT);
        details.add(studentName);
        details.add(Box.createVerticalStrut(6));
        details.add(studentEmail);
        details.add(Box.createVerticalStrut(8));
        details.add(label("STUDENT  |  " + student.getStudentId(), Theme.BUTTON_FONT, Theme.ACCENT));
        identity.add(details, BorderLayout.CENTER);
        identity.setMaximumSize(new Dimension(Integer.MAX_VALUE, 150));
        content.add(identity);
        content.add(Box.createVerticalStrut(20));

        JPanel form = card();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.add(label("Personal Information", Theme.HEADING_FONT, Theme.TEXT));
        form.add(Box.createVerticalStrut(8));
        form.add(label("Keep your account details up to date.", Theme.BODY_FONT, Theme.SECONDARY_TEXT));
        form.add(Box.createVerticalStrut(22));
        JTextField idField = new JTextField(student.getStudentId());
        idField.setEditable(false);
        addField(form, "Student ID (read only)", idField);
        nameField = new JTextField(student.getName());
        addField(form, "Full name", nameField);
        emailField = new JTextField(student.getEmail());
        addField(form, "Email address", emailField);
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        actions.setOpaque(false);
        actions.setAlignmentX(Component.LEFT_ALIGNMENT);
        JButton save = Theme.createButton("Save Changes");
        JButton reset = Theme.createButton("Reset Changes");
        reset.setBackground(Theme.PRIMARY);
        save.addActionListener(e -> saveProfile());
        reset.addActionListener(e -> refreshProfile());
        actions.add(save);
        actions.add(reset);
        form.add(actions);
        form.setMaximumSize(new Dimension(Integer.MAX_VALUE, form.getPreferredSize().height + 15));
        content.add(form);
        content.add(Box.createVerticalGlue());
        JScrollPane scroll = new JScrollPane(content);
        scroll.setBorder(null);
        scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.getViewport().setBackground(Theme.BACKGROUND);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        add(scroll, BorderLayout.CENTER);
        refreshProfile();
    }

    private JPanel verticalPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setOpaque(false);
        panel.setAlignmentX(Component.LEFT_ALIGNMENT);
        return panel;
    }

    private JPanel card() {
        JPanel panel = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D a = (Graphics2D) g.create();
                a.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                a.setColor(Theme.WHITE);
                a.fillRoundRect(0, 0, getWidth()-1, getHeight()-1, 18, 18);
                a.setColor(Theme.BORDER);
                a.drawRoundRect(0, 0, getWidth()-1, getHeight()-1, 18, 18);
                a.dispose();
            }
        };
        panel.setOpaque(false);
        panel.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));
        return panel;
    }

    private JLabel label(String text, Font font, Color color) {
        JLabel label = new JLabel(text);
        label.setFont(font);
        label.setForeground(color);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        return label;
    }

    private void addField(JPanel panel, String text, JTextField field) {
        panel.add(label(text, Theme.BUTTON_FONT, Theme.TEXT));
        panel.add(Box.createVerticalStrut(8));
        field.setFont(Theme.BODY_FONT);
        field.setForeground(Theme.TEXT);
        field.setBackground(field.isEditable() ? Theme.WHITE : Theme.BACKGROUND);
        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Theme.BORDER),
            BorderFactory.createEmptyBorder(8, 12, 8, 12)));
        field.setAlignmentX(Component.LEFT_ALIGNMENT);
        field.setPreferredSize(new Dimension(500, 42));
        field.setMaximumSize(new Dimension(600, 42));
        panel.add(field);
        panel.add(Box.createVerticalStrut(18));
    }

    private void refreshProfile() {
        studentName.setText(student.getName());
        studentEmail.setText(student.getEmail());
        nameField.setText(student.getName());
        emailField.setText(student.getEmail());
        String name = student.getName().trim();
        String[] words = name.split("\\s+");
        String initials = name.isEmpty() ? "S" : words[0].substring(0, 1);
        if (words.length > 1) initials += words[words.length-1].substring(0, 1);
        avatar.setText(initials.toUpperCase(java.util.Locale.ROOT));
    }

    private void saveProfile() {
        try {
            accountManager.updateProfile(student, nameField.getText(), emailField.getText());
            refreshProfile();
            JOptionPane.showMessageDialog(this, "Profile updated successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Invalid Information", JOptionPane.ERROR_MESSAGE);
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Unable to save profile changes.", "System Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
