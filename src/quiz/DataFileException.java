package quiz;

/** Thrown when a data file cannot be read, written or understood. */
public class DataFileException extends Exception {
    public DataFileException(String message) {
        super(message);
    }
}
