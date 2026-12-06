
package analytics;

import javax.swing.*;
import java.awt.*;
import studysync.Theme;

public class AIAssistantPanel extends JPanel {

    private final PerformanceAnalyzer analyzer;

    private final StudyRecommendation recommendation =
            new StudyRecommendation();

    private final JLabel averageLabel = new JLabel();
    private final JLabel weakestLabel = new JLabel();
    private final JLabel pendingLabel = new JLabel();
    private final JLabel overdueLabel = new JLabel();

    private final JTextArea adviceArea = new JTextArea();

    public AIAssistantPanel(PerformanceAnalyzer analyzer) {

        this.analyzer = analyzer;

        setLayout(new BorderLayout(20, 20));
        setBackground(Theme.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(
                30, 30, 30, 30));

        // Page header

        JPanel header = new JPanel(new GridLayout(2, 1, 0, 5));
        header.setOpaque(false);

        JLabel title = new JLabel("AI Study Assistant");
        title.setFont(Theme.TITLE_FONT);
        title.setForeground(Theme.TEXT);

        JLabel subtitle = new JLabel(
                "Personalised study guidance based on your performance.");

        subtitle.setFont(Theme.BODY_FONT);
        subtitle.setForeground(Theme.SECONDARY_TEXT);

        header.add(title);
        header.add(subtitle);

        // Student performance summary

        JPanel cards = new JPanel(new GridLayout(2, 2, 20, 20));
        cards.setOpaque(false);

        cards.add(createCard("Average Quiz Score", averageLabel));
        cards.add(createCard("Weakest Subject", weakestLabel));
        cards.add(createCard("Pending Tasks", pendingLabel));
        cards.add(createCard("Overdue Tasks", overdueLabel));

        weakestLabel.setFont(Theme.BODY_FONT);
        overdueLabel.setForeground(new Color(180, 83, 9));

        // Recommendation section

        JPanel advicePanel = new JPanel(new BorderLayout(15, 15));
        advicePanel.setBackground(Theme.WHITE);
        advicePanel.setBorder(
                BorderFactory.createEmptyBorder(25, 25, 25, 25));

        JLabel adviceTitle = new JLabel(
                "Your Personalised Recommendation");

        adviceTitle.setFont(Theme.HEADING_FONT);
        adviceTitle.setForeground(Theme.TEXT);

        adviceArea.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        adviceArea.setForeground(Theme.TEXT);
        adviceArea.setBackground(Theme.WHITE);
        adviceArea.setEditable(false);
        adviceArea.setLineWrap(true);
        adviceArea.setWrapStyleWord(true);
        adviceArea.setBorder(null);
        adviceArea.setRows(5);

        JScrollPane scrollPane = new JScrollPane(adviceArea);
        scrollPane.setBorder(null);

        advicePanel.add(adviceTitle, BorderLayout.NORTH);
        advicePanel.add(scrollPane, BorderLayout.CENTER);

        // Generate recommendation button

        JButton generateButton =
                Theme.createButton("Generate Recommendation");

        generateButton.setPreferredSize(new Dimension(240, 40));

        generateButton.addActionListener(e ->
                refreshRecommendation());

        JPanel buttonPanel = new JPanel(
                new FlowLayout(FlowLayout.RIGHT));

        buttonPanel.setOpaque(false);
        buttonPanel.add(generateButton);

        // Main content

        JPanel content = new JPanel(new BorderLayout(20, 20));
        content.setOpaque(false);

        content.add(cards, BorderLayout.NORTH);
        content.add(advicePanel, BorderLayout.CENTER);

        add(header, BorderLayout.NORTH);
        add(content, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);

        refreshRecommendation();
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

    public void refreshRecommendation() {

        int quizCount = analyzer.getQuizCount();

        if (quizCount == 0) {
            averageLabel.setText("N/A");
        } else {
            averageLabel.setText(String.format(
                    "%.1f%%", analyzer.getAverageQuizScore()));
        }

        weakestLabel.setText(analyzer.getWeakestSubject());

        pendingLabel.setText(String.valueOf(
                analyzer.getPendingTaskCount()));

        overdueLabel.setText(String.valueOf(
                analyzer.getOverdueTaskCount()));

        String advice =
                recommendation.generateRecommendation(analyzer);

        adviceArea.setText(advice);
        adviceArea.setCaretPosition(0);

        revalidate();
        repaint();
    }
}
