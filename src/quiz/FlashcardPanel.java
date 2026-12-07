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
    private final JLabel sideLabel = new JLabel("", SwingConstants.CENTER);
    private final JLabel hintLabel = new JLabel("", SwingConstants.CENTER);
    private final JTextPane content = new JTextPane();
    private final JPanel flashcard = new JPanel(new BorderLayout(15, 15)) {
        @Override protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D a = (Graphics2D) g.create();
            a.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            a.setColor(getBackground());
            a.fillRoundRect(0, 0, getWidth()-1, getHeight()-1, 20, 20);
            a.setColor(Color.decode("#D1DED5"));
            a.drawRoundRect(0, 0, getWidth()-1, getHeight()-1, 20, 20);
            a.dispose();
        }
    };
    private final JProgressBar progressBar = new JProgressBar();
    private final Color answerColor = Color.decode("#DCE9DF");

    public FlashcardPanel(Flashcard[] cards, Runnable onBack) {
        this.cards = cards;
        setLayout(new BorderLayout(20, 20));
        setBackground(Theme.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(25, 30, 25, 30));
        if (cards == null || cards.length == 0) {
            add(new JLabel("No flashcards available.", SwingConstants.CENTER), BorderLayout.CENTER);
            add(button("Back to Menu", Theme.PRIMARY, Theme.WHITE, onBack), BorderLayout.SOUTH);
            return;
        }
        JPanel header = new JPanel();
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setOpaque(false);
        JLabel heading = new JLabel("Study Flashcards");
        heading.setFont(Theme.TITLE_FONT);
        heading.setForeground(Theme.TEXT);
        JLabel subtitle = new JLabel("Revise key concepts at your own pace.");
        subtitle.setFont(Theme.BODY_FONT);
        subtitle.setForeground(Theme.SECONDARY_TEXT);
        JPanel progressInfo = new JPanel(new BorderLayout());
        progressInfo.setOpaque(false);
        JLabel subject = new JLabel(cards[0].getSubject());
        subject.setFont(Theme.HEADING_FONT);
        subject.setForeground(Theme.TEXT);
        status.setFont(Theme.BUTTON_FONT);
        status.setForeground(Theme.ACCENT);
        progressInfo.add(subject, BorderLayout.WEST);
        progressInfo.add(status, BorderLayout.EAST);
        progressBar.setMinimum(0);
        progressBar.setMaximum(cards.length);
        progressBar.setForeground(Theme.ACCENT);
        progressBar.setBackground(answerColor);
        progressBar.setBorderPainted(false);
        progressBar.setPreferredSize(new Dimension(100, 12));
        progressBar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 12));
        header.add(heading);
        header.add(Box.createVerticalStrut(8));
        header.add(subtitle);
        header.add(Box.createVerticalStrut(20));
        header.add(progressInfo);
        header.add(Box.createVerticalStrut(10));
        header.add(progressBar);
        for (Component c : header.getComponents()) {
            if (c instanceof JComponent) ((JComponent)c).setAlignmentX(Component.LEFT_ALIGNMENT);
        }
        add(header, BorderLayout.NORTH);

        flashcard.setOpaque(false);
        flashcard.setBorder(BorderFactory.createEmptyBorder(25, 30, 25, 30));
        sideLabel.setFont(Theme.BUTTON_FONT);
        sideLabel.setForeground(Theme.ACCENT);
        flashcard.add(sideLabel, BorderLayout.NORTH);
        content.setEditable(false);
        content.setFocusable(false);
        content.setOpaque(false);
        content.setBorder(null);
        // GridBagLayout centres short text vertically; long text can scroll.
        JPanel centre = new JPanel(new GridBagLayout());
        centre.setOpaque(false);
        GridBagConstraints gc = new GridBagConstraints();
        gc.weightx = 1;
        gc.fill = GridBagConstraints.HORIZONTAL;
        centre.add(content, gc);
        JScrollPane scroll = new JScrollPane();
        scroll.setBorder(null);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        // A scrollable wrapper tracks viewport width and centres short content.
        scroll.setViewportView(new CardBody(centre));
        flashcard.add(scroll, BorderLayout.CENTER);
        hintLabel.setFont(Theme.BODY_FONT);
        hintLabel.setForeground(Theme.SECONDARY_TEXT);
        flashcard.add(hintLabel, BorderLayout.SOUTH);
        MouseAdapter listener = new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) { flip(); }
        };
        for (Component c : new Component[]{flashcard, content, centre, sideLabel, hintLabel, scroll.getViewport(), scroll.getViewport().getView()}) {
            c.addMouseListener(listener);
            c.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        }
        add(flashcard, BorderLayout.CENTER);
        JPanel footer = new JPanel(new BorderLayout(10, 15));
        footer.setOpaque(false);
        JPanel buttons = new JPanel(new GridLayout(1, 3, 15, 0));
        buttons.setOpaque(false);
        buttons.add(button("Previous", answerColor, Theme.TEXT, () -> move(-1)));
        buttons.add(button("Flip Card", Theme.ACCENT, Theme.WHITE, this::flip));
        buttons.add(button("Next", answerColor, Theme.TEXT, () -> move(1)));
        footer.add(buttons, BorderLayout.NORTH);
        footer.add(button("Back to Learning Menu", Theme.PRIMARY, Theme.WHITE, onBack), BorderLayout.SOUTH);
        add(footer, BorderLayout.SOUTH);
        refresh();
    }

    private class CardBody extends JPanel implements Scrollable {
        CardBody(JPanel centre) { super(new BorderLayout()); setOpaque(false); add(centre); }
        @Override public Dimension getPreferredScrollableViewportSize() { return getPreferredSize(); }
        @Override public int getScrollableUnitIncrement(Rectangle r, int o, int d) { return 16; }
        @Override public int getScrollableBlockIncrement(Rectangle r, int o, int d) { return Math.max(16, r.height-16); }
        @Override public boolean getScrollableTracksViewportWidth() { return true; }
        @Override public boolean getScrollableTracksViewportHeight() {
            return getParent() instanceof JViewport && getPreferredSize().height <= getParent().getHeight();
        }
        @Override public Dimension getPreferredSize() {
            int width = getParent() instanceof JViewport ? Math.max(1, getParent().getWidth()) : 400;
            content.setSize(width, Short.MAX_VALUE);
            return new Dimension(width, content.getPreferredSize().height + 12);
        }
    }

    private JButton button(String text, Color bg, Color fg, Runnable action) {
        JButton b = new JButton(text) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D a = (Graphics2D)g.create();
                a.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                a.setColor(getModel().isPressed() ? bg.darker() : bg);
                a.fillRoundRect(0, 0, getWidth()-1, getHeight()-1, 12, 12);
                if (isFocusOwner()) {
                    a.setColor(fg);
                    a.drawRoundRect(3, 3, getWidth()-7, getHeight()-7, 9, 9);
                }
                a.dispose();
                super.paintComponent(g);
            }
        };
        b.setContentAreaFilled(false);
        b.setOpaque(false);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setForeground(fg);
        b.setFont(Theme.BUTTON_FONT);
        b.setPreferredSize(new Dimension(160, 42));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.addActionListener(e -> action.run());
        return b;
    }
    private void move(int step) {
        index = (index + step + cards.length) % cards.length;
        front = true;
        refresh();
    }
    private void flip() { front = !front; refresh(); }
    private void refresh() {
        status.setText("Card " + (index + 1) + " of " + cards.length);
        progressBar.setValue(index + 1);
        sideLabel.setText(front ? "QUESTION" : "ANSWER");
        content.setText(front ? cards[index].getFront() : cards[index].getBack());
        javax.swing.text.SimpleAttributeSet style = new javax.swing.text.SimpleAttributeSet();
        javax.swing.text.StyleConstants.setAlignment(style, javax.swing.text.StyleConstants.ALIGN_CENTER);
        javax.swing.text.StyleConstants.setFontFamily(style, "Segoe UI");
        javax.swing.text.StyleConstants.setFontSize(style, front ? 24 : 21);
        javax.swing.text.StyleConstants.setBold(style, front);
        javax.swing.text.StyleConstants.setForeground(style, Theme.TEXT);
        content.getStyledDocument().setParagraphAttributes(0, content.getDocument().getLength(), style, false);
        content.getStyledDocument().setCharacterAttributes(0, content.getDocument().getLength(), style, false);
        content.setCaretPosition(0);
        flashcard.setBackground(front ? Theme.WHITE : answerColor);
        hintLabel.setText(front ? "Click the card to reveal the answer" : "Click the card to view the question");
        revalidate();
        repaint();
    }
}
