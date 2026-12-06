package quiz;

/** Shared input checks. */
final class Validator {
    private Validator() { }

    /** Returns the trimmed value, or throws if it cannot be stored safely. */
    static String require(String value, String field) throws InvalidQuestionException {
        if (value == null || value.trim().isEmpty()) {
            throw new InvalidQuestionException(field + " cannot be blank.");
        }
        if (value.contains("|") || value.contains("\n") || value.contains("\r")) {
            throw new InvalidQuestionException(field + " cannot contain '|' or line breaks.");
        }
        return value.trim();
    }
}
