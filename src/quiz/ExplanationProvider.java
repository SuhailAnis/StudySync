package quiz;

/** Explains a wrong answer. An AI-based class can implement this later. */
public interface ExplanationProvider {
    String explain(Question question, int chosenIndex);
}
