
package analytics;

public class StudyRecommendation {

    // Personalised study insight
    public String generateRecommendation(
            PerformanceAnalyzer analyzer) {

        int overdue = analyzer.getOverdueTaskCount();
        int pending = analyzer.getPendingTaskCount();
        int quizzes = analyzer.getQuizCount();

        double average = analyzer.getAverageQuizScore();
        String subject = analyzer.getWeakestSubject();

        if (overdue > 0) {
            return "You have " + overdue
                    + " overdue task(s). Complete these first "
                    + "before starting new learning activities.";
        }

        if (quizzes == 0) {
            return "Welcome to your learning journey! "
                    + "Complete your first quiz so I can "
                    + "personalise your study plan.";
        }

        if (average < 50) {
            return "Let's strengthen your understanding of "
                    + subject + ". Start with flashcards "
                    + "before attempting another quiz.";
        }

        if (average < 75) {
            return "You are making good progress! "
                    + "Focus on " + subject
                    + " to improve your quiz performance.";
        }

        if (pending > 0) {
            return "Your quiz performance is strong! "
                    + "Focus on completing your "
                    + pending + " remaining study task(s).";
        }

        return "Excellent work! Keep challenging yourself "
                + "and maintain your learning progress.";
    }

    // Calculate next score target
    public int getTargetScore(PerformanceAnalyzer analyzer) {

        if (analyzer.getQuizCount() == 0) {
            return 60;
        }

        double average = analyzer.getAverageQuizScore();

        if (average < 50) {
            return 50;
        }

        if (average < 60) {
            return 70;
        }

        if (average < 75) {
            return 80;
        }

        if (average < 90) {
            return 90;
        }

        return 100;
    }

    // Recommended daily study duration
    public int getStudyMinutes(PerformanceAnalyzer analyzer) {

        if (analyzer.getOverdueTaskCount() > 0) {
            return 90;
        }

        if (analyzer.getQuizCount() == 0) {
            return 30;
        }

        double average = analyzer.getAverageQuizScore();

        if (average < 50) {
            return 60;
        }

        if (average < 75) {
            return 45;
        }

        if (analyzer.getPendingTaskCount() > 0) {
            return 45;
        }

        return 30;
    }

    // Determine study priority
    public String getPriority(PerformanceAnalyzer analyzer) {

        if (analyzer.getOverdueTaskCount() > 0) {
            return "Urgent";
        }

        if (analyzer.getQuizCount() == 0) {
            return "Getting Started";
        }

        double average = analyzer.getAverageQuizScore();

        if (average < 50) {
            return "High";
        }

        if (average < 75
                || analyzer.getPendingTaskCount() > 0) {
            return "Moderate";
        }

        return "Low";
    }

    // Generate personalised study plan
    public String[] generateStudyPlan(
            PerformanceAnalyzer analyzer) {

        String subject = analyzer.getWeakestSubject();

        if (analyzer.getOverdueTaskCount() > 0) {

            return new String[] {
                "Work on overdue tasks - 45 minutes",
                "Review remaining deadlines - 15 minutes",
                "Continue unfinished tasks - 30 minutes"
            };
        }

        if (analyzer.getQuizCount() == 0) {

            return new String[] {
                "Explore available subjects - 5 minutes",
                "Complete your first quiz - 15 minutes",
                "Review your answers - 10 minutes"
            };
        }

        double average = analyzer.getAverageQuizScore();

        if (average < 50) {

            return new String[] {
                "Study " + subject + " flashcards - 25 minutes",
                "Practise basic questions - 20 minutes",
                "Review mistakes - 15 minutes"
            };
        }

        if (average < 75) {

            return new String[] {
                "Revise " + subject + " - 15 minutes",
                "Complete a practice quiz - 20 minutes",
                "Review incorrect answers - 10 minutes"
            };
        }

        if (analyzer.getPendingTaskCount() > 0) {

            return new String[] {
                "Complete pending study tasks - 25 minutes",
                "Revise important concepts - 10 minutes",
                "Practise quiz questions - 10 minutes"
            };
        }

        return new String[] {
            "Revise key concepts - 10 minutes",
            "Attempt challenging questions - 15 minutes",
            "Review your progress - 5 minutes"
        };
    }

    // Answer student questions
    public String answerQuestion(
            String question,
            PerformanceAnalyzer analyzer) {

        if (question == null) {
            return "Please select a question.";
        }

        String input = question.toLowerCase(
                java.util.Locale.ROOT).trim();

        String subject = analyzer.getWeakestSubject();

        if (input.contains("how long")
                || input.contains("study time")) {

            return "I recommend studying for "
                    + getStudyMinutes(analyzer)
                    + " minutes today. Remember to take "
                    + "short breaks when needed.";
        }

        if (input.contains("today")
                || input.contains("schedule")
                || input.contains("study plan")) {

            String[] plan = generateStudyPlan(analyzer);

            String response =
                    "Here is your personalised study plan:\n\n";

            for (int i = 0; i < plan.length; i++) {

                response += (i + 1) + ". "
                        + plan[i] + "\n";
            }

            return response;
        }

        if (input.contains("improve")
                || input.contains("grades")
                || input.contains("score")) {

            if (analyzer.getQuizCount() == 0) {
                return "Complete your first quiz so I can "
                        + "identify areas for improvement.";
            }

            return "Focus on " + subject
                    + " using flashcards and practice quizzes. "
                    + "Review your incorrect answers and aim for "
                    + getTargetScore(analyzer)
                    + "% in your next quiz.";
        }

        if (input.contains("task")
                || input.contains("prioritise")
                || input.contains("prioritize")) {

            if (analyzer.getOverdueTaskCount() > 0) {

                return "Complete your "
                        + analyzer.getOverdueTaskCount()
                        + " overdue task(s) first.";
            }

            if (analyzer.getPendingTaskCount() > 0) {

                return "You have "
                        + analyzer.getPendingTaskCount()
                        + " pending task(s). Start with "
                        + "the nearest deadlines.";
            }

            return "You have no pending tasks. "
                    + "Use this time to revise or practise quizzes.";
        }

        if (input.contains("performance")
                || input.contains("performing")
                || input.contains("progress")) {

            if (analyzer.getQuizCount() == 0) {
                return "You have not completed any quizzes yet.";
            }

            return String.format(
                    "Your current quiz average is %.1f%%.\n"
                    + "Quizzes completed: %d\n"
                    + "Weakest subject: %s\n"
                    + "Completed tasks: %d\n"
                    + "Pending tasks: %d\n"
                    + "Study priority: %s",
                    analyzer.getAverageQuizScore(),
                    analyzer.getQuizCount(),
                    subject,
                    analyzer.getCompletedTaskCount(),
                    analyzer.getPendingTaskCount(),
                    getPriority(analyzer));
        }

        return "I can help you with study planning, "
                + "quiz performance, study duration, "
                + "task priorities and learning progress.";
    }
    // Compatibility with the existing AI Assistant panel
public int getRecommendedStudyTime(
        PerformanceAnalyzer analyzer) {

    return getStudyMinutes(analyzer);
}

public String getStudyPriority(
        PerformanceAnalyzer analyzer) {

    return getPriority(analyzer);
}
}
