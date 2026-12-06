
package analytics;

import javax.swing.*;
import java.awt.*;
import studysync.Theme;

public class AnalyticsPanel extends JPanel {

    private final PerformanceAnalyzer analyzer;

    private final JLabel averageLabel = new JLabel();
    private final JLabel quizCountLabel = new JLabel();
    private final JLabel completedLabel = new JLabel();
    private final JLabel pendingLabel = new JLabel();
    private final JLabel overdueLabel = new JLabel();
    private final JLabel weakestLabel = new JLabel();

    private final JProgressBar progressBar =
            new JProgressBar(0, 100);

    public AnalyticsPanel(PerformanceAnalyzer analyzer) {

        this.analyzer = analyzer;

        setLayout(new BorderLayout(20, 20));
        setBackground(Theme.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(
                30, 30, 30, 30));

        // Page header

        JPanel header = new JPanel(new GridLayout(2, 1, 0, 5));
        header.setOpaque(false);

        JLabel title = new JLabel("Performance Analytics");
        title.setFont(Theme.TITLE_FONT);
        title.setForeground(Theme.TEXT);

        JLabel subtitle = new JLabel(
                "Track your learning performance and study progress.");
        subtitle.setFont(Theme.BODY_FONT);
        subtitle.setForeground(Theme.SECONDARY_TEXT);

        header.add(title);
        header.add(subtitle);

        // Statistics cards

        JPanel cards = new JPanel(new GridLayout(3, 2, 20, 20));
        cards.setOpaque(false);

        cards.add(createCard("Average Quiz Score", averageLabel));
        cards.add(createCard("Quizzes Completed", quizCountLabel));
        cards.add(createCard("Tasks Completed", completedLabel));
        cards.add(createCard("Pending Tasks", pendingLabel));
        cards.add(createCard("Overdue Tasks", overdueLabel));
        cards.add(createCard("Weakest Subject", weakestLabel));

        weakestLabel.setFont(Theme.BODY_FONT);
        overdueLabel.setForeground(new Color(180, 83, 9));

        // Task completion section

        JPanel progressPanel = new JPanel(new BorderLayout(10, 15));
        progressPanel.setBackground(Theme.WHITE);
        progressPanel.setBorder(
                BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel progressTitle = new JLabel("Task Completion");
        progressTitle.setFont(Theme.HEADING_FONT);
        progressTitle.setForeground(Theme.TEXT);

        progressBar.setStringPainted(true);
        progressBar.setForeground(Theme.ACCENT);
        progressBar.setBackground(Theme.BACKGROUND);
        progressBar.setFont(Theme.BUTTON_FONT);
        progressBar.setPreferredSize(new Dimension(100, 30));

        progressPanel.add(progressTitle, BorderLayout.NORTH);
        progressPanel.add(progressBar, BorderLayout.CENTER);

        // Main content

        JPanel content = new JPanel(new BorderLayout(20, 20));
        content.setOpaque(false);

        content.add(cards, BorderLayout.CENTER);
        content.add(progressPanel, BorderLayout.SOUTH);

        // Refresh button

        JButton refreshButton = Theme.createButton("Refresh Analytics");

        refreshButton.addActionListener(e -> refreshAnalytics());

        JPanel buttonPanel = new JPanel(
                new FlowLayout(FlowLayout.RIGHT));

        buttonPanel.setOpaque(false);
        buttonPanel.add(refreshButton);

        add(header, BorderLayout.NORTH);
        add(content, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);

        refreshAnalytics();
    }

    private JPanel createCard(String title, JLabel valueLabel) {

        JPanel card = new JPanel(new GridLayout(2, 1, 0, 10));

        card.setBackground(Theme.WHITE);
        card.setBorder(
                BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel titleLabel = new JLabel(title);

        titleLabel.setFont(Theme.HEADING_FONT);
        titleLabel.setForeground(Theme.SECONDARY_TEXT);

        valueLabel.setFont(Theme.TITLE_FONT);
        valueLabel.setForeground(Theme.ACCENT);

        card.add(titleLabel);
        card.add(valueLabel);

        return card;
    }

    public void refreshAnalytics() {

        int quizCount = analyzer.getQuizCount();
        double average = analyzer.getAverageQuizScore();

        int completed = analyzer.getCompletedTaskCount();
        int pending = analyzer.getPendingTaskCount();
        int overdue = analyzer.getOverdueTaskCount();

        int progress = (int) Math.round(
                analyzer.getProgressPercentage());

        if (quizCount == 0) {
            averageLabel.setText("N/A");
        } else {
            averageLabel.setText(
                    String.format("%.1f%%", average));
        }

        quizCountLabel.setText(String.valueOf(quizCount));
        completedLabel.setText(String.valueOf(completed));
        pendingLabel.setText(String.valueOf(pending));
        overdueLabel.setText(String.valueOf(overdue));

        weakestLabel.setText(analyzer.getWeakestSubject());

        progressBar.setValue(progress);
        progressBar.setString(progress + "% Completed");

        revalidate();
        repaint();
    }
}
