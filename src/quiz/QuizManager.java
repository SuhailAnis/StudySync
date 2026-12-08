package quiz;
import java.time.LocalDate;
import account.AccountManager;
import account.Teacher;
public class QuizManager {
    public static final int MAX_QUESTIONS=200, MAX_CARDS=200, MAX_RESULTS=1000;
    private static final String QUESTION_FILE="questions.txt", CARD_FILE="flashcards.txt", RESULT_FILE="results.txt";
    private final Question[] questions=new Question[MAX_QUESTIONS];
    private final Flashcard[] cards=new Flashcard[MAX_CARDS];
    private final QuizResult[] results=new QuizResult[MAX_RESULTS];
    private int questionCount, cardCount, resultCount;
    private final QuizFileManager files;
    private Teacher authorizedTeacher;
    private AccountManager accountManager;
    public QuizManager(String dataFolder) throws DataFileException, QuestionBankFullException {
        files=new QuizFileManager(dataFolder);
        for(String line:files.readLines(QUESTION_FILE,MAX_QUESTIONS)) questions[questionCount++]=files.parseQuestion(line);
        for(String line:files.readLines(CARD_FILE,MAX_CARDS)) cards[cardCount++]=files.parseFlashcard(line);
        for(String line:files.readLines(RESULT_FILE,MAX_RESULTS)) results[resultCount++]=files.parseResult(line);
    }
    public QuizManager(String dataFolder, Teacher teacher, AccountManager manager) throws DataFileException, QuestionBankFullException {
        this(dataFolder); authorizedTeacher=teacher; accountManager=manager; requireTeacher();
    }
    public boolean canManageContent(){return authorizedTeacher!=null && accountManager!=null && accountManager.findTeacher(authorizedTeacher.getEmail())==authorizedTeacher;}
    private void requireTeacher(){if(!canManageContent()) throw new SecurityException("Only teachers can manage learning content.");}
    public int getQuestionCount(){return questionCount;}
    public Question getQuestion(int index){return questions[index];}
    public int nextQuestionId(){int max=0;for(int i=0;i<questionCount;i++) max=Math.max(max,questions[i].getId());return max+1;}
    public void addQuestion(Question q) throws QuestionBankFullException,DataFileException {requireTeacher();if(questionCount>=MAX_QUESTIONS)throw new QuestionBankFullException("The question bank is full.");questions[questionCount++]=q;try{saveQuestions();}catch(DataFileException e){questions[--questionCount]=null;throw e;}}
    public void updateQuestion(int index,Question q)throws DataFileException{requireTeacher();Question old=questions[index];questions[index]=q;try{saveQuestions();}catch(DataFileException e){questions[index]=old;throw e;}}
    public void deleteQuestion(int index)throws DataFileException{requireTeacher();Question old=questions[index];System.arraycopy(questions,index+1,questions,index,questionCount-index-1);questions[--questionCount]=null;try{saveQuestions();}catch(DataFileException e){System.arraycopy(questions,index,questions,index+1,questionCount-index);questions[index]=old;questionCount++;throw e;}}
    private void saveQuestions()throws DataFileException{String[] lines=new String[questionCount];for(int i=0;i<questionCount;i++)lines[i]=questions[i].toFileString();files.writeLines(QUESTION_FILE,lines,questionCount);}
    public int getCardCount(){return cardCount;}
    public Flashcard getCard(int index){return cards[index];}
    public void addCard(Flashcard card)throws QuestionBankFullException,DataFileException{requireTeacher();if(cardCount>=MAX_CARDS)throw new QuestionBankFullException("The flashcard box is full.");cards[cardCount++]=card;try{saveCards();}catch(DataFileException e){cards[--cardCount]=null;throw e;}}
    public void updateCard(int index,Flashcard card)throws DataFileException{requireTeacher();Flashcard old=cards[index];cards[index]=card;try{saveCards();}catch(DataFileException e){cards[index]=old;throw e;}}
    public void deleteCard(int index)throws DataFileException{requireTeacher();Flashcard old=cards[index];System.arraycopy(cards,index+1,cards,index,cardCount-index-1);cards[--cardCount]=null;try{saveCards();}catch(DataFileException e){System.arraycopy(cards,index,cards,index+1,cardCount-index);cards[index]=old;cardCount++;throw e;}}
    public Flashcard[] getCardsBySubject(String subject)throws EmptyQuizException{Flashcard[] matches=new Flashcard[cardCount];int n=0;for(int i=0;i<cardCount;i++)if(cards[i].getSubject().equalsIgnoreCase(subject))matches[n++]=cards[i];if(n==0)throw new EmptyQuizException("There are no flashcards for this subject yet.");Flashcard[] exact=new Flashcard[n];System.arraycopy(matches,0,exact,0,n);return exact;}
    private void saveCards()throws DataFileException{String[] lines=new String[cardCount];for(int i=0;i<cardCount;i++)lines[i]=cards[i].toFileString();files.writeLines(CARD_FILE,lines,cardCount);}
    public String[] getSubjects(){String[] found=new String[questionCount+cardCount];int n=0;for(int i=0;i<questionCount;i++)n=addUnique(found,n,questions[i].getSubject());for(int i=0;i<cardCount;i++)n=addUnique(found,n,cards[i].getSubject());String[] exact=new String[n];System.arraycopy(found,0,exact,0,n);return exact;}
    private int addUnique(String[] list,int count,String value){for(int i=0;i<count;i++)if(list[i].equalsIgnoreCase(value))return count;list[count]=value;return count+1;}
    public QuizSession startQuiz(String subject)throws EmptyQuizException{Question[] matches=new Question[questionCount];int n=0;for(int i=0;i<questionCount;i++)if(questions[i].getSubject().equalsIgnoreCase(subject))matches[n++]=questions[i];Question[] chosen=new Question[n];System.arraycopy(matches,0,chosen,0,n);for(int i=n-1;i>0;i--){int j=(int)(Math.random()*(i+1));Question t=chosen[i];chosen[i]=chosen[j];chosen[j]=t;}return new QuizSession(subject,chosen);}
    public QuizResult finishQuiz(QuizSession session,String studentId)throws QuestionBankFullException,DataFileException{if(resultCount>=MAX_RESULTS)throw new QuestionBankFullException("The result history is full.");QuizResult result=new QuizResult(studentId,session.getSubject(),session.getScore(),session.getTotal(),LocalDate.now().toString());results[resultCount++]=result;String[] lines=new String[resultCount];for(int i=0;i<resultCount;i++)lines[i]=results[i].toFileString();try{files.writeLines(RESULT_FILE,lines,resultCount);}catch(DataFileException e){results[--resultCount]=null;throw e;}return result;}
    public QuizResult[] getResults(String studentId){QuizResult[] matches=new QuizResult[resultCount];int n=0;for(int i=0;i<resultCount;i++)if(results[i].getStudentId().equals(studentId))matches[n++]=results[i];QuizResult[] exact=new QuizResult[n];System.arraycopy(matches,0,exact,0,n);return exact;}
}
