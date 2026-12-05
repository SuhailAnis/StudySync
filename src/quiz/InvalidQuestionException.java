package quiz;

/** Thrown when a question or flashcard has missing or illegal fields. */
public class InvalidQuestionException extends Exception {
    public InvalidQuestionException(String message) {
        super(message);
    }
}
