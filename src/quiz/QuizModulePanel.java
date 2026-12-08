package quiz;

import studysync.Theme;
import java.awt.*;
import javax.swing.*;
import javax.swing.table.AbstractTableModel;

public class QuizModulePanel extends JPanel {

    private final QuizManager manager;
    private final String studentId;

    private final ExplanationProvider explainer =
            new BasicExplanationProvider();

    private final CardLayout layout = new CardLayout();
    private final JPanel screens = new JPanel(layout);
    private final JComboBox<String> subjectBox = new JComboBox<>();

    public QuizModulePanel(QuizManager manager, String studentId) {

        this.manager = manager;
        this.studentId = studentId;

        setLayout(new BorderLayout());
        setBackground(Theme.BACKGROUND);

        screens.setBackground(Theme.BACKGROUND);

        add(screens);
        screens.add(buildMenu(), "menu");

        showMenu();
    }

    // Main learning menu
    private JPanel buildMenu() {

        JPanel menu = new JPanel(new BorderLayout(20, 25));

        menu.setBackground(Theme.BACKGROUND);
        menu.setBorder(
            BorderFactory.createEmptyBorder(30, 30, 30, 30)
        );

        // Header
        JPanel header = new JPanel(new GridLayout(2, 1, 0, 8));
        header.setOpaque(false);

        JLabel heading = new JLabel("Interactive Learning");
        heading.setFont(Theme.TITLE_FONT);
        heading.setForeground(Theme.TEXT);

        JLabel subtitle = new JLabel(
            "Practice, revise and improve your knowledge."
        );

        subtitle.setFont(Theme.BODY_FONT);
        subtitle.setForeground(Theme.SECONDARY_TEXT);

        header.add(heading);
        header.add(subtitle);

        menu.add(header, BorderLayout.NORTH);

        // Main content
        JPanel body = new JPanel(new BorderLayout(20, 20));
        body.setOpaque(false);

        // Subject selection
        JPanel subjectPanel = new RoundedCard(new BorderLayout(10, 10));

        JLabel subjectLabel = new JLabel("Select your subject");
        subjectLabel.setFont(Theme.HEADING_FONT);
        subjectLabel.setForeground(Theme.TEXT);

        subjectBox.setFont(Theme.BODY_FONT);
        subjectBox.setBackground(Theme.WHITE);
        subjectBox.setForeground(Theme.TEXT);
        subjectBox.setBorder(BorderFactory.createLineBorder(Theme.BORDER));

        subjectBox.setPreferredSize(
            new Dimension(300, 40)
        );

        subjectPanel.add(subjectLabel, BorderLayout.NORTH);
        subjectPanel.add(subjectBox, BorderLayout.CENTER);

        body.add(subjectPanel, BorderLayout.NORTH);

        // Learning feature cards
        JPanel cards = new JPanel(
            new GridBagLayout()
        );

        cards.setOpaque(false);

        GridBagConstraints constraints = new GridBagConstraints();
        constraints.gridx = 0;
        constraints.gridy = 0;
        constraints.weightx = 1.0;
        constraints.weighty = 1.0;
        constraints.fill = GridBagConstraints.BOTH;
        constraints.insets = new Insets(0, 0, 10, 10);

        cards.add(createFeatureCard(
            "Start Quiz",
            "Test your knowledge with interactive questions.",
            "Start Quiz",
            this::startQuiz
        ), constraints);

        constraints.gridx = 1;
        constraints.insets = new Insets(0, 10, 10, 0);
        cards.add(createFeatureCard(
            "Flashcards",
            "Revise important concepts at your own pace.",
            "Study Flashcards",
            this::startFlashcards
        ), constraints);

        constraints.gridx = 0;
        constraints.gridy = 1;
        constraints.gridwidth = 2;
        constraints.insets = new Insets(10, 0, 0, 0);
        cards.add(createFeatureCard(
            "My Quiz Results",
            "Review your scores and track your performance.",
            "View Results",
            this::showHistory
        ), constraints);

        body.add(cards, BorderLayout.CENTER);
        menu.add(body, BorderLayout.CENTER);

        return menu;
    }

    // Create a modern feature card
    private JPanel createFeatureCard(
            String heading,
            String description,
            String buttonText,
            Runnable action) {

        JPanel card = new RoundedCard(new BorderLayout(8, 10));

        JLabel titleLabel = new JLabel(heading);
        titleLabel.setFont(Theme.HEADING_FONT);
        titleLabel.setForeground(Theme.TEXT);

        JTextArea descriptionArea = textArea(description);
        descriptionArea.setBackground(Theme.WHITE);
        descriptionArea.setForeground(Theme.SECONDARY_TEXT);
        descriptionArea.setFont(Theme.BODY_FONT);

        JButton actionButton = button(buttonText, action);

        JPanel cardHeader = new JPanel(new BorderLayout(12, 0));
        cardHeader.setOpaque(false);
        cardHeader.add(new JLabel(new FeatureIcon(heading)), BorderLayout.WEST);
        cardHeader.add(titleLabel, BorderLayout.CENTER);
        card.add(cardHeader, BorderLayout.NORTH);
        card.add(descriptionArea, BorderLayout.CENTER);
        card.add(actionButton, BorderLayout.SOUTH);

        return card;
    }

    // Return to learning menu
    private void showMenu() {

        Object selected = subjectBox.getSelectedItem();

        subjectBox.removeAllItems();

        for (String subject : manager.getSubjects()) {
            subjectBox.addItem(subject);
        }

        if (selected != null) {
            subjectBox.setSelectedItem(selected);
        }

        layout.show(screens, "menu");
    }

    // Display another learning page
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
            throw new EmptyQuizException(
                "Add a question or flashcard first."
            );
        }

        return subject;
    }

    // Start quiz
    private void startQuiz() {

        try {

            QuizSession session =
                manager.startQuiz(selectedSubject());

            show(new QuizPanel(
                session,
                () -> finish(session),
                this::showMenu
            ));

        } catch (EmptyQuizException e) {
            error(this, e);
        }
    }

    // Display completed quiz results
    private void finish(QuizSession session) {

        String summary = "Score: " + session.getScore()
                + " / " + session.getTotal();

        try {

            QuizResult result =
                manager.finishQuiz(session, studentId);

            summary += String.format(
                " (%.1f%%)", result.getPercentage()
            );

        } catch (QuestionBankFullException | DataFileException e) {

            error(this, e);
            summary += " (not saved)";
        }

        StringBuilder review = new StringBuilder();

        for (int i = 0; i < session.getTotal(); i++) {

            Question q = session.getQuestion(i);
            int answer = session.getAnswer(i);

            review.append(i + 1)
                  .append(". ")
                  .append(q.getText())
                  .append('\n');

            if (q.isCorrect(answer)) {

                review.append("Correct: ")
                      .append(q.getCorrectAnswerText());

            } else {

                review.append("Incorrect. ")
                      .append(explainer.explain(q, answer));
            }

            review.append("\n\n");
        }

        JPanel page = page("Quiz Completed");

        JPanel resultBody = new JPanel(
            new BorderLayout(15, 15)
        );

        resultBody.setOpaque(false);

        JLabel scoreLabel = new JLabel(
            summary, SwingConstants.CENTER
        );

        scoreLabel.setFont(Theme.TITLE_FONT);
        scoreLabel.setForeground(Theme.ACCENT);

        scoreLabel.setBorder(
            BorderFactory.createEmptyBorder(20, 10, 20, 10)
        );

        JTextArea reviewArea = textArea(review.toString());

        reviewArea.setBorder(
            BorderFactory.createEmptyBorder(20, 20, 20, 20)
        );

        resultBody.add(scoreLabel, BorderLayout.NORTH);
        resultBody.add(
            new JScrollPane(reviewArea),
            BorderLayout.CENTER
        );

        page.add(resultBody, BorderLayout.CENTER);

        page.add(
            button("Back to Learning Menu", this::showMenu),
            BorderLayout.SOUTH
        );

        show(page);
    }

    // Connect dashboard Flashcards button
    public void openFlashcards() {

        showMenu();
        startFlashcards();
    }

    // Start flashcards
    private void startFlashcards() {

        try {

            show(new FlashcardPanel(
                manager.getCardsBySubject(selectedSubject()),
                this::showMenu
            ));

        } catch (EmptyQuizException e) {
            error(this, e);
        }
    }

    // Student quiz history
    private void showHistory() {

        QuizResult[] list = manager.getResults(studentId);

        String[] columns = {
            "Date", "Subject", "Score", "Percentage"
        };

        JTable table = new JTable(new AbstractTableModel() {

            public int getRowCount() {
                return list.length;
            }

            public int getColumnCount() {
                return columns.length;
            }

            @Override
            public String getColumnName(int c) {
                return columns[c];
            }

            public Object getValueAt(int row, int c) {

                QuizResult r = list[list.length - 1 - row];

                if (c == 0) return r.getDate();
                if (c == 1) return r.getSubject();

                if (c == 2) {
                    return r.getScore() + " / " + r.getTotal();
                }

                return String.format("%.1f%%", r.getPercentage());
            }
        });

        table.setFont(Theme.BODY_FONT);
        table.setForeground(Theme.TEXT);
        table.setBackground(Theme.WHITE);
        table.setRowHeight(40);
        table.setFillsViewportHeight(true);

        table.setSelectionBackground(
            Theme.LIGHT_SAGE
        );

        table.setSelectionForeground(Theme.TEXT);

        table.getTableHeader().setFont(Theme.BUTTON_FONT);
        table.getTableHeader().setBackground(Theme.PRIMARY);
        table.getTableHeader().setForeground(Theme.WHITE);

        table.getTableHeader().setPreferredSize(
            new Dimension(0, 40)
        );

        JPanel page = page(
            list.length == 0
                ? "No Quiz Results Yet"
                : "My Quiz Results"
        );

        page.add(
            new JScrollPane(table),
            BorderLayout.CENTER
        );

        page.add(
            button("Back to Learning Menu", this::showMenu),
            BorderLayout.SOUTH
        );

        show(page);
    }

    // Shared GUI helpers
    static JPanel page(String heading) {

        JPanel panel = new JPanel(
            new BorderLayout(20, 20)
        );

        panel.setBackground(Theme.BACKGROUND);

        panel.setBorder(
            BorderFactory.createEmptyBorder(30, 30, 30, 30)
        );

        panel.add(title(heading), BorderLayout.NORTH);

        return panel;
    }

    static JLabel title(String text) {

        JLabel label = new JLabel(
            text, SwingConstants.CENTER
        );

        label.setFont(Theme.TITLE_FONT);
        label.setForeground(Theme.TEXT);

        return label;
    }

    static JButton button(String text, Runnable action) {

        JButton button = new JButton(text) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getModel().isPressed() ? Theme.PRIMARY : getModel().isRollover() ? Theme.HOVER : getBackground());
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        button.setBackground(Theme.ACCENT);
        button.setForeground(Theme.WHITE);
        button.setFont(Theme.BUTTON_FONT);
        button.setOpaque(false);
        button.setContentAreaFilled(false);
        button.setBorderPainted(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setPreferredSize(new Dimension(160, 40));

        button.addActionListener(e -> action.run());

        return button;
    }

    static JTextArea textArea(String text) {

        JTextArea area = new JTextArea(text);

        area.setEditable(false);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setFont(Theme.BODY_FONT);
        area.setForeground(Theme.TEXT);
        area.setBackground(Theme.WHITE);
        area.setCaretPosition(0);

        return area;
    }

    static void error(Component parent, Exception e) {

        JOptionPane.showMessageDialog(
            parent,
            e.getMessage(),
            "Error",
            JOptionPane.ERROR_MESSAGE
        );
    }
    private static class RoundedCard extends JPanel {
        RoundedCard(LayoutManager layout) {
            super(layout);
            setOpaque(false);
            setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));
        }
        @Override protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D p = (Graphics2D) g.create();
            p.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            p.setColor(Theme.WHITE);
            p.fillRoundRect(0, 0, getWidth()-1, getHeight()-1, 18, 18);
            p.setColor(Theme.BORDER);
            p.drawRoundRect(0, 0, getWidth()-1, getHeight()-1, 18, 18);
            p.dispose();
        }
    }

    private static class FeatureIcon implements Icon {
        private final String kind;
        FeatureIcon(String kind) { this.kind = kind; }
        public int getIconWidth() { return 38; }
        public int getIconHeight() { return 38; }
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D p = (Graphics2D) g.create();
            p.translate(x, y);
            p.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            p.setColor(Theme.LIGHT_SAGE);
            p.fillRoundRect(0, 0, 38, 38, 12, 12);
            p.setColor(Theme.ACCENT);
            p.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            switch (kind) {
                case "Start Quiz":
                    p.drawRoundRect(11, 8, 16, 22, 3, 3);
                    p.drawLine(15, 15, 23, 15); p.drawLine(15, 20, 23, 20); p.drawLine(15, 25, 20, 25); break;
                case "Flashcards":
                    p.drawRoundRect(8, 12, 18, 16, 3, 3);
                    p.drawLine(13, 8, 30, 8); p.drawLine(30, 8, 30, 24);
                    p.drawLine(13, 20, 21, 20); break;
                case "My Quiz Results":
                    p.drawLine(9, 29, 30, 29); p.drawRect(11, 21, 4, 8);
                    p.drawRect(18, 15, 4, 14); p.drawRect(25, 9, 4, 20); break;
                default:
                    p.drawRoundRect(9, 9, 20, 20, 4, 4);
                    p.drawLine(14, 19, 24, 19); p.drawLine(19, 14, 19, 24);
            }
            p.dispose();
        }
    }
}
