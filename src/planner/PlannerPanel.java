package planner;

import studysync.Theme;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.AbstractTableModel;
import java.awt.*;

public class PlannerPanel extends JPanel {
    private StudyPlannerManager manager;

    private JComboBox<String> subjectCombo;
    private JTextField newSubjectField;
    private JComboBox<String> categoryCombo;
    private JTextField titleField;
    private JTextField deadlineField;
    private JComboBox<String> priorityCombo;
    private JTextField extraField;
    private JLabel extraLabel;

    private JTable taskTable;
    private AbstractTableModel tableModel;
    private StudyItem[] displayedTasks = new StudyItem[0];
    private JLabel statsLabel;

    public PlannerPanel(String studentId) {
        manager = new StudyPlannerManager(studentId);
        setLayout(new BorderLayout(15, 15));
        setBackground(Theme.BACKGROUND);
        setBorder(new EmptyBorder(20, 20, 20, 20));

        add(createHeaderPanel(), BorderLayout.NORTH);
        add(createCenterPanel(), BorderLayout.CENTER);

        refreshSubjectDropdown();
        refreshTableAndStats();
    }

    public StudyPlannerManager getManager() {
        return manager;
    }

    private JPanel createHeaderPanel() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Theme.BACKGROUND);

        JLabel title = new JLabel("Study Planner & Task Management");
        title.setFont(Theme.TITLE_FONT);
        title.setForeground(Theme.TEXT);

        statsLabel = new JLabel("Total: 0 | Pending: 0 | Completed: 0");
        statsLabel.setFont(new Font("Arial", Font.BOLD, 14));
        statsLabel.setForeground(Theme.PRIMARY);

        header.add(title, BorderLayout.WEST);
        header.add(statsLabel, BorderLayout.EAST);
        return header;
    }

    private JPanel createCenterPanel() {
        JPanel center = new JPanel(new BorderLayout(15, 15));
        center.setBackground(Theme.BACKGROUND);

        center.add(createFormCard(), BorderLayout.WEST);
        center.add(createTableCard(), BorderLayout.CENTER);
        return center;
    }

    private JPanel createFormCard() {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(Theme.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Color.LIGHT_GRAY, 1),
                new EmptyBorder(15, 15, 15, 15)
        ));
        card.setPreferredSize(new Dimension(290, 0));

        JLabel subHeader = new JLabel("Manage Subjects");
        subHeader.setFont(new Font("Arial", Font.BOLD, 15));
        subHeader.setForeground(Theme.PRIMARY);
        subHeader.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel subRow = new JPanel(new BorderLayout(5, 0));
        subRow.setBackground(Theme.WHITE);
        subRow.setMaximumSize(new Dimension(260, 30));
        subRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        newSubjectField = new JTextField();
        JButton addSubBtn = new JButton("Add");
        addSubBtn.setBackground(Theme.PRIMARY);
        addSubBtn.setForeground(Color.WHITE);
        addSubBtn.setFocusPainted(false);
        addSubBtn.addActionListener(e -> handleAddSubject());

        subRow.add(newSubjectField, BorderLayout.CENTER);
        subRow.add(addSubBtn, BorderLayout.EAST);

        JLabel taskHeader = new JLabel("Add New Study Task");
        taskHeader.setFont(new Font("Arial", Font.BOLD, 15));
        taskHeader.setForeground(Theme.PRIMARY);
        taskHeader.setAlignmentX(Component.LEFT_ALIGNMENT);

        subjectCombo = new JComboBox<>();
        categoryCombo = new JComboBox<>(new String[]{"Assignment", "Exam Prep"});
        titleField = new JTextField();
        deadlineField = new JTextField("2026-12-10");
        priorityCombo = new JComboBox<>(new String[]{"High", "Medium", "Low"});
        extraLabel = new JLabel("Submission Method:");
        extraField = new JTextField("Spectrum");

        categoryCombo.addActionListener(e -> {
            String selected = (String) categoryCombo.getSelectedItem();
            if ("Assignment".equals(selected)) {
                extraLabel.setText("Submission Method:");
                extraField.setText("Spectrum");
            } else {
                extraLabel.setText("Syllabus Topics:");
                extraField.setText("Chapters 1 - 5");
            }
        });

        JButton addTaskBtn = new JButton("+ Add Study Task");
        addTaskBtn.setBackground(Theme.PRIMARY);
        addTaskBtn.setForeground(Color.WHITE);
        addTaskBtn.setFont(new Font("Arial", Font.BOLD, 13));
        addTaskBtn.setFocusPainted(false);
        addTaskBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        addTaskBtn.setMaximumSize(new Dimension(260, 35));
        addTaskBtn.addActionListener(e -> handleAddTask());

        card.add(subHeader);
        card.add(Box.createVerticalStrut(6));
        card.add(subRow);
        card.add(Box.createVerticalStrut(18));
        card.add(taskHeader);
        card.add(Box.createVerticalStrut(8));

        addFormField(card, "Subject:", subjectCombo);
        addFormField(card, "Task Type:", categoryCombo);
        addFormField(card, "Task Title:", titleField);
        addFormField(card, "Deadline (YYYY-MM-DD):", deadlineField);
        addFormField(card, "Priority:", priorityCombo);
        addFormField(card, extraLabel, extraField);

        card.add(Box.createVerticalStrut(10));
        card.add(addTaskBtn);

        return card;
    }

    private void addFormField(JPanel parent, String labelText, JComponent field) {
        JLabel label = new JLabel(labelText);
        label.setFont(new Font("Arial", Font.PLAIN, 12));
        label.setForeground(Theme.TEXT);
        addFormField(parent, label, field);
    }

    private void addFormField(JPanel parent, JLabel label, JComponent field) {
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        field.setAlignmentX(Component.LEFT_ALIGNMENT);
        field.setMaximumSize(new Dimension(260, 28));
        parent.add(label);
        parent.add(Box.createVerticalStrut(3));
        parent.add(field);
        parent.add(Box.createVerticalStrut(8));
    }

    private JPanel createTableCard() {
        JPanel card = new JPanel(new BorderLayout(10, 10));
        card.setBackground(Theme.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Color.LIGHT_GRAY, 1),
                new EmptyBorder(15, 15, 15, 15)
        ));

        String[] columns = {"ID", "Type", "Subject", "Task Title", "Deadline", "Priority", "Details", "Status"};
        tableModel = new AbstractTableModel() {
            @Override
            public int getRowCount() {
                return displayedTasks.length;
            }

            @Override
            public int getColumnCount() {
                return columns.length;
            }

            @Override
            public String getColumnName(int column) {
                return columns[column];
            }

            @Override
            public Object getValueAt(int row, int column) {
                StudyItem item = displayedTasks[row];
                switch (column) {
                    case 0: return item.getTaskId();
                    case 1: return item.getCategoryType();
                    case 2: return item.getSubject();
                    case 3: return item.getTitle();
                    case 4: return item.getDeadline();
                    case 5: return item.getPriority();
                    case 6: return item.getSpecificInfo();
                    case 7: return item.isCompleted() ? "Completed" : "Pending";
                    default: return null;
                }
            }

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        taskTable = new JTable(tableModel);
        taskTable.setRowHeight(26);
        taskTable.setFont(new Font("Arial", Font.PLAIN, 13));
        taskTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 13));
        taskTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JScrollPane scrollPane = new JScrollPane(taskTable);

        JPanel actionBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actionBar.setBackground(Theme.WHITE);

        JButton toggleBtn = new JButton("Toggle Completed");
        toggleBtn.setBackground(new Color(40, 167, 69));
        toggleBtn.setForeground(Color.WHITE);
        toggleBtn.setFocusPainted(false);
        toggleBtn.addActionListener(e -> handleToggleComplete());

        JButton deleteBtn = new JButton("Delete Selected");
        deleteBtn.setBackground(new Color(220, 53, 69));
        deleteBtn.setForeground(Color.WHITE);
        deleteBtn.setFocusPainted(false);
        deleteBtn.addActionListener(e -> handleDeleteTask());

        actionBar.add(toggleBtn);
        actionBar.add(deleteBtn);

        card.add(scrollPane, BorderLayout.CENTER);
        card.add(actionBar, BorderLayout.SOUTH);
        return card;
    }

    private void handleAddSubject() {
        try {
            manager.addSubject(newSubjectField.getText());
            newSubjectField.setText("");
            refreshSubjectDropdown();
            JOptionPane.showMessageDialog(this, "Subject added successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
        } catch (InvalidTaskInputException | PlannerStorageFullException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Input Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleAddTask() {
        try {
            String subject = (String) subjectCombo.getSelectedItem();
            String category = (String) categoryCombo.getSelectedItem();
            String title = titleField.getText();
            String deadline = deadlineField.getText();
            String priority = (String) priorityCombo.getSelectedItem();
            String extra = extraField.getText();

            manager.addTask(category, subject, title, deadline, priority, extra);
            titleField.setText("");
            refreshTableAndStats();
        } catch (InvalidTaskInputException | PlannerStorageFullException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Validation Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleToggleComplete() {
        int selectedRow = taskTable.getSelectedRow();
        try {
            manager.toggleTaskCompletion(selectedRow);
            refreshTableAndStats();
        } catch (InvalidTaskInputException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Selection Error", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void handleDeleteTask() {
        int selectedRow = taskTable.getSelectedRow();
        try {
            manager.deleteTask(selectedRow);
            refreshTableAndStats();
        } catch (InvalidTaskInputException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Selection Error", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void refreshSubjectDropdown() {
        subjectCombo.removeAllItems();
        for (String sub : manager.getSubjects()) {
            subjectCombo.addItem(sub);
        }
    }

    private void refreshTableAndStats() {
        displayedTasks = manager.getAllTasks();
        tableModel.fireTableDataChanged();
        statsLabel.setText("Total: " + manager.getTaskCount() +
                " | Pending: " + manager.getPendingCount() +
                " | Completed: " + manager.getCompletedCount());
    }
}