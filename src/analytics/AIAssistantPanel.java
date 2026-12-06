package analytics;

import java.awt.BorderLayout;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import studysync.Theme;

public class AIAssistantPanel extends JPanel {

    public AIAssistantPanel(String studentId) {
        setLayout(new BorderLayout(20, 20));
        setBackground(Theme.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));

        PerformanceAnalyzer analyzer =
                new PerformanceAnalyzer(studentId);

        int averageScore =
                (int) analyzer.getAverageQuizScore();

        int completedTasks =
                analyzer.getCompletedTaskCount();

        int totalTasks =
                analyzer.getTaskCount();

        StudyRecommendation recommendation =
                new StudyRecommendation();

        String advice = recommendation.generateRecommendation(
                averageScore,
                completedTasks,
                totalTasks
        );

        JLabel title = new JLabel(
                "AI Study Assistant",
                SwingConstants.CENTER
        );
        title.setFont(Theme.TITLE_FONT);
        title.setForeground(Theme.TEXT);

        JLabel adviceLabel = new JLabel(
                "<html><div style='text-align:center;'>"
                + advice
                + "</div></html>",
                SwingConstants.CENTER
        );
        adviceLabel.setFont(Theme.BODY_FONT);
        adviceLabel.setForeground(Theme.SECONDARY_TEXT);

        add(title, BorderLayout.NORTH);
        add(adviceLabel, BorderLayout.CENTER);
    }
}
