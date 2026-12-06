package quiz;

/** Thrown when there is nothing to show for the chosen subject. */
public class EmptyQuizException extends Exception {
    public EmptyQuizException(String message) {
        super(message);
    }
}
