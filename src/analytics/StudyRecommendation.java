package analytics;

public class StudyRecommendation {

    public String generateRecommendation(
            int averageScore,
            int completedTasks,
            int totalTasks) {

        if (averageScore < 50) {
            return "Revise your weakest subject and practise basic questions.";
        }

        if (averageScore < 75) {
            return "Complete more practice quizzes to improve your performance.";
        }

        if (totalTasks == 0) {
            return "Your quiz performance is strong. Add a study task to continue tracking your progress.";
        }

        if (completedTasks < totalTasks) {
            return "Complete your remaining study tasks before starting new ones.";
        }

        return "Your performance is strong. Try more difficult questions.";
    }
}
