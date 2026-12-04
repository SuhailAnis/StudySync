package planner;

public class AssignmentTask extends StudyItem {
    private String submissionMethod;

    public AssignmentTask(String studentId, String taskId, String subject, String title,
                          String deadline, String priority, boolean completed, String submissionMethod) {
        super(studentId, taskId, subject, title, deadline, priority, completed);
        this.submissionMethod = submissionMethod;
    }

    @Override
    public String getCategoryType() {
        return "Assignment";
    }

    @Override
    public String getSpecificInfo() {
        return "Submit via: " + submissionMethod;
    }

    @Override
    public String toFileString() {
        return "ASSIGNMENT|" + studentId + "|" + taskId + "|" + subject + "|" + title + "|" +
               deadline + "|" + priority + "|" + completed + "|" + submissionMethod;
    }
}