package quiz;

/** Builds feedback from the explanation stored with the question (not AI). */
public class BasicExplanationProvider implements ExplanationProvider {
    @Override
    public String explain(Question question, int chosenIndex) {
        return "You chose \"" + question.getOptions()[chosenIndex] + "\". The correct answer is \""
                + question.getCorrectAnswerText() + "\". " + question.getExplanation();
    }
}
