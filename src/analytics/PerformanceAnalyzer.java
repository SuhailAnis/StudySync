package analytics;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import planner.StudyItem;
import planner.StudyPlannerManager;
import quiz.*;

public class PerformanceAnalyzer {

    private final String studentId;
    private final StudyPlannerManager plannerManager;
    private final QuizManager quizManager;

    public PerformanceAnalyzer(String studentId) {
        this.studentId = studentId;
        plannerManager = new StudyPlannerManager(studentId);

        try {
            quizManager = new QuizManager("data");
        } catch (DataFileException | QuestionBankFullException e) {
            throw new RuntimeException(
                    "Quiz results could not be loaded: " + e.getMessage(), e);
        }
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
}
