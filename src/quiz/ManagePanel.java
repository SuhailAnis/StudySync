package quiz;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.JTextField;

/** Add, edit and delete questions and flashcards. */
public class ManagePanel extends JPanel {
    private static final String[] TYPES = {"Multiple choice", "True / False"};
    private static final String[] LETTERS = {"A", "B", "C", "D"};

    private final QuizManager manager;
    private final JComboBox<String> questionList = new JComboBox<>();
    private final JComboBox<String> cardList = new JComboBox<>();

    public ManagePanel(QuizManager manager, Runnable onBack) {
        this.manager = manager;
        setLayout(new BorderLayout());
        JPanel page = QuizModulePanel.page("Manage Content");
        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Questions", tab(questionList,
                () -> editQuestion(-1),
                () -> editQuestion(questionList.getSelectedIndex()),
                () -> delete(questionList, true)));
        tabs.addTab("Flashcards", tab(cardList,
                () -> editCard(-1),
                () -> editCard(cardList.getSelectedIndex()),
                () -> delete(cardList, false)));
        page.add(tabs);
        page.add(QuizModulePanel.button("Back to Menu", onBack), BorderLayout.SOUTH);
        add(page);
        refresh();
    }

    private JPanel tab(JComboBox<String> list, Runnable add, Runnable edit, Runnable delete) {
        JPanel p = new JPanel(new GridLayout(0, 1, 8, 8));
        p.add(list);
        p.add(QuizModulePanel.button("Add New", add));
        p.add(QuizModulePanel.button("Edit Selected", () -> {
            if (list.getSelectedIndex() >= 0) edit.run();
        }));
        p.add(QuizModulePanel.button("Delete Selected", delete));
        return p;
    }

    private void refresh() {
        questionList.removeAllItems();
        for (int i = 0; i < manager.getQuestionCount(); i++) {
            Question q = manager.getQuestion(i);
            questionList.addItem((i + 1) + ". [" + q.getSubject() + "] " + shorten(q.getText()));
        }
        cardList.removeAllItems();
        for (int i = 0; i < manager.getCardCount(); i++) {
            Flashcard c = manager.getCard(i);
            cardList.addItem((i + 1) + ". [" + c.getSubject() + "] " + shorten(c.getFront()));
        }
    }

    private String shorten(String s) {
        return s.length() > 50 ? s.substring(0, 50) + "..." : s;
    }

    private boolean confirm(JPanel form, String heading) {
        return JOptionPane.showConfirmDialog(this, form, heading,
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) == JOptionPane.OK_OPTION;
    }

    private static void row(JPanel form, String label, java.awt.Component field) {
        form.add(new JLabel(label));
        form.add(field);
    }

    /** index -1 adds a new question. The form reopens until the input is valid. */
    private void editQuestion(int index) {
        Question old = index < 0 ? null : manager.getQuestion(index);
        JComboBox<String> type = new JComboBox<>(TYPES);
        JTextField subject = new JTextField(30);
        JTextField text = new JTextField(30);
        JTextField[] options = new JTextField[4];
        JComboBox<String> correct = new JComboBox<>(LETTERS);
        JComboBox<String> truth = new JComboBox<>(new String[] {"True", "False"});
        JTextField explanation = new JTextField(30);
        JPanel form = new JPanel(new GridLayout(0, 2, 5, 5));
        row(form, "Type", type);
        row(form, "Subject", subject);
        row(form, "Question", text);
        for (int i = 0; i < 4; i++) {
            options[i] = new JTextField(30);
            row(form, "Option " + LETTERS[i] + " (MCQ)", options[i]);
        }
        row(form, "Correct option (MCQ)", correct);
        row(form, "Correct answer (True/False)", truth);
        row(form, "Explanation", explanation);
        type.addActionListener(e -> {
            boolean mcq = type.getSelectedIndex() == 0;
            for (JTextField f : options) f.setEnabled(mcq);
            correct.setEnabled(mcq);
            truth.setEnabled(!mcq);
        });
        type.setSelectedIndex(old instanceof TrueFalseQuestion ? 1 : 0);
        if (old != null) {
            subject.setText(old.getSubject());
            text.setText(old.getText());
            explanation.setText(old.getExplanation());
            if (old instanceof MCQQuestion) {
                for (int i = 0; i < 4; i++) options[i].setText(old.getOptions()[i]);
                correct.setSelectedIndex(old.getCorrectIndex());
            } else {
                truth.setSelectedIndex(old.getCorrectIndex());
            }
        }
        while (confirm(form, old == null ? "Add Question" : "Edit Question")) {
            try {
                int id = old == null ? manager.nextQuestionId() : old.getId();
                Question q;
                if (type.getSelectedIndex() == 0) {
                    String[] values = new String[4];
                    for (int i = 0; i < 4; i++) values[i] = options[i].getText();
                    q = new MCQQuestion(id, subject.getText(), text.getText(), values,
                            correct.getSelectedIndex(), explanation.getText());
                } else {
                    q = new TrueFalseQuestion(id, subject.getText(), text.getText(),
                            truth.getSelectedIndex() == 0, explanation.getText());
                }
                if (old == null) manager.addQuestion(q);
                else manager.updateQuestion(index, q);
                refresh();
                return;
            } catch (InvalidQuestionException | QuestionBankFullException | DataFileException e) {
                QuizModulePanel.error(this, e);
            }
        }
    }

    private void editCard(int index) {
        Flashcard old = index < 0 ? null : manager.getCard(index);
        JTextField subject = new JTextField(old == null ? "" : old.getSubject(), 30);
        JTextField front = new JTextField(old == null ? "" : old.getFront(), 30);
        JTextField back = new JTextField(old == null ? "" : old.getBack(), 30);
        JPanel form = new JPanel(new GridLayout(0, 2, 5, 5));
        row(form, "Subject", subject);
        row(form, "Front", front);
        row(form, "Back", back);
        while (confirm(form, old == null ? "Add Flashcard" : "Edit Flashcard")) {
            try {
                Flashcard card = new Flashcard(subject.getText(), front.getText(), back.getText());
                if (old == null) manager.addCard(card);
                else manager.updateCard(index, card);
                refresh();
                return;
            } catch (InvalidQuestionException | QuestionBankFullException | DataFileException e) {
                QuizModulePanel.error(this, e);
            }
        }
    }

    private void delete(JComboBox<String> list, boolean isQuestion) {
        int index = list.getSelectedIndex();
        if (index < 0 || JOptionPane.showConfirmDialog(this, "Delete the selected item?",
                "Confirm", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            if (isQuestion) manager.deleteQuestion(index);
            else manager.deleteCard(index);
            refresh();
        } catch (DataFileException e) {
            QuizModulePanel.error(this, e);
        }
    }
}
