package quiz;

/** The outcome of one completed quiz. */
public class QuizResult {
    private final String studentId;
    private final String subject;
    private final int score;
    private final int total;
    private final String date;

    public QuizResult(String studentId, String subject, int score, int total, String date) {
        this.studentId = studentId;
        this.subject = subject;
        this.score = score;
        this.total = total;
        this.date = date;
    }

    public String getStudentId() { return studentId; }
    public String getSubject() { return subject; }
    public int getScore() { return score; }
    public int getTotal() { return total; }
    public String getDate() { return date; }

    public double getPercentage() {
        return total == 0 ? 0 : score * 100.0 / total;
    }

    public String toFileString() {
        return studentId + "|" + subject + "|" + score + "|" + total + "|" + date;
    }
}
