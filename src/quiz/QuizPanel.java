package quiz;

import studysync.Theme;
import java.awt.*;
import javax.swing.*;

public class QuizPanel extends JPanel {
    private final QuizSession session;
    private final Runnable onFinish, onQuit;
    private JRadioButton[] choices;

    public QuizPanel(QuizSession session, Runnable onFinish, Runnable onQuit) {
        this.session = session;
        this.onFinish = onFinish;
        this.onQuit = onQuit;
        setLayout(new BorderLayout());
        setBackground(Theme.BACKGROUND);
        showQuestion();
    }

    private void showQuestion() {
        removeAll();
        Question q = session.getCurrentQuestion();
        JPanel page = new JPanel(new BorderLayout(18, 18));
        page.setBackground(Theme.BACKGROUND);
        page.setBorder(BorderFactory.createEmptyBorder(25, 30, 25, 30));
        JPanel header = new JPanel();
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setOpaque(false);
        JLabel heading = new JLabel(session.getSubject());
        heading.setFont(Theme.TITLE_FONT);
        heading.setForeground(Theme.TEXT);
        JLabel subtitle = new JLabel("Test your knowledge and improve your skills.");
        subtitle.setFont(Theme.BODY_FONT);
        subtitle.setForeground(Theme.SECONDARY_TEXT);
        heading.setAlignmentX(LEFT_ALIGNMENT);
        subtitle.setAlignmentX(LEFT_ALIGNMENT);
        header.add(heading);
        header.add(Box.createVerticalStrut(8));
        header.add(subtitle);
        header.add(Box.createVerticalStrut(18));
        JPanel progressInfo = new JPanel(new BorderLayout());
        progressInfo.setOpaque(false);
        progressInfo.setAlignmentX(LEFT_ALIGNMENT);
        int answered = session.getCurrentNumber() - 1;
        int percentage = answered * 100 / session.getTotal();
        JLabel number = new JLabel("Question " + session.getCurrentNumber() + " of " + session.getTotal());
        JLabel percent = new JLabel(percentage + "% answered");
        number.setFont(Theme.BUTTON_FONT);
        number.setForeground(Theme.TEXT);
        percent.setFont(Theme.BUTTON_FONT);
        percent.setForeground(Theme.ACCENT);
        progressInfo.add(number, BorderLayout.WEST);
        progressInfo.add(percent, BorderLayout.EAST);
        header.add(progressInfo);
        header.add(Box.createVerticalStrut(8));
        JProgressBar progress = new JProgressBar(0, 100);
        progress.setValue(percentage);
        progress.setForeground(Theme.ACCENT);
        progress.setBackground(Theme.LIGHT_SAGE);
        progress.setBorderPainted(false);
        progress.setPreferredSize(new Dimension(100, 12));
        progress.setMaximumSize(new Dimension(Integer.MAX_VALUE, 12));
        progress.setAlignmentX(LEFT_ALIGNMENT);
        header.add(progress);
        page.add(header, BorderLayout.NORTH);

        JPanel card = new JPanel(new BorderLayout(15, 15)) {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                paintRounded(g, getWidth(), getHeight(), Theme.WHITE, Theme.BORDER);
            }
        };
        card.setOpaque(false);
        card.setBorder(BorderFactory.createEmptyBorder(22, 24, 22, 24));
        JPanel body = new JPanel();
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.setBackground(Theme.WHITE);
        String[] options = q.getOptions();
        JLabel type = new JLabel(options.length == 2 ? "TRUE OR FALSE" : "MULTIPLE CHOICE");
        type.setFont(Theme.BUTTON_FONT);
        type.setForeground(Theme.ACCENT);
        type.setAlignmentX(LEFT_ALIGNMENT);
        body.add(type);
        body.add(Box.createVerticalStrut(12));
        JTextArea question = new JTextArea(q.getText());
        question.setFont(Theme.HEADING_FONT);
        question.setForeground(Theme.TEXT);
        question.setBackground(Theme.WHITE);
        question.setEditable(false);
        question.setLineWrap(true);
        question.setWrapStyleWord(true);
        question.setFocusable(false);
        question.setAlignmentX(LEFT_ALIGNMENT);
        body.add(question);
        body.add(Box.createVerticalStrut(16));
        JLabel instruction = new JLabel("Select one answer below.");
        instruction.setFont(Theme.BODY_FONT);
        instruction.setForeground(Theme.SECONDARY_TEXT);
        instruction.setAlignmentX(LEFT_ALIGNMENT);
        body.add(instruction);
        body.add(Box.createVerticalStrut(12));
        choices = new JRadioButton[options.length];
        ButtonGroup group = new ButtonGroup();
        for (int i = 0; i < options.length; i++) {
            JRadioButton choice = new JRadioButton(options[i]) {
                @Override protected void paintComponent(Graphics g) {
                    paintRounded(g, getWidth(), getHeight(), isSelected() ? Theme.LIGHT_SAGE : Theme.BACKGROUND,
                        isSelected() || hasFocus() ? Theme.ACCENT : Theme.BORDER);
                    super.paintComponent(g);
                }
            };
            choice.setOpaque(false);
            choice.setFont(Theme.BODY_FONT);
            choice.setForeground(Theme.TEXT);
            choice.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));
            choice.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            choice.setPreferredSize(new Dimension(400, 52));
            choice.setMaximumSize(new Dimension(Integer.MAX_VALUE, 52));
            choice.setAlignmentX(LEFT_ALIGNMENT);
            choice.addItemListener(e -> choice.repaint());
            choices[i] = choice;
            group.add(choice);
            body.add(choice);
            body.add(Box.createVerticalStrut(10));
        }
        JScrollPane scroll = new JScrollPane(body);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(Theme.WHITE);
        scroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        card.add(scroll, BorderLayout.CENTER);
        JPanel buttons = new JPanel(new BorderLayout());
        buttons.setOpaque(false);
        JButton quit = roundedButton("Quit Quiz", false);
        quit.addActionListener(e -> quitQuiz());
        JButton next = roundedButton(session.getCurrentNumber() == session.getTotal() ? "Submit Quiz" : "Next Question", true);
        next.addActionListener(e -> next());
        buttons.add(quit, BorderLayout.WEST);
        buttons.add(next, BorderLayout.EAST);
        card.add(buttons, BorderLayout.SOUTH);
        page.add(card, BorderLayout.CENTER);
        add(page);
        revalidate();
        repaint();
    }

    private static void paintRounded(Graphics g, int w, int h, Color fill, Color border) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(fill);
        g2.fillRoundRect(0, 0, w - 1, h - 1, 14, 14);
        g2.setColor(border);
        g2.drawRoundRect(0, 0, w - 1, h - 1, 14, 14);
        g2.dispose();
    }

    private JButton roundedButton(String text, boolean primary) {
        JButton button = new JButton(text) {
            @Override protected void paintComponent(Graphics g) {
                Color fill = primary ? (getModel().isPressed() ? Theme.HOVER : Theme.ACCENT) : Theme.LIGHT_SAGE;
                paintRounded(g, getWidth(), getHeight(), fill, Theme.ACCENT);
                super.paintComponent(g);
            }
        };
        button.setContentAreaFilled(false);
        button.setOpaque(false);
        button.setBorderPainted(false);
        button.setFont(Theme.BUTTON_FONT);
        button.setForeground(primary ? Theme.WHITE : Theme.TEXT);
        button.setPreferredSize(new Dimension(160, 42));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return button;
    }

    private void quitQuiz() {
        int result = JOptionPane.showConfirmDialog(this,
            "Are you sure you want to quit?\nYour current quiz progress will be lost.",
            "Quit Quiz", JOptionPane.YES_NO_OPTION);
        if (result == JOptionPane.YES_OPTION) onQuit.run();
    }

    private void next() {
        int selected = -1;
        for (int i = 0; i < choices.length; i++) {
            if (choices[i].isSelected()) { selected = i; break; }
        }
        try {
            session.answerCurrent(selected);
        } catch (NoAnswerSelectedException e) {
            QuizModulePanel.error(this, e);
            return;
        }
        if (session.isFinished()) onFinish.run();
        else showQuestion();
    }
}
