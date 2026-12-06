
package quiz;

import studysync.Theme;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.*;

public class FlashcardPanel extends JPanel {

    private final Flashcard[] cards;

    private int index = 0;
    private boolean front = true;

    private final JLabel status = new JLabel();
    private final JLabel sideLabel = new JLabel();
    private final JLabel hintLabel = new JLabel();

    private final JTextArea content = new JTextArea();
    private final JPanel flashcard = new JPanel();

    private final JProgressBar progressBar =
            new JProgressBar();

    private final Color answerColor =
            new Color(229, 244, 241);

    public FlashcardPanel(Flashcard[] cards, Runnable onBack) {

        this.cards = cards;

        setLayout(new BorderLayout(20, 20));
        setBackground(Theme.BACKGROUND);

        setBorder(
            BorderFactory.createEmptyBorder(30, 30, 30, 30)
        );

        // Handle empty flashcards safely
        if (cards == null || cards.length == 0) {

            add(new JLabel(
                "No flashcards available.",
                SwingConstants.CENTER
            ), BorderLayout.CENTER);

            add(
                QuizModulePanel.button("Back to Menu", onBack),
                BorderLayout.SOUTH
            );

            return;
        }

        // Header
        JPanel header = new JPanel();

        header.setLayout(
            new BoxLayout(header, BoxLayout.Y_AXIS)
        );

        header.setOpaque(false);

        JLabel heading = new JLabel("Study Flashcards");

        heading.setFont(Theme.TITLE_FONT);
        heading.setForeground(Theme.TEXT);

        JLabel subtitle = new JLabel(
            "Revise key concepts at your own pace."
        );

        subtitle.setFont(Theme.BODY_FONT);
        subtitle.setForeground(Theme.SECONDARY_TEXT);

        header.add(heading);
        header.add(Box.createVerticalStrut(8));
        header.add(subtitle);
        header.add(Box.createVerticalStrut(25));

        // Subject and card number
        JPanel progressInfo = new JPanel(
            new BorderLayout()
        );

        progressInfo.setOpaque(false);

        JLabel subjectLabel = new JLabel(
            cards[0].getSubject()
        );

        subjectLabel.setFont(Theme.HEADING_FONT);
        subjectLabel.setForeground(Theme.TEXT);

        status.setFont(Theme.BUTTON_FONT);
        status.setForeground(Theme.ACCENT);

        progressInfo.add(
            subjectLabel, BorderLayout.WEST
        );

        progressInfo.add(
            status, BorderLayout.EAST
        );

        // Progress bar
        progressBar.setMinimum(0);
        progressBar.setMaximum(cards.length);

        progressBar.setForeground(Theme.ACCENT);

        progressBar.setBackground(
            new Color(203, 213, 225)
        );

        progressBar.setBorderPainted(false);

        progressBar.setPreferredSize(
            new Dimension(100, 12)
        );

        progressBar.setMaximumSize(
            new Dimension(Integer.MAX_VALUE, 12)
        );

        header.add(progressInfo);
        header.add(Box.createVerticalStrut(10));
        header.add(progressBar);

        add(header, BorderLayout.NORTH);

        // Main flashcard
        flashcard.setLayout(
            new BorderLayout(20, 20)
        );

        flashcard.setBackground(Theme.WHITE);

        flashcard.setBorder(
            BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(
                    new Color(203, 213, 225)
                ),
                BorderFactory.createEmptyBorder(
                    30, 30, 30, 30
                )
            )
        );

        // Question or answer label
        sideLabel.setHorizontalAlignment(
            SwingConstants.CENTER
        );

        sideLabel.setFont(Theme.BUTTON_FONT);
        sideLabel.setForeground(Theme.ACCENT);

        flashcard.add(
            sideLabel, BorderLayout.NORTH
        );

        // Flashcard content
        content.setFont(
            new Font("Segoe UI", Font.BOLD, 24)
        );

        content.setForeground(Theme.TEXT);
        content.setEditable(false);
        content.setLineWrap(true);
        content.setWrapStyleWord(true);
        content.setFocusable(false);
        content.setOpaque(false);
        content.setColumns(25);

        JScrollPane scroll = new JScrollPane(content);

        scroll.setBorder(null);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);

        scroll.setHorizontalScrollBarPolicy(
            JScrollPane.HORIZONTAL_SCROLLBAR_NEVER
        );

        flashcard.add(scroll, BorderLayout.CENTER);

        // Flip instruction
        hintLabel.setHorizontalAlignment(
            SwingConstants.CENTER
        );

        hintLabel.setFont(Theme.BODY_FONT);
        hintLabel.setForeground(Theme.SECONDARY_TEXT);

        flashcard.add(
            hintLabel, BorderLayout.SOUTH
        );

        // Allow users to click the card to flip
        MouseAdapter flipListener = new MouseAdapter() {

            @Override
            public void mouseClicked(MouseEvent e) {
                flip();
            }
        };

        flashcard.addMouseListener(flipListener);
        content.addMouseListener(flipListener);
        sideLabel.addMouseListener(flipListener);
        hintLabel.addMouseListener(flipListener);
        scroll.getViewport().addMouseListener(flipListener);

        flashcard.setCursor(
            new Cursor(Cursor.HAND_CURSOR)
        );

        content.setCursor(
            new Cursor(Cursor.HAND_CURSOR)
        );

        add(flashcard, BorderLayout.CENTER);

        // Navigation section
        JPanel footer = new JPanel(
            new BorderLayout(10, 15)
        );

        footer.setOpaque(false);

        JPanel buttons = new JPanel(
            new GridLayout(1, 3, 15, 0)
        );

        buttons.setOpaque(false);

        JButton previousButton =
            Theme.createButton("Previous");

        previousButton.setBackground(Theme.SELECTED);

        previousButton.addActionListener(
            e -> move(-1)
        );

        JButton flipButton =
            Theme.createButton("Flip Card");

        flipButton.addActionListener(
            e -> flip()
        );

        JButton nextButton =
            Theme.createButton("Next");

        nextButton.setBackground(Theme.SELECTED);

        nextButton.addActionListener(
            e -> move(1)
        );

        buttons.add(previousButton);
        buttons.add(flipButton);
        buttons.add(nextButton);

        JButton backButton =
            Theme.createButton("Back to Learning Menu");

        backButton.setBackground(Theme.PRIMARY);

        backButton.addActionListener(
            e -> onBack.run()
        );

        footer.add(buttons, BorderLayout.NORTH);
        footer.add(backButton, BorderLayout.SOUTH);

        add(footer, BorderLayout.SOUTH);

        refresh();
    }

    // Move to previous or next flashcard
    private void move(int step) {

        index = (index + step + cards.length)
                % cards.length;

        front = true;

        refresh();
    }

    // Flip between question and answer
    private void flip() {

        front = !front;

        refresh();
    }

    // Update flashcard appearance
    private void refresh() {

        status.setText(
            "Card " + (index + 1)
            + " of " + cards.length
        );

        progressBar.setValue(index + 1);

        sideLabel.setText(
            front ? "QUESTION" : "ANSWER"
        );

        content.setText(
            front
                ? cards[index].getFront()
                : cards[index].getBack()
        );

        content.setCaretPosition(0);

        flashcard.setBackground(
            front ? Theme.WHITE : answerColor
        );

        hintLabel.setText(
            front
                ? "Click the card to reveal the answer"
                : "Click the card to view the question"
        );

        revalidate();
        repaint();
    }
}
