package analytics;

import javax.swing.*;
import java.awt.*;
import studysync.Theme;

public class AnalyticsPanel extends JPanel {

    public AnalyticsPanel(String studentId) {

        setLayout(new BorderLayout(20, 20));
        setBackground(Theme.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));

        PerformanceAnalyzer analyzer =
        new PerformanceAnalyzer(studentId);


        int averageScore = (int) analyzer.getAverageQuizScore();
        int quizCount = analyzer.getQuizCount();
        int completedTasks = analyzer.getCompletedTaskCount();
        int progress = (int) analyzer.getProgressPercentage();

        StudyRecommendation engine = new StudyRecommendation();

        String advice = engine.generateRecommendation(
                averageScore,
                completedTasks,
                analyzer.getTaskCount()
        );

        JLabel title = new JLabel("Performance Analytics");
        title.setFont(Theme.TITLE_FONT);
        title.setForeground(Theme.TEXT);

        JPanel cards = new JPanel(new GridLayout(2, 2, 20, 20));
        cards.setOpaque(false);

        cards.add(createCard("Average Quiz Score", averageScore + "%"));
        cards.add(createCard("Quizzes Completed", String.valueOf(quizCount)));
        cards.add(createCard("Tasks Completed", String.valueOf(completedTasks)));
        cards.add(createCard("Overall Progress", progress + "%"));

        JPanel recommendationPanel = new JPanel(new BorderLayout(10, 10));
        recommendationPanel.setBackground(Theme.WHITE);
        recommendationPanel.setBorder(
                BorderFactory.createEmptyBorder(20, 20, 20, 20)
        );

        JLabel recommendationTitle =
                new JLabel("AI Study Recommendation");
        recommendationTitle.setFont(Theme.HEADING_FONT);
        recommendationTitle.setForeground(Theme.TEXT);

        JLabel recommendationText =
                new JLabel("<html>" + advice + "</html>");
        recommendationText.setFont(Theme.BODY_FONT);
        recommendationText.setForeground(Theme.SECONDARY_TEXT);

        recommendationPanel.add(
                recommendationTitle, BorderLayout.NORTH);
        recommendationPanel.add(
                recommendationText, BorderLayout.CENTER);

        JPanel mainContent = new JPanel(new BorderLayout(20, 20));
        mainContent.setOpaque(false);
        mainContent.add(cards, BorderLayout.NORTH);
        mainContent.add(recommendationPanel, BorderLayout.CENTER);

        add(title, BorderLayout.NORTH);
        add(mainContent, BorderLayout.CENTER);
    }

    private JPanel createCard(String title, String value) {
        JPanel card = new JPanel(new GridLayout(2, 1));
        card.setBackground(Theme.WHITE);
        card.setBorder(
                BorderFactory.createEmptyBorder(20, 20, 20, 20)
        );

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(Theme.HEADING_FONT);
        titleLabel.setForeground(Theme.SECONDARY_TEXT);

        JLabel valueLabel = new JLabel(value);
        valueLabel.setFont(Theme.TITLE_FONT);
        valueLabel.setForeground(Theme.ACCENT);

        card.add(titleLabel);
        card.add(valueLabel);

        return card;
    }
}
