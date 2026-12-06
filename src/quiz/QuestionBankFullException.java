package quiz;

/** Thrown when an array that stores quiz data has no space left. */
public class QuestionBankFullException extends Exception {
    public QuestionBankFullException(String message) {
        super(message);
    }
}
