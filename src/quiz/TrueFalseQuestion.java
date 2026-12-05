package quiz;

/** Question answered with True or False. */
public class TrueFalseQuestion extends Question {
    private final boolean answer;

    public TrueFalseQuestion(int id, String subject, String text, boolean answer,
            String explanation) throws InvalidQuestionException {
        super(id, subject, text, explanation);
        this.answer = answer;
    }

    @Override
    public String[] getOptions() { return new String[] {"True", "False"}; }

    @Override
    public int getCorrectIndex() { return answer ? 0 : 1; }

    @Override
    public String toFileString() {
        return "TF|" + getId() + "|" + getSubject() + "|" + getText() + "|" + answer + "|"
                + getExplanation();
    }
}
