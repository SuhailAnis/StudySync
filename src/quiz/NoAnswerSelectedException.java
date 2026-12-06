package quiz;

/** Thrown when the student moves on without choosing an answer. */
public class NoAnswerSelectedException extends Exception {
    public NoAnswerSelectedException(String message) {
        super(message);
    }
}
