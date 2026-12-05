package quiz;

import java.awt.BorderLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import javax.swing.SwingConstants;

/** Flip through flashcards. */
public class FlashcardPanel extends JPanel {
    private final Flashcard[] cards;
    private int index = 0;
    private boolean front = true;
    private final JLabel status = new JLabel("", SwingConstants.CENTER);
    private final JTextArea content = QuizModulePanel.textArea("");

    public FlashcardPanel(Flashcard[] cards, Runnable onBack) {
        this.cards = cards;
        setLayout(new BorderLayout());
        JPanel page = QuizModulePanel.page("Flashcards - " + cards[0].getSubject());
        JPanel middle = new JPanel(new BorderLayout(5, 5));
        middle.add(status, BorderLayout.NORTH);
        content.setFont(content.getFont().deriveFont(22f));
        middle.add(content);
        page.add(middle);
        JPanel buttons = new JPanel();
        buttons.add(QuizModulePanel.button("Previous", () -> move(-1)));
        buttons.add(QuizModulePanel.button("Flip", () -> { front = !front; refresh(); }));
        buttons.add(QuizModulePanel.button("Next", () -> move(1)));
        buttons.add(QuizModulePanel.button("Back to Menu", onBack));
        page.add(buttons, BorderLayout.SOUTH);
        add(page);
        refresh();
    }

    private void move(int step) {
        index = (index + step + cards.length) % cards.length;
        front = true;
        refresh();
    }

    private void refresh() {
        status.setText("Card " + (index + 1) + " of " + cards.length
                + (front ? " (front)" : " (back)"));
        content.setText(front ? cards[index].getFront() : cards[index].getBack());
    }
}
