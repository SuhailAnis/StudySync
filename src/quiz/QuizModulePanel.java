package quiz;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.SwingConstants;
import javax.swing.table.AbstractTableModel;

/** The whole quiz module as one panel, so the main dashboard can embed it. */
public class QuizModulePanel extends JPanel {
    private final QuizManager manager;
    private final String studentId;
    private final ExplanationProvider explainer = new BasicExplanationProvider();
    private final CardLayout layout = new CardLayout();
    private final JPanel screens = new JPanel(layout);
    private final JComboBox<String> subjectBox = new JComboBox<>();

    public QuizModulePanel(QuizManager manager, String studentId) {
        this.manager = manager;
        this.studentId = studentId;
        setLayout(new BorderLayout());
        add(screens);
        screens.add(buildMenu(), "menu");
        showMenu();
    }

    private JPanel buildMenu() {
        JPanel menu = new JPanel(new GridLayout(0, 1, 8, 8));
        menu.setBorder(BorderFactory.createEmptyBorder(30, 150, 30, 150));
        menu.add(title("Interactive Learning & Quiz"));
        menu.add(new JLabel("Subject:"));
        menu.add(subjectBox);
        menu.add(button("Start Quiz", this::startQuiz));
        menu.add(button("Study Flashcards", this::startFlashcards));
        menu.add(button("My Quiz Results", this::showHistory));
        menu.add(button("Manage Questions & Flashcards",
                () -> show(new ManagePanel(manager, this::showMenu))));
        return menu;
    }

    private void showMenu() {
        Object selected = subjectBox.getSelectedItem();
        subjectBox.removeAllItems();
        for (String s : manager.getSubjects()) {
            subjectBox.addItem(s);
        }
        if (selected != null) {
            subjectBox.setSelectedItem(selected);
        }
        layout.show(screens, "menu");
    }

    private void show(JPanel panel) {
        if (screens.getComponentCount() > 1) {
            screens.remove(1);
        }
        screens.add(panel, "page");
        layout.show(screens, "page");
        screens.revalidate();
        screens.repaint();
    }

    private String selectedSubject() throws EmptyQuizException {
        String subject = (String) subjectBox.getSelectedItem();
        if (subject == null) {
            throw new EmptyQuizException("Add a question or flashcard first.");
        }
        return subject;
    }

    private void startQuiz() {
        try {
            QuizSession session = manager.startQuiz(selectedSubject());
            show(new QuizPanel(session, () -> finish(session), this::showMenu));
        } catch (EmptyQuizException e) {
            error(this, e);
        }
    }

    private void finish(QuizSession session) {
        String summary = "Score: " + session.getScore() + " / " + session.getTotal();
        try {
            QuizResult result = manager.finishQuiz(session, studentId);
            summary += String.format(" (%.1f%%)", result.getPercentage());
        } catch (QuestionBankFullException | DataFileException e) {
            error(this, e);
            summary += " (not saved)";
        }
        StringBuilder review = new StringBuilder();
        for (int i = 0; i < session.getTotal(); i++) {
            Question q = session.getQuestion(i);
            int answer = session.getAnswer(i);
            review.append(i + 1).append(". ").append(q.getText()).append('\n');
            if (q.isCorrect(answer)) {
                review.append("Correct: ").append(q.getCorrectAnswerText());
            } else {
                review.append("Incorrect. ").append(explainer.explain(q, answer));
            }
            review.append("\n\n");
        }
        JPanel page = page(summary);
        page.add(new JScrollPane(textArea(review.toString())));
        page.add(button("Back to Menu", this::showMenu), BorderLayout.SOUTH);
        show(page);
    }

    private void startFlashcards() {
        try {
            show(new FlashcardPanel(manager.getCardsBySubject(selectedSubject()), this::showMenu));
        } catch (EmptyQuizException e) {
            error(this, e);
        }
    }

    private void showHistory() {
        QuizResult[] list = manager.getResults(studentId);
        String[] columns = {"Date", "Subject", "Score", "Percentage"};
        JTable table = new JTable(new AbstractTableModel() {
            public int getRowCount() { return list.length; }
            public int getColumnCount() { return columns.length; }
            @Override
            public String getColumnName(int c) { return columns[c]; }
            public Object getValueAt(int row, int c) {
                QuizResult r = list[list.length - 1 - row]; // newest first
                if (c == 0) return r.getDate();
                if (c == 1) return r.getSubject();
                if (c == 2) return r.getScore() + " / " + r.getTotal();
                return String.format("%.1f%%", r.getPercentage());
            }
        });
        JPanel page = page(list.length == 0 ? "No quiz results yet" : "My Quiz Results");
        page.add(new JScrollPane(table));
        page.add(button("Back to Menu", this::showMenu), BorderLayout.SOUTH);
        show(page);
    }

    // ---------- Shared GUI helpers ----------
    static JPanel page(String heading) {
        JPanel p = new JPanel(new BorderLayout(10, 10));
        p.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        p.add(title(heading), BorderLayout.NORTH);
        return p;
    }

    static JLabel title(String text) {
        JLabel label = new JLabel(text, SwingConstants.CENTER);
        label.setFont(label.getFont().deriveFont(Font.BOLD, 20f));
        return label;
    }

    static JButton button(String text, Runnable action) {
        JButton b = new JButton(text);
        b.addActionListener(e -> action.run());
        return b;
    }

    static JTextArea textArea(String text) {
        JTextArea area = new JTextArea(text);
        area.setEditable(false);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setFont(area.getFont().deriveFont(15f));
        area.setCaretPosition(0);
        return area;
    }

    static void error(java.awt.Component parent, Exception e) {
        JOptionPane.showMessageDialog(parent, e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
    }
}
