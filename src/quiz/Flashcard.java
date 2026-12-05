package quiz;

/** A two-sided revision card. */
public class Flashcard {
    private final String subject;
    private final String front;
    private final String back;

    public Flashcard(String subject, String front, String back) throws InvalidQuestionException {
        this.subject = Validator.require(subject, "Subject");
        this.front = Validator.require(front, "Front");
        this.back = Validator.require(back, "Back");
    }

    public String getSubject() { return subject; }
    public String getFront() { return front; }
    public String getBack() { return back; }

    public String toFileString() {
        return subject + "|" + front + "|" + back;
    }
}
