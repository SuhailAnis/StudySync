package quiz;

/** Parent class of all quiz questions. */
public abstract class Question {
    private final int id;
    private final String subject;
    private final String text;
    private final String explanation;

    protected Question(int id, String subject, String text, String explanation)
            throws InvalidQuestionException {
        this.id = id;
        this.subject = Validator.require(subject, "Subject");
        this.text = Validator.require(text, "Question");
        this.explanation = Validator.require(explanation, "Explanation");
    }

    public int getId() { return id; }
    public String getSubject() { return subject; }
    public String getText() { return text; }
    public String getExplanation() { return explanation; }

    /** The choices shown to the student. */
    public abstract String[] getOptions();

    /** Position of the correct choice inside getOptions(). */
    public abstract int getCorrectIndex();

    /** One line of questions.txt. */
    public abstract String toFileString();

    public boolean isCorrect(int choice) {
        return choice == getCorrectIndex();
    }

    public String getCorrectAnswerText() {
        return getOptions()[getCorrectIndex()];
    }
}
