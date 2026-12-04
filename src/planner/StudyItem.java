package planner;

public abstract class StudyItem {
    protected String studentId;
    protected String taskId;
    protected String subject;
    protected String title;
    protected String deadline; // Format: YYYY-MM-DD
    protected String priority; // High, Medium, Low
    protected boolean completed;

    public StudyItem(String studentId, String taskId, String subject, String title,
                     String deadline, String priority, boolean completed) {
        this.studentId = studentId;
        this.taskId = taskId;
        this.subject = subject;
        this.title = title;
        this.deadline = deadline;
        this.priority = priority;
        this.completed = completed;
    }

    public abstract String getCategoryType();
    public abstract String getSpecificInfo();
    public abstract String toFileString();

    public String getStudentId() { return studentId; }
    public String getTaskId() { return taskId; }
    public String getSubject() { return subject; }
    public String getTitle() { return title; }
    public String getDeadline() { return deadline; }
    public String getPriority() { return priority; }
    public boolean isCompleted() { return completed; }

    public void setCompleted(boolean completed) {
        this.completed = completed;
    }
}