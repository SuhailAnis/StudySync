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
    private JLabel totalLabel, pendingLabel, completedLabel;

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
        JPanel header = new JPanel(new BorderLayout(0, 10));
        header.setOpaque(false);
        JPanel heading = new JPanel(new GridLayout(2, 1, 0, 3));
        heading.setOpaque(false);
        JLabel title = new JLabel("Study Planner");
        title.setFont(Theme.TITLE_FONT);
        title.setForeground(Theme.TEXT);
        JLabel subtitle = new JLabel("Organise your subjects, assignments and exam preparation.");
        subtitle.setFont(Theme.BODY_FONT);
        subtitle.setForeground(Theme.SECONDARY_TEXT);
        heading.add(title);
        heading.add(subtitle);
        totalLabel = new JLabel("0");
        pendingLabel = new JLabel("0");
        completedLabel = new JLabel("0");
        JPanel stats = new JPanel(new GridLayout(1, 3, 10, 0));
        stats.setOpaque(false);
        stats.add(statCard("Total tasks", totalLabel));
        stats.add(statCard("Pending", pendingLabel));
        stats.add(statCard("Completed", completedLabel));
        header.add(heading, BorderLayout.NORTH);
        header.add(stats, BorderLayout.CENTER);
        return header;
    }

    private JPanel createCenterPanel() {
        JPanel center = new JPanel(new BorderLayout(15, 15));
        center.setBackground(Theme.BACKGROUND);

        JScrollPane formScroll = new JScrollPane(createFormCard());
        formScroll.setBorder(null);
        formScroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        formScroll.getViewport().setBackground(Theme.BACKGROUND);
        formScroll.setPreferredSize(new Dimension(300, 0));
        formScroll.getVerticalScrollBar().setUnitIncrement(16);
        center.add(formScroll, BorderLayout.WEST);
        center.add(createTableCard(), BorderLayout.CENTER);
        return center;
    }

    private JPanel createFormCard() {
        JPanel card = new RoundedCard();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(Theme.WHITE);
        card.setBorder(new EmptyBorder(15, 15, 15, 15));
        

        JLabel subHeader = new JLabel("Manage Subjects");
        subHeader.setFont(new Font("Arial", Font.BOLD, 15));
        subHeader.setForeground(Theme.PRIMARY);
        subHeader.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel subRow = new JPanel(new BorderLayout(5, 0));
        subRow.setBackground(Theme.WHITE);
        subRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        subRow.setPreferredSize(new Dimension(260, 34));
        subRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        newSubjectField = new JTextField();
        styleField(newSubjectField);
        JButton addSubBtn = Theme.createButton("Add");
        addSubBtn.setBackground(Theme.ACCENT);
        addSubBtn.setPreferredSize(new Dimension(65, 34));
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

        JButton addTaskBtn = Theme.createButton("+ Add Study Task");
        addTaskBtn.setBackground(Theme.ACCENT);
        addTaskBtn.setForeground(Color.WHITE);
        addTaskBtn.setFont(new Font("Arial", Font.BOLD, 13));
        addTaskBtn.setFocusPainted(false);
        addTaskBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        addTaskBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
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
        styleField(field);
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        field.setPreferredSize(new Dimension(250, 34));
        label.setFont(Theme.BODY_FONT);
        label.setForeground(Theme.TEXT);
        parent.add(label);
        parent.add(Box.createVerticalStrut(3));
        parent.add(field);
        parent.add(Box.createVerticalStrut(8));
    }

    private JPanel createTableCard() {
        JPanel card = new RoundedCard();
        card.setLayout(new BorderLayout(10, 10));
        card.setBackground(Theme.WHITE);
        card.setBorder(new EmptyBorder(15, 15, 15, 15));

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
        taskTable.setRowHeight(36);
        taskTable.setBackground(Theme.WHITE);
        taskTable.setForeground(Theme.TEXT);
        taskTable.setSelectionBackground(Theme.LIGHT_SAGE);
        taskTable.setSelectionForeground(Theme.TEXT);
        taskTable.setGridColor(Theme.BORDER);
        taskTable.setShowVerticalLines(false);
        taskTable.setFillsViewportHeight(true);
        taskTable.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        taskTable.getTableHeader().setReorderingAllowed(false);
        taskTable.getTableHeader().setBackground(Theme.LIGHT_SAGE);
        taskTable.getTableHeader().setForeground(Theme.TEXT);
        taskTable.getTableHeader().setPreferredSize(new Dimension(0, 36));
        int[] widths = {65, 100, 150, 190, 110, 80, 180, 100};
        for (int i = 0; i < widths.length; i++) {
            taskTable.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }
        taskTable.setFont(new Font("Arial", Font.PLAIN, 13));
        taskTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 13));
        taskTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JScrollPane scrollPane = new JScrollPane(taskTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(Theme.BORDER));
        scrollPane.getViewport().setBackground(Theme.WHITE);
        scrollPane.setMinimumSize(new Dimension(0, 0));
        JLabel tableTitle = new JLabel("My study tasks");
        tableTitle.setFont(Theme.HEADING_FONT);
        tableTitle.setForeground(Theme.TEXT);
        card.add(tableTitle, BorderLayout.NORTH);

        JPanel actionBar = new JPanel(new GridLayout(1, 2, 8, 0));
        actionBar.setBackground(Theme.WHITE);

        JButton toggleBtn = Theme.createButton("Toggle Completed");
        toggleBtn.setBackground(Theme.ACCENT);
        toggleBtn.setForeground(Color.WHITE);
        toggleBtn.setFocusPainted(false);
        toggleBtn.addActionListener(e -> handleToggleComplete());

        JButton deleteBtn = Theme.createButton("Delete Selected");
        deleteBtn.setBackground(Theme.ERROR);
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
        totalLabel.setText(String.valueOf(manager.getTaskCount()));
        pendingLabel.setText(String.valueOf(manager.getPendingCount()));
        completedLabel.setText(String.valueOf(manager.getCompletedCount()));
    }
    private JPanel statCard(String title, JLabel value) {
        JPanel card = new RoundedCard();
        card.setLayout(new GridLayout(2, 1, 0, 4));
        card.setBorder(new EmptyBorder(10, 14, 10, 14));
        JLabel label = new JLabel(title);
        label.setFont(Theme.BODY_FONT);
        label.setForeground(Theme.SECONDARY_TEXT);
        value.setFont(Theme.TITLE_FONT);
        value.setForeground(Theme.ACCENT);
        card.add(label);
        card.add(value);
        return card;
    }

    private void styleField(JComponent field) {
        field.setFont(Theme.BODY_FONT);
        field.setForeground(Theme.TEXT);
        field.setBackground(Theme.WHITE);
        field.setBorder(BorderFactory.createCompoundBorder(
                new javax.swing.border.LineBorder(Theme.BORDER, 1, true),
                new EmptyBorder(4, 8, 4, 8)));
    }

    private static class RoundedCard extends JPanel {
        RoundedCard() { setOpaque(false); }
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(Theme.WHITE);
            g2.fillRoundRect(0, 0, getWidth()-1, getHeight()-1, 16, 16);
            g2.setColor(Theme.BORDER);
            g2.drawRoundRect(0, 0, getWidth()-1, getHeight()-1, 16, 16);
            g2.dispose();
        }
    }
}