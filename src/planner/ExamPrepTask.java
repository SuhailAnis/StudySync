package planner;

public class ExamPrepTask extends StudyItem {
    private String syllabusTopics;

    public ExamPrepTask(String studentId, String taskId, String subject, String title,
                        String deadline, String priority, boolean completed, String syllabusTopics) {
        super(studentId, taskId, subject, title, deadline, priority, completed);
        this.syllabusTopics = syllabusTopics;
    }

    @Override
    public String getCategoryType() {
        return "Exam Prep";
    }

    @Override
    public String getSpecificInfo() {
        return "Topics: " + syllabusTopics;
    }

    @Override
    public String toFileString() {
        return "EXAMPREP|" + studentId + "|" + taskId + "|" + subject + "|" + title + "|" +
               deadline + "|" + priority + "|" + completed + "|" + syllabusTopics;
    }
}