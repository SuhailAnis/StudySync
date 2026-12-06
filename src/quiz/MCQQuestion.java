package quiz;

/** Multiple-choice question with four options. */
public class MCQQuestion extends Question {
    public static final int OPTION_COUNT = 4;
    private final String[] options = new String[OPTION_COUNT];
    private final int correctIndex;

    public MCQQuestion(int id, String subject, String text, String[] choices,
            int correctIndex, String explanation) throws InvalidQuestionException {
        super(id, subject, text, explanation);
        if (choices == null || choices.length != OPTION_COUNT) {
            throw new InvalidQuestionException("An MCQ needs exactly four options.");
        }
        for (int i = 0; i < OPTION_COUNT; i++) {
            options[i] = Validator.require(choices[i], "Option " + (i + 1));
        }
        if (correctIndex < 0 || correctIndex >= OPTION_COUNT) {
            throw new InvalidQuestionException("Choose which option is correct.");
        }
        this.correctIndex = correctIndex;
    }

    @Override
    public String[] getOptions() { return options.clone(); }

    @Override
    public int getCorrectIndex() { return correctIndex; }

    @Override
    public String toFileString() {
        return "MCQ|" + getId() + "|" + getSubject() + "|" + getText() + "|"
                + options[0] + "|" + options[1] + "|" + options[2] + "|" + options[3] + "|"
                + correctIndex + "|" + getExplanation();
    }
}
