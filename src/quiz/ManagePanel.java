
package quiz;

import studysync.Theme;
import java.awt.*;
import javax.swing.*;
import javax.swing.table.AbstractTableModel;

public class ManagePanel extends JPanel {

    private static final String[] TYPES = {
        "Multiple Choice", "True / False"
    };

    private static final String[] LETTERS = {
        "A", "B", "C", "D"
    };

    private final QuizManager manager;

    private final Color borderColor =
            new Color(203, 213, 225);

    private final Color selectionColor =
            new Color(229, 244, 241);

    private final JLabel questionCountLabel = new JLabel();
    private final JLabel cardCountLabel = new JLabel();

    private final AbstractTableModel questionModel;
    private final AbstractTableModel cardModel;
    private final JTable questionTable;
    private final JTable cardTable;

    public ManagePanel(QuizManager manager, Runnable onBack) {

        this.manager = manager;

        questionModel = new AbstractTableModel() {
            private final String[] columns = {"No.", "Subject", "Type", "Question"};
            public int getRowCount() { return manager.getQuestionCount(); }
            public int getColumnCount() { return columns.length; }
            public String getColumnName(int column) { return columns[column]; }
            public Object getValueAt(int row, int column) {
                Question q = manager.getQuestion(row);
                switch (column) {
                    case 0: return row + 1;
                    case 1: return q.getSubject();
                    case 2: return q instanceof MCQQuestion ? "Multiple Choice" : "True / False";
                    case 3: return q.getText();
                    default: return null;
                }
            }
        };
        cardModel = new AbstractTableModel() {
            private final String[] columns = {"No.", "Subject", "Front", "Back"};
            public int getRowCount() { return manager.getCardCount(); }
            public int getColumnCount() { return columns.length; }
            public String getColumnName(int column) { return columns[column]; }
            public Object getValueAt(int row, int column) {
                Flashcard card = manager.getCard(row);
                switch (column) {
                    case 0: return row + 1;
                    case 1: return card.getSubject();
                    case 2: return card.getFront();
                    case 3: return card.getBack();
                    default: return null;
                }
            }
        };
        questionTable = new JTable(questionModel);
        cardTable = new JTable(cardModel);


        setLayout(new BorderLayout(20, 20));
        setBackground(Theme.BACKGROUND);

        setBorder(
            BorderFactory.createEmptyBorder(30, 30, 30, 30)
        );

        // Header
        JPanel header = new JPanel(
            new GridLayout(2, 1, 0, 8)
        );

        header.setOpaque(false);

        JLabel heading = new JLabel(
            "Manage Learning Content"
        );

        heading.setFont(Theme.TITLE_FONT);
        heading.setForeground(Theme.TEXT);

        JLabel subtitle = new JLabel(
            "Create and organise your questions and flashcards."
        );

        subtitle.setFont(Theme.BODY_FONT);
        subtitle.setForeground(Theme.SECONDARY_TEXT);

        header.add(heading);
        header.add(subtitle);

        add(header, BorderLayout.NORTH);

        // Style tables
        styleTable(questionTable);
        styleTable(cardTable);

        questionTable.getColumnModel()
            .getColumn(0).setMaxWidth(55);

        cardTable.getColumnModel()
            .getColumn(0).setMaxWidth(55);

        questionTable.getColumnModel()
            .getColumn(3).setPreferredWidth(350);

        cardTable.getColumnModel()
            .getColumn(2).setPreferredWidth(250);

        cardTable.getColumnModel()
            .getColumn(3).setPreferredWidth(250);

        // Main tabs
        JTabbedPane tabs = new JTabbedPane();

        tabs.setFont(Theme.BUTTON_FONT);
        tabs.setBackground(Theme.WHITE);
        tabs.setForeground(Theme.TEXT);

        tabs.addTab("Questions", createTab(
            "Question Bank",
            "Add Question",
            questionCountLabel,
            questionTable,
            () -> editQuestion(-1),
            () -> editSelected(true),
            () -> deleteSelected(true)
        ));

        tabs.addTab("Flashcards", createTab(
            "Flashcard Library",
            "Add Flashcard",
            cardCountLabel,
            cardTable,
            () -> editCard(-1),
            () -> editSelected(false),
            () -> deleteSelected(false)
        ));

        add(tabs, BorderLayout.CENTER);

        // Back button
        JButton backButton = Theme.createButton(
            "Back to Learning Menu"
        );

        backButton.setBackground(Theme.PRIMARY);
        backButton.addActionListener(e -> onBack.run());

        add(backButton, BorderLayout.SOUTH);

        refresh();
    }

    // Create a management tab
    private JPanel createTab(
            String heading,
            String addText,
            JLabel countLabel,
            JTable table,
            Runnable addAction,
            Runnable editAction,
            Runnable deleteAction) {

        JPanel panel = new JPanel(
            new BorderLayout(15, 15)
        );

        panel.setBackground(Theme.WHITE);

        panel.setBorder(
            BorderFactory.createEmptyBorder(20, 20, 20, 20)
        );

        JPanel top = new JPanel(
            new BorderLayout(10, 10)
        );

        top.setOpaque(false);

        JPanel information = new JPanel(
            new GridLayout(2, 1, 0, 5)
        );

        information.setOpaque(false);

        JLabel title = new JLabel(heading);

        title.setFont(Theme.HEADING_FONT);
        title.setForeground(Theme.TEXT);

        countLabel.setFont(Theme.BODY_FONT);
        countLabel.setForeground(Theme.SECONDARY_TEXT);

        information.add(title);
        information.add(countLabel);

        JButton addButton = Theme.createButton(
            "+ " + addText
        );

        addButton.addActionListener(
            e -> addAction.run()
        );

        top.add(information, BorderLayout.CENTER);
        top.add(addButton, BorderLayout.EAST);

        panel.add(top, BorderLayout.NORTH);

        // Table
        JScrollPane scroll = new JScrollPane(table);

        scroll.setBorder(
            BorderFactory.createLineBorder(borderColor)
        );

        scroll.getViewport().setBackground(Theme.WHITE);

        panel.add(scroll, BorderLayout.CENTER);

        // Action buttons
        JPanel buttons = new JPanel(
            new FlowLayout(FlowLayout.LEFT, 10, 0)
        );

        buttons.setOpaque(false);

        JButton editButton =
            Theme.createButton("Edit Selected");

        editButton.setBackground(Theme.SELECTED);

        editButton.addActionListener(
            e -> editAction.run()
        );

        JButton deleteButton =
            Theme.createButton("Delete Selected");

        deleteButton.setBackground(
            new Color(185, 28, 28)
        );

        deleteButton.addActionListener(
            e -> deleteAction.run()
        );

        buttons.add(editButton);
        buttons.add(deleteButton);

        panel.add(buttons, BorderLayout.SOUTH);

        return panel;
    }

    // Style the tables
    private void styleTable(JTable table) {

        table.setFont(Theme.BODY_FONT);
        table.setForeground(Theme.TEXT);
        table.setBackground(Theme.WHITE);

        table.setRowHeight(42);

        table.setSelectionBackground(selectionColor);
        table.setSelectionForeground(Theme.TEXT);

        table.setSelectionMode(
            ListSelectionModel.SINGLE_SELECTION
        );

        table.setShowVerticalLines(false);
        table.setGridColor(borderColor);

        table.setFillsViewportHeight(true);

        table.getTableHeader().setFont(Theme.BUTTON_FONT);
        table.getTableHeader().setBackground(Theme.PRIMARY);
        table.getTableHeader().setForeground(Theme.WHITE);

        table.getTableHeader().setPreferredSize(
            new Dimension(0, 42)
        );

        table.getTableHeader().setReorderingAllowed(false);
    }

    // Refresh table content
    private void refresh() {

        questionModel.fireTableDataChanged();
        cardModel.fireTableDataChanged();

        questionCountLabel.setText(
            manager.getQuestionCount() + " questions available"
        );

        cardCountLabel.setText(
            manager.getCardCount() + " flashcards available"
        );
    }

    // Edit selected item
    private void editSelected(boolean isQuestion) {

        JTable table = isQuestion
                ? questionTable : cardTable;

        int index = table.getSelectedRow();

        if (index < 0) {

            JOptionPane.showMessageDialog(
                this,
                "Please select an item to edit.",
                "No Selection",
                JOptionPane.INFORMATION_MESSAGE
            );

            return;
        }

        index = table.convertRowIndexToModel(index);

        if (isQuestion) {
            editQuestion(index);
        } else {
            editCard(index);
        }
    }

    // Create styled text fields
    private JTextField createField(String text) {

        JTextField field = new JTextField(text, 30);

        field.setFont(Theme.BODY_FONT);
        field.setForeground(Theme.TEXT);
        field.setBackground(Theme.WHITE);

        field.setBorder(
            BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(borderColor),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)
            )
        );

        return field;
    }

    // Style dropdown menus
    private void styleCombo(JComboBox<String> combo) {

        combo.setFont(Theme.BODY_FONT);
        combo.setForeground(Theme.TEXT);
        combo.setBackground(Theme.WHITE);

        combo.setPreferredSize(
            new Dimension(250, 36)
        );
    }

    // Create a form
    private JPanel createForm() {

        JPanel form = new JPanel(
            new GridBagLayout()
        );

        form.setBackground(Theme.WHITE);

        form.setBorder(
            BorderFactory.createEmptyBorder(15, 15, 15, 15)
        );

        return form;
    }

    // Add a label and input field to a form
    private void row(
            JPanel form,
            String label,
            Component field) {

        int rowNumber = form.getComponentCount() / 2;

        GridBagConstraints gbc =
            new GridBagConstraints();

        gbc.gridy = rowNumber;
        gbc.gridx = 0;
        gbc.anchor = GridBagConstraints.WEST;

        gbc.insets = new Insets(5, 5, 5, 15);

        JLabel text = new JLabel(label);

        text.setFont(Theme.BUTTON_FONT);
        text.setForeground(Theme.TEXT);

        form.add(text, gbc);

        gbc.gridx = 1;
        gbc.weightx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.insets = new Insets(5, 5, 5, 5);

        form.add(field, gbc);
    }

    // Display an input form
    private boolean confirm(JPanel form, String heading) {

        JScrollPane scroll = new JScrollPane(form);

        scroll.setBorder(null);

        Dimension preferred = form.getPreferredSize();

        scroll.setPreferredSize(new Dimension(
            Math.min(preferred.width + 25, 680),
            Math.min(preferred.height + 10, 520)
        ));

        scroll.getVerticalScrollBar().setUnitIncrement(16);

        return JOptionPane.showConfirmDialog(
            this,
            scroll,
            heading,
            JOptionPane.OK_CANCEL_OPTION,
            JOptionPane.PLAIN_MESSAGE
        ) == JOptionPane.OK_OPTION;
    }

    // Add or edit a question
    private void editQuestion(int index) {

        Question old = index < 0
                ? null : manager.getQuestion(index);

        JComboBox<String> type =
            new JComboBox<>(TYPES);

        JTextField subject = createField("");
        JTextField text = createField("");

        JTextField[] options = new JTextField[4];

        JComboBox<String> correct =
            new JComboBox<>(LETTERS);

        JComboBox<String> truth =
            new JComboBox<>(
                new String[]{"True", "False"}
            );

        JTextField explanation = createField("");

        styleCombo(type);
        styleCombo(correct);
        styleCombo(truth);

        JPanel form = createForm();

        row(form, "Question Type", type);
        row(form, "Subject", subject);
        row(form, "Question", text);

        for (int i = 0; i < 4; i++) {

            options[i] = createField("");

            row(
                form,
                "Option " + LETTERS[i],
                options[i]
            );
        }

        row(form, "Correct Option (MCQ)", correct);
        row(form, "Correct Answer (T/F)", truth);
        row(form, "Explanation", explanation);

        // Enable fields according to question type
        Runnable updateFields = () -> {

            boolean mcq =
                type.getSelectedIndex() == 0;

            for (JTextField field : options) {
                field.setEnabled(mcq);
            }

            correct.setEnabled(mcq);
            truth.setEnabled(!mcq);
        };

        type.addActionListener(
            e -> updateFields.run()
        );

        type.setSelectedIndex(
            old instanceof TrueFalseQuestion ? 1 : 0
        );

        updateFields.run();

        // Load existing question when editing
        if (old != null) {

            subject.setText(old.getSubject());
            text.setText(old.getText());

            explanation.setText(
                old.getExplanation()
            );

            if (old instanceof MCQQuestion) {

                for (int i = 0; i < 4; i++) {

                    options[i].setText(
                        old.getOptions()[i]
                    );
                }

                correct.setSelectedIndex(
                    old.getCorrectIndex()
                );

            } else {

                truth.setSelectedIndex(
                    old.getCorrectIndex()
                );
            }
        }

        // Validate and save
        while (confirm(
                form,
                old == null
                    ? "Add New Question"
                    : "Edit Question")) {

            try {

                int id = old == null
                    ? manager.nextQuestionId()
                    : old.getId();

                Question q;

                if (type.getSelectedIndex() == 0) {

                    String[] values = new String[4];

                    for (int i = 0; i < 4; i++) {

                        values[i] = options[i].getText();
                    }

                    q = new MCQQuestion(
                        id,
                        subject.getText(),
                        text.getText(),
                        values,
                        correct.getSelectedIndex(),
                        explanation.getText()
                    );

                } else {

                    q = new TrueFalseQuestion(
                        id,
                        subject.getText(),
                        text.getText(),
                        truth.getSelectedIndex() == 0,
                        explanation.getText()
                    );
                }

                if (old == null) {
                    manager.addQuestion(q);
                } else {
                    manager.updateQuestion(index, q);
                }

                refresh();

                showSuccess(
                    old == null
                        ? "Question added successfully."
                        : "Question updated successfully."
                );

                return;

            } catch (
                InvalidQuestionException |
                QuestionBankFullException e
            ) {

                QuizModulePanel.error(this, e);

            } catch (DataFileException e) {

                QuizModulePanel.error(this, e);
                refresh();
                return;
            }
        }
    }

    // Add or edit a flashcard
    private void editCard(int index) {

        Flashcard old = index < 0
                ? null : manager.getCard(index);

        JTextField subject = createField(
            old == null ? "" : old.getSubject()
        );

        JTextField front = createField(
            old == null ? "" : old.getFront()
        );

        JTextField back = createField(
            old == null ? "" : old.getBack()
        );

        JPanel form = createForm();

        row(form, "Subject", subject);
        row(form, "Front (Question)", front);
        row(form, "Back (Answer)", back);

        while (confirm(
                form,
                old == null
                    ? "Add New Flashcard"
                    : "Edit Flashcard")) {

            try {

                Flashcard card = new Flashcard(
                    subject.getText(),
                    front.getText(),
                    back.getText()
                );

                if (old == null) {
                    manager.addCard(card);
                } else {
                    manager.updateCard(index, card);
                }

                refresh();

                showSuccess(
                    old == null
                        ? "Flashcard added successfully."
                        : "Flashcard updated successfully."
                );

                return;

            } catch (
                InvalidQuestionException |
                QuestionBankFullException e
            ) {

                QuizModulePanel.error(this, e);

            } catch (DataFileException e) {

                QuizModulePanel.error(this, e);
                refresh();
                return;
            }
        }
    }

    // Delete selected question or flashcard
    private void deleteSelected(boolean isQuestion) {

        JTable table = isQuestion
                ? questionTable : cardTable;

        int index = table.getSelectedRow();

        if (index < 0) {

            JOptionPane.showMessageDialog(
                this,
                "Please select an item to delete.",
                "No Selection",
                JOptionPane.INFORMATION_MESSAGE
            );

            return;
        }

        index = table.convertRowIndexToModel(index);

        String itemType = isQuestion
                ? "question" : "flashcard";

        int choice = JOptionPane.showConfirmDialog(
            this,
            "Are you sure you want to delete this "
                + itemType + "?\n"
                + "This action cannot be undone.",
            "Confirm Delete",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE
        );

        if (choice != JOptionPane.YES_OPTION) {
            return;
        }

        try {

            if (isQuestion) {
                manager.deleteQuestion(index);
            } else {
                manager.deleteCard(index);
            }

            refresh();

            showSuccess("Item deleted successfully.");

        } catch (DataFileException e) {

            QuizModulePanel.error(this, e);
            refresh();
        }
    }

    // Display success message
    private void showSuccess(String message) {

        JOptionPane.showMessageDialog(
            this,
            message,
            "Success",
            JOptionPane.INFORMATION_MESSAGE
        );
    }
}
