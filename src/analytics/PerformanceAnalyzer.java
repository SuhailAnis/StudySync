
package analytics;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import planner.StudyItem;
import planner.StudyPlannerManager;
import quiz.QuizManager;
import quiz.QuizResult;

public class PerformanceAnalyzer {

    private final String studentId;
    private final StudyPlannerManager plannerManager;
    private final QuizManager quizManager;

    public PerformanceAnalyzer(
            String studentId,
            StudyPlannerManager plannerManager,
            QuizManager quizManager) {

        this.studentId = studentId;
        this.plannerManager = plannerManager;
        this.quizManager = quizManager;
    }

    public int getQuizCount() {
        return quizManager.getResults(studentId).length;
    }

    public double getAverageQuizScore() {

        QuizResult[] results = quizManager.getResults(studentId);

        if (results.length == 0) {
            return 0;
        }

        double total = 0;

        for (QuizResult result : results) {
            total += result.getPercentage();
        }

        return total / results.length;
    }

    public int getCompletedTaskCount() {

        int count = 0;

        for (StudyItem task : plannerManager.getAllTasks()) {
            if (task.isCompleted()) {
                count++;
            }
        }

        return count;
    }

    public int getTaskCount() {
        return plannerManager.getTaskCount();
    }

    public int getPendingTaskCount() {
        return getTaskCount() - getCompletedTaskCount();
    }

    public double getProgressPercentage() {

        int total = getTaskCount();

        if (total == 0) {
            return 0;
        }

        return (double) getCompletedTaskCount() / total * 100;
    }

    public int getOverdueTaskCount() {

        int count = 0;
        LocalDate today = LocalDate.now();

        for (StudyItem task : plannerManager.getAllTasks()) {

            if (!task.isCompleted()) {

                try {
                    LocalDate deadline =
                            LocalDate.parse(task.getDeadline());

                    if (deadline.isBefore(today)) {
                        count++;
                    }

                } catch (DateTimeParseException e) {
                    // Ignore invalid dates.
                }
            }
        }

        return count;
    }

    public String getWeakestSubject() {

        QuizResult[] results = quizManager.getResults(studentId);

        if (results.length == 0) {
            return "N/A";
        }

        String[] subjects = new String[results.length];
        double[] totalScores = new double[results.length];
        int[] quizCounts = new int[results.length];

        int subjectCount = 0;

        for (QuizResult result : results) {

            String subject = result.getSubject();
            int index = -1;

            for (int i = 0; i < subjectCount; i++) {
                if (subjects[i].equalsIgnoreCase(subject)) {
                    index = i;
                    break;
                }
            }

            if (index == -1) {
                index = subjectCount;
                subjects[index] = subject;
                subjectCount++;
            }

            totalScores[index] += result.getPercentage();
            quizCounts[index]++;
        }

        String weakestSubject = subjects[0];
        double lowestAverage = totalScores[0] / quizCounts[0];

        for (int i = 1; i < subjectCount; i++) {

            double average = totalScores[i] / quizCounts[i];

            if (average < lowestAverage) {
                lowestAverage = average;
                weakestSubject = subjects[i];
            }
        }

        return weakestSubject;
    }
}
