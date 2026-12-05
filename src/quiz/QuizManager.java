package quiz;

import java.time.LocalDate;

/** Business logic. All data is kept in plain arrays with counters. */
public class QuizManager {
    public static final int MAX_QUESTIONS = 200;
    public static final int MAX_CARDS = 200;
    public static final int MAX_RESULTS = 1000;
    private static final String QUESTION_FILE = "questions.txt";
    private static final String CARD_FILE = "flashcards.txt";
    private static final String RESULT_FILE = "results.txt";

    private final Question[] questions = new Question[MAX_QUESTIONS];
    private int questionCount = 0;
    private final Flashcard[] cards = new Flashcard[MAX_CARDS];
    private int cardCount = 0;
    private final QuizResult[] results = new QuizResult[MAX_RESULTS];
    private int resultCount = 0;
    private final QuizFileManager files;

    public QuizManager(String dataFolder) throws DataFileException, QuestionBankFullException {
        files = new QuizFileManager(dataFolder);
        for (String line : files.readLines(QUESTION_FILE, MAX_QUESTIONS)) {
            questions[questionCount++] = files.parseQuestion(line);
        }
        for (String line : files.readLines(CARD_FILE, MAX_CARDS)) {
            cards[cardCount++] = files.parseFlashcard(line);
        }
        for (String line : files.readLines(RESULT_FILE, MAX_RESULTS)) {
            results[resultCount++] = files.parseResult(line);
        }
    }

    // ---------- Questions ----------
    public int getQuestionCount() { return questionCount; }
    public Question getQuestion(int index) { return questions[index]; }

    public int nextQuestionId() {
        int max = 0;
        for (int i = 0; i < questionCount; i++) {
            max = Math.max(max, questions[i].getId());
        }
        return max + 1;
    }

    public void addQuestion(Question q) throws QuestionBankFullException, DataFileException {
        if (questionCount >= MAX_QUESTIONS) {
            throw new QuestionBankFullException("The question bank is full.");
        }
        questions[questionCount++] = q;
        saveQuestions();
    }

    public void updateQuestion(int index, Question q) throws DataFileException {
        questions[index] = q;
        saveQuestions();
    }

    public void deleteQuestion(int index) throws DataFileException {
        for (int i = index; i < questionCount - 1; i++) {
            questions[i] = questions[i + 1];
        }
        questions[--questionCount] = null;
        saveQuestions();
    }

    private void saveQuestions() throws DataFileException {
        String[] lines = new String[questionCount];
        for (int i = 0; i < questionCount; i++) {
            lines[i] = questions[i].toFileString();
        }
        files.writeLines(QUESTION_FILE, lines, questionCount);
    }

    // ---------- Flashcards ----------
    public int getCardCount() { return cardCount; }
    public Flashcard getCard(int index) { return cards[index]; }

    public void addCard(Flashcard card) throws QuestionBankFullException, DataFileException {
        if (cardCount >= MAX_CARDS) {
            throw new QuestionBankFullException("The flashcard box is full.");
        }
        cards[cardCount++] = card;
        saveCards();
    }

    public void updateCard(int index, Flashcard card) throws DataFileException {
        cards[index] = card;
        saveCards();
    }

    public void deleteCard(int index) throws DataFileException {
        for (int i = index; i < cardCount - 1; i++) {
            cards[i] = cards[i + 1];
        }
        cards[--cardCount] = null;
        saveCards();
    }

    public Flashcard[] getCardsBySubject(String subject) throws EmptyQuizException {
        Flashcard[] matches = new Flashcard[cardCount];
        int n = 0;
        for (int i = 0; i < cardCount; i++) {
            if (cards[i].getSubject().equalsIgnoreCase(subject)) {
                matches[n++] = cards[i];
            }
        }
        if (n == 0) {
            throw new EmptyQuizException("There are no flashcards for this subject yet.");
        }
        Flashcard[] exact = new Flashcard[n];
        System.arraycopy(matches, 0, exact, 0, n);
        return exact;
    }

    private void saveCards() throws DataFileException {
        String[] lines = new String[cardCount];
        for (int i = 0; i < cardCount; i++) {
            lines[i] = cards[i].toFileString();
        }
        files.writeLines(CARD_FILE, lines, cardCount);
    }

    // ---------- Subjects ----------
    /** Every subject used by a question or flashcard, without repeats. */
    public String[] getSubjects() {
        String[] found = new String[questionCount + cardCount];
        int n = 0;
        for (int i = 0; i < questionCount; i++) {
            n = addUnique(found, n, questions[i].getSubject());
        }
        for (int i = 0; i < cardCount; i++) {
            n = addUnique(found, n, cards[i].getSubject());
        }
        String[] subjects = new String[n];
        System.arraycopy(found, 0, subjects, 0, n);
        return subjects;
    }

    private int addUnique(String[] list, int count, String value) {
        for (int i = 0; i < count; i++) {
            if (list[i].equalsIgnoreCase(value)) {
                return count;
            }
        }
        list[count] = value;
        return count + 1;
    }

    // ---------- Quizzes and results ----------
    /** Creates a quiz with the subject's questions in random order. */
    public QuizSession startQuiz(String subject) throws EmptyQuizException {
        Question[] matches = new Question[questionCount];
        int n = 0;
        for (int i = 0; i < questionCount; i++) {
            if (questions[i].getSubject().equalsIgnoreCase(subject)) {
                matches[n++] = questions[i];
            }
        }
        Question[] chosen = new Question[n];
        System.arraycopy(matches, 0, chosen, 0, n);
        for (int i = n - 1; i > 0; i--) {
            int j = (int) (Math.random() * (i + 1));
            Question temp = chosen[i];
            chosen[i] = chosen[j];
            chosen[j] = temp;
        }
        return new QuizSession(subject, chosen);
    }

    public QuizResult finishQuiz(QuizSession session, String studentId)
            throws QuestionBankFullException, DataFileException {
        if (resultCount >= MAX_RESULTS) {
            throw new QuestionBankFullException("The result history is full.");
        }
        QuizResult result = new QuizResult(studentId, session.getSubject(), session.getScore(),
                session.getTotal(), LocalDate.now().toString());
        results[resultCount++] = result;
        String[] lines = new String[resultCount];
        for (int i = 0; i < resultCount; i++) {
            lines[i] = results[i].toFileString();
        }
        files.writeLines(RESULT_FILE, lines, resultCount);
        return result;
    }

    public QuizResult[] getResults(String studentId) {
        QuizResult[] matches = new QuizResult[resultCount];
        int n = 0;
        for (int i = 0; i < resultCount; i++) {
            if (results[i].getStudentId().equals(studentId)) {
                matches[n++] = results[i];
            }
        }
        QuizResult[] exact = new QuizResult[n];
        System.arraycopy(matches, 0, exact, 0, n);
        return exact;
    }
}
