
package analytics;

public class StudyRecommendation {

    public String generateRecommendation(
            PerformanceAnalyzer analyzer) {

        int quizCount = analyzer.getQuizCount();
        double averageScore = analyzer.getAverageQuizScore();
        int completedTasks = analyzer.getCompletedTaskCount();
        int totalTasks = analyzer.getTaskCount();
        int overdueTasks = analyzer.getOverdueTaskCount();

        String weakestSubject = analyzer.getWeakestSubject();

        if (overdueTasks > 0) {
            return "You have " + overdueTasks
                    + " overdue study task(s). "
                    + "Prioritise completing these tasks.";
        }

        if (quizCount == 0) {
            return "You have not completed any quizzes yet. "
                    + "Start a quiz to receive personalised "
                    + "study recommendations.";
        }

        if (averageScore < 50) {
            return "Your quiz performance needs improvement. "
                    + "Focus on revising " + weakestSubject
                    + " using flashcards and basic practice questions.";
        }

        if (averageScore < 75) {
            return "You are making progress. "
                    + "Complete more practice quizzes in "
                    + weakestSubject
                    + " to improve your understanding.";
        }

        if (totalTasks == 0) {
            return "Your quiz performance is strong. "
                    + "Add study tasks to organise your learning.";
        }

        if (completedTasks < totalTasks) {
            return "Your quiz performance is good. "
                    + "Focus on completing your remaining "
                    + (totalTasks - completedTasks)
                    + " study task(s).";
        }

        return "Excellent work! Your quiz performance is strong "
                + "and all your study tasks are completed. "
                + "Challenge yourself with more difficult questions.";
    }
}
