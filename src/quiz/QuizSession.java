package quiz;

/** One quiz attempt: the chosen questions and the student's answers. */
public class QuizSession {
    private final String subject;
    private final Question[] questions;
    private final int[] answers;
    private int current = 0;

    public QuizSession(String subject, Question[] questions) throws EmptyQuizException {
        if (questions.length == 0) {
            throw new EmptyQuizException("There are no questions for " + subject + " yet.");
        }
        this.subject = subject;
        this.questions = questions;
        this.answers = new int[questions.length];
    }

    public String getSubject() { return subject; }
    public int getTotal() { return questions.length; }
    public int getCurrentNumber() { return current + 1; }
    public boolean isFinished() { return current >= questions.length; }
    public Question getCurrentQuestion() { return questions[current]; }
    public Question getQuestion(int i) { return questions[i]; }
    public int getAnswer(int i) { return answers[i]; }

    /** Records the answer (-1 means nothing chosen) and moves to the next question. */
    public void answerCurrent(int choice) throws NoAnswerSelectedException {
        if (choice < 0 || choice >= questions[current].getOptions().length) {
            throw new NoAnswerSelectedException("Please select an answer first.");
        }
        answers[current] = choice;
        current++;
    }

    public int getScore() {
        int score = 0;
        for (int i = 0; i < current; i++) {
            if (questions[i].isCorrect(answers[i])) {
                score++;
            }
        }
        return score;
    }
}
