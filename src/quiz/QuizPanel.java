
package quiz;

import studysync.Theme;
import java.awt.*;
import javax.swing.*;

public class QuizPanel extends JPanel {

    private final QuizSession session;
    private final Runnable onFinish;
    private final Runnable onQuit;

    private JRadioButton[] choices;

    private final Color selectedColor =
            new Color(229, 244, 241);

    private final Color normalColor =
            new Color(248, 250, 252);

    private final Color borderColor =
            new Color(203, 213, 225);

    public QuizPanel(QuizSession session,
                     Runnable onFinish,
                     Runnable onQuit) {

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

        JPanel page = new JPanel(new BorderLayout(20, 20));

        page.setBackground(Theme.BACKGROUND);

        page.setBorder(
            BorderFactory.createEmptyBorder(30, 30, 30, 30)
        );

        // Header
        JPanel header = new JPanel();

        header.setLayout(
            new BoxLayout(header, BoxLayout.Y_AXIS)
        );

        header.setOpaque(false);

        JLabel heading = new JLabel(session.getSubject());

        heading.setFont(Theme.TITLE_FONT);
        heading.setForeground(Theme.TEXT);

        JLabel subtitle = new JLabel(
            "Test your knowledge and improve your skills."
        );

        subtitle.setFont(Theme.BODY_FONT);
        subtitle.setForeground(Theme.SECONDARY_TEXT);

        header.add(heading);
        header.add(Box.createVerticalStrut(8));
        header.add(subtitle);
        header.add(Box.createVerticalStrut(25));

        // Quiz progress
        JPanel progressInfo = new JPanel(new BorderLayout());

        progressInfo.setOpaque(false);

        JLabel questionNumber = new JLabel(
            "Question " + session.getCurrentNumber()
            + " of " + session.getTotal()
        );

        questionNumber.setFont(Theme.BUTTON_FONT);
        questionNumber.setForeground(Theme.TEXT);

        int percentage = session.getCurrentNumber()
                * 100 / session.getTotal();

        JLabel percentageLabel = new JLabel(
            percentage + "%"
        );

        percentageLabel.setFont(Theme.BUTTON_FONT);
        percentageLabel.setForeground(Theme.ACCENT);

        progressInfo.add(
            questionNumber, BorderLayout.WEST
        );

        progressInfo.add(
            percentageLabel, BorderLayout.EAST
        );

        JProgressBar progressBar = new JProgressBar(0, 100);

        progressBar.setValue(percentage);
        progressBar.setForeground(Theme.ACCENT);
        progressBar.setBackground(borderColor);
        progressBar.setBorderPainted(false);

        progressBar.setPreferredSize(
            new Dimension(100, 12)
        );

        progressBar.setMaximumSize(
            new Dimension(Integer.MAX_VALUE, 12)
        );

        header.add(progressInfo);
        header.add(Box.createVerticalStrut(8));
        header.add(progressBar);

        page.add(header, BorderLayout.NORTH);

        // Main question card
        JPanel card = new JPanel(new BorderLayout(15, 20));

        card.setBackground(Theme.WHITE);

        card.setBorder(
            BorderFactory.createEmptyBorder(25, 25, 25, 25)
        );

        JPanel body = new JPanel();

        body.setLayout(
            new BoxLayout(body, BoxLayout.Y_AXIS)
        );

        body.setOpaque(false);

        String[] options = q.getOptions();

        JLabel questionType = new JLabel(
            options.length == 2
                ? "TRUE OR FALSE"
                : "MULTIPLE CHOICE"
        );

        questionType.setFont(Theme.BUTTON_FONT);
        questionType.setForeground(Theme.ACCENT);
        questionType.setAlignmentX(Component.LEFT_ALIGNMENT);

        body.add(questionType);
        body.add(Box.createVerticalStrut(15));

        // Question text
        JTextArea questionText = new JTextArea(q.getText());

        questionText.setFont(Theme.HEADING_FONT);
        questionText.setForeground(Theme.TEXT);
        questionText.setBackground(Theme.WHITE);

        questionText.setEditable(false);
        questionText.setLineWrap(true);
        questionText.setWrapStyleWord(true);
        questionText.setFocusable(false);
        questionText.setAlignmentX(Component.LEFT_ALIGNMENT);

        body.add(questionText);
        body.add(Box.createVerticalStrut(20));

        JLabel instruction = new JLabel(
            "Select one answer below."
        );

        instruction.setFont(Theme.BODY_FONT);
        instruction.setForeground(Theme.SECONDARY_TEXT);
        instruction.setAlignmentX(Component.LEFT_ALIGNMENT);

        body.add(instruction);
        body.add(Box.createVerticalStrut(15));

        // Answer options
        choices = new JRadioButton[options.length];

        ButtonGroup group = new ButtonGroup();

        for (int i = 0; i < options.length; i++) {

            JRadioButton choice = new JRadioButton(options[i]);

            choice.setFont(Theme.BODY_FONT);
            choice.setForeground(Theme.TEXT);
            choice.setBackground(normalColor);

            choice.setOpaque(true);
            choice.setFocusPainted(false);
            choice.setBorderPainted(true);

            choice.setCursor(
                new Cursor(Cursor.HAND_CURSOR)
            );

            choice.setBorder(
                BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(borderColor),
                    BorderFactory.createEmptyBorder(10, 15, 10, 15)
                )
            );

            choice.setPreferredSize(
                new Dimension(400, 55)
            );

            choice.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 55)
            );

            choice.setAlignmentX(Component.LEFT_ALIGNMENT);

            choice.addActionListener(
                e -> refreshChoices()
            );

            choices[i] = choice;

            group.add(choice);
            body.add(choice);
            body.add(Box.createVerticalStrut(12));
        }

        // Scrollable question content
        JScrollPane scroll = new JScrollPane(body);

        scroll.setBorder(null);
        scroll.getViewport().setBackground(Theme.WHITE);

        scroll.setHorizontalScrollBarPolicy(
            JScrollPane.HORIZONTAL_SCROLLBAR_NEVER
        );

        scroll.getVerticalScrollBar().setUnitIncrement(16);

        card.add(scroll, BorderLayout.CENTER);

        // Navigation buttons
        JPanel buttons = new JPanel(new BorderLayout());

        buttons.setOpaque(false);

        JButton quitButton = Theme.createButton("Quit Quiz");

        quitButton.setBackground(
            new Color(226, 232, 240)
        );

        quitButton.setForeground(Theme.TEXT);

        quitButton.addActionListener(e -> quitQuiz());

        boolean last =
            session.getCurrentNumber() == session.getTotal();

        JButton nextButton = Theme.createButton(
            last ? "Submit Quiz" : "Next Question"
        );

        nextButton.addActionListener(e -> next());

        buttons.add(quitButton, BorderLayout.WEST);
        buttons.add(nextButton, BorderLayout.EAST);

        card.add(buttons, BorderLayout.SOUTH);

        page.add(card, BorderLayout.CENTER);

        add(page);

        revalidate();
        repaint();
    }

    // Highlight the selected answer
    private void refreshChoices() {

        for (JRadioButton choice : choices) {

            boolean selected = choice.isSelected();

            choice.setBackground(
                selected ? selectedColor : normalColor
            );

            choice.setBorder(
                BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(
                        selected ? Theme.ACCENT : borderColor
                    ),
                    BorderFactory.createEmptyBorder(
                        10, 15, 10, 15
                    )
                )
            );
        }
    }

    // Confirm before quitting
    private void quitQuiz() {

        int result = JOptionPane.showConfirmDialog(
            this,
            "Are you sure you want to quit?\n"
            + "Your current quiz progress will be lost.",
            "Quit Quiz",
            JOptionPane.YES_NO_OPTION
        );

        if (result == JOptionPane.YES_OPTION) {
            onQuit.run();
        }
    }

    // Submit answer and continue
    private void next() {

        int selected = -1;

        for (int i = 0; i < choices.length; i++) {

            if (choices[i].isSelected()) {
                selected = i;
                break;
            }
        }

        try {

            session.answerCurrent(selected);

        } catch (NoAnswerSelectedException e) {

            QuizModulePanel.error(this, e);
            return;
        }

        if (session.isFinished()) {
            onFinish.run();
        } else {
            showQuestion();
        }
    }
}
