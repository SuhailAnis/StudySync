package analytics;

import javax.swing.*;
import java.awt.*;
import studysync.Theme;

public class AnalyticsPanel extends JPanel {
    private final PerformanceAnalyzer analyzer;
    private static final Color SOFT = Color.decode("#D9E7DE");
    private static final Color BORDER = Color.decode("#D1DED5");
    private static final Color WARNING = Color.decode("#A64040");
    private final JLabel averageLabel = new JLabel();
    private final JLabel quizCountLabel = new JLabel();
    private final JLabel completedLabel = new JLabel();
    private final JLabel pendingLabel = new JLabel();
    private final JLabel overdueLabel = new JLabel();
    private final JLabel weakestLabel = new JLabel();
    private final JLabel percentageLabel = new JLabel();
    private final JLabel summaryLabel = new JLabel();
    private final JLabel messageLabel = new JLabel();
    private final JProgressBar progressBar = new JProgressBar(0, 100) {
        @Override protected void paintComponent(Graphics g) {
            Graphics2D p = (Graphics2D) g.create();
            p.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth(), h = getHeight();
            p.setColor(SOFT);
            p.fillRoundRect(0, 0, w, h, h, h);
            p.clip(new java.awt.geom.RoundRectangle2D.Float(0, 0, w, h, h, h));
            p.setColor(Theme.ACCENT);
            p.fillRect(0, 0, (int)Math.round(w * getPercentComplete()), h);
            p.dispose();
        }
    };

    public AnalyticsPanel(PerformanceAnalyzer analyzer) {
        this.analyzer = analyzer;
        setLayout(new BorderLayout(16, 16));
        setBackground(Theme.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(24, 26, 24, 26));

        JPanel header = new JPanel(new GridLayout(2, 1, 0, 5));
        header.setOpaque(false);
        header.add(label("Performance Analytics", Theme.TITLE_FONT, Theme.TEXT));
        header.add(label("Track your learning performance and study progress.", Theme.BODY_FONT, Theme.SECONDARY_TEXT));
        add(header, BorderLayout.NORTH);

        JPanel cards = new JPanel(new GridLayout(3, 2, 12, 12));
        cards.setOpaque(false);
        cards.add(createCard("Average Quiz Score", averageLabel, 0));
        cards.add(createCard("Quizzes Completed", quizCountLabel, 1));
        cards.add(createCard("Tasks Completed", completedLabel, 2));
        cards.add(createCard("Pending Tasks", pendingLabel, 3));
        cards.add(createCard("Overdue Tasks", overdueLabel, 4));
        cards.add(createCard("Weakest Subject", weakestLabel, 5));
        weakestLabel.setFont(Theme.HEADING_FONT);

        JPanel progressPanel = new RoundedPanel(new BorderLayout(8, 8));
        progressPanel.setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));
        JPanel progressHeader = new JPanel(new BorderLayout());
        progressHeader.setOpaque(false);
        progressHeader.add(label("Task Completion", Theme.HEADING_FONT, Theme.TEXT), BorderLayout.WEST);
        percentageLabel.setFont(Theme.HEADING_FONT);
        percentageLabel.setForeground(Theme.ACCENT);
        progressHeader.add(percentageLabel, BorderLayout.EAST);
        progressPanel.add(progressHeader, BorderLayout.NORTH);
        JPanel details = new JPanel(new BorderLayout(0, 8));
        details.setOpaque(false);
        summaryLabel.setFont(Theme.BODY_FONT);
        summaryLabel.setForeground(Theme.SECONDARY_TEXT);
        details.add(summaryLabel, BorderLayout.NORTH);
        progressBar.setOpaque(false);
        progressBar.setBorderPainted(false);
        progressBar.setPreferredSize(new Dimension(100, 14));
        details.add(progressBar, BorderLayout.CENTER);
        messageLabel.setFont(Theme.BODY_FONT);
        messageLabel.setForeground(Theme.ACCENT);
        details.add(messageLabel, BorderLayout.SOUTH);
        progressPanel.add(details, BorderLayout.CENTER);

        JPanel content = new JPanel(new BorderLayout(12, 12));
        content.setOpaque(false);
        content.add(cards, BorderLayout.CENTER);
        content.add(progressPanel, BorderLayout.SOUTH);
        JScrollPane scroll = new JScrollPane(content);
        scroll.setBorder(null);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        add(scroll, BorderLayout.CENTER);

        JButton refreshButton = new JButton("Refresh Analytics", new Symbol(6, Color.WHITE, false)) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D p = (Graphics2D) g.create();
                p.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                p.setColor(getModel().isPressed() ? Theme.PRIMARY : Theme.ACCENT);
                p.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                if (isFocusOwner()) {
                    p.setColor(Color.WHITE);
                    p.drawRoundRect(3, 3, getWidth()-7, getHeight()-7, 9, 9);
                }
                p.dispose();
                super.paintComponent(g);
            }
        };
        refreshButton.setContentAreaFilled(false);
        refreshButton.setBorderPainted(false);
        refreshButton.setFocusPainted(false);
        refreshButton.setOpaque(false);
        refreshButton.setForeground(Theme.WHITE);
        refreshButton.setFont(Theme.BUTTON_FONT);
        refreshButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        refreshButton.setPreferredSize(new Dimension(190, 42));
        refreshButton.addActionListener(e -> refreshAnalytics());
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        footer.setOpaque(false);
        footer.add(refreshButton);
        add(footer, BorderLayout.SOUTH);
        refreshAnalytics();
    }

    private JLabel label(String text, Font font, Color color) {
        JLabel l = new JLabel(text);
        l.setFont(font);
        l.setForeground(color);
        return l;
    }

    private JPanel createCard(String title, JLabel value, int icon) {
        JPanel card = new RoundedPanel(new BorderLayout(8, 5));
        card.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));
        card.setPreferredSize(new Dimension(250, 100));
        JPanel top = new JPanel(new BorderLayout(10, 0));
        top.setOpaque(false);
        top.add(new JLabel(new Symbol(icon, Theme.ACCENT, true)), BorderLayout.WEST);
        top.add(label(title, Theme.BUTTON_FONT, Theme.SECONDARY_TEXT), BorderLayout.CENTER);
        card.add(top, BorderLayout.NORTH);
        value.setFont(Theme.TITLE_FONT);
        value.setForeground(Theme.ACCENT);
        card.add(value, BorderLayout.CENTER);
        return card;
    }

    public void refreshAnalytics() {
        int quizCount = analyzer.getQuizCount();
        double average = analyzer.getAverageQuizScore();
        int completed = analyzer.getCompletedTaskCount();
        int pending = analyzer.getPendingTaskCount();
        int overdue = analyzer.getOverdueTaskCount();
        int progress = (int)Math.round(analyzer.getProgressPercentage());
        averageLabel.setText(quizCount == 0 ? "N/A" : String.format("%.1f%%", average));
        quizCountLabel.setText(String.valueOf(quizCount));
        completedLabel.setText(String.valueOf(completed));
        pendingLabel.setText(String.valueOf(pending));
        overdueLabel.setText(String.valueOf(overdue));
        overdueLabel.setForeground(overdue > 0 ? WARNING : Theme.ACCENT);
        String weakest = analyzer.getWeakestSubject();
        weakestLabel.setText(weakest);
        weakestLabel.setToolTipText(weakest);
        progressBar.setValue(progress);
        percentageLabel.setText(progress + "%");
        progressBar.getAccessibleContext().setAccessibleName("Task completion: " + progress + "%");
        int total = completed + pending;
        summaryLabel.setText(completed + " of " + total + " tasks completed");
        messageLabel.setText(total == 0 ? "Add a study task to start tracking progress." : pending == 0 ? "All study tasks completed." : pending + " study task(s) remaining.");
        revalidate();
        repaint();
    }

    private static class RoundedPanel extends JPanel {
        RoundedPanel(LayoutManager layout) { super(layout); setOpaque(false); }
        @Override protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D p = (Graphics2D)g.create();
            p.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            p.setColor(Theme.WHITE);
            p.fillRoundRect(0, 0, getWidth()-1, getHeight()-1, 16, 16);
            p.setColor(BORDER);
            p.drawRoundRect(0, 0, getWidth()-1, getHeight()-1, 16, 16);
            p.dispose();
        }
    }

    private static class Symbol implements Icon {
        private final int type;
        private final Color color;
        private final boolean tile;
        Symbol(int type, Color color, boolean tile) { this.type=type; this.color=color; this.tile=tile; }
        public int getIconWidth() { return tile ? 34 : 20; }
        public int getIconHeight() { return tile ? 34 : 20; }
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D p=(Graphics2D)g.create();
            p.translate(x,y);
            p.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            if(tile) { p.setColor(SOFT); p.fillRoundRect(0,0,34,34,9,9); p.translate(7,7); }
            p.setColor(color);
            p.setStroke(new BasicStroke(1.7f,BasicStroke.CAP_ROUND,BasicStroke.JOIN_ROUND));
            switch(type) {
                case 0: p.drawLine(2,18,18,18); p.drawRect(3,11,3,7); p.drawRect(8,7,3,11); p.drawRect(13,2,3,16); break;
                case 1: p.drawRoundRect(4,3,12,15,3,3); p.drawRoundRect(7,1,6,4,2,2); p.drawLine(7,11,9,13); p.drawLine(9,13,13,8); break;
                case 2: p.drawOval(2,2,16,16); p.drawLine(6,10,9,13); p.drawLine(9,13,14,7); break;
                case 3: p.drawOval(2,2,16,16); p.drawLine(10,5,10,10); p.drawLine(10,10,14,12); break;
                case 4: p.drawRoundRect(2,4,16,14,3,3); p.drawLine(2,8,18,8); p.drawLine(6,2,6,6); p.drawLine(14,2,14,6); p.drawLine(10,10,10,13); p.fillOval(9,15,2,2); break;
                case 5: p.drawRoundRect(2,3,8,14,2,2); p.drawRoundRect(10,3,8,14,2,2); p.drawLine(5,7,7,7); p.drawLine(13,7,15,7); break;
                default: p.drawArc(3,3,14,14,40,300); p.drawLine(17,2,17,8); p.drawLine(17,8,11,8); break;
            }
            p.dispose();
        }
    }
}
