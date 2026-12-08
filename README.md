# StudySync — Smart Student Learning Platform

**WIX1002 Fundamentals of Programming | Track 1: Student Learning & Education**

StudySync is a Java desktop application that helps students organise their studies, practise quizzes, review flashcards and monitor academic progress. Teachers can manage shared learning content and review student quiz performance.

## Features

| Student Portal | Teacher Portal |
| --- | --- |
| Personal dashboard | Learning community dashboard |
| Study planner and task management | Student search and management |
| Interactive quizzes and flashcards | Add, edit and delete quiz questions |
| Quiz history and performance analytics | Add, edit and delete flashcards |
| Rule-based study assistant | Student performance charts |
| Personal profile management | Teacher profile management |

## Technologies

- Java (JDK 25 used during development)
- Java Swing for the graphical user interface
- Plain arrays and integer counters for object storage
- Text files for persistent data storage
- Git and GitHub for version control

## Getting started

Install JDK 25 and Git. Ensure `java` and `javac` are available in your terminal. The following commands are intended for Windows PowerShell.

### 1. Clone the repository

```powershell
git clone https://github.com/SuhailAnis/StudySync.git
cd StudySync
```

During development, use `git checkout integration` if the latest changes have not yet been merged into `main`.

### 2. Compile

```powershell
javac -d out src/studysync/*.java src/account/*.java src/planner/*.java src/quiz/*.java src/analytics/*.java
```

### 3. Configure teacher registration (optional)

To enable teacher registration, set a private invitation code in the same PowerShell session used to launch the application:

```powershell
$env:STUDYSYNC_TEACHER_CODE = Read-Host "Enter your teacher invitation code"
```

Choose your own code and provide it only to authorised demo teachers. Existing teacher accounts can log in without registering again. Do not commit the invitation code to GitHub.

### 4. Run

```powershell
java -cp out studysync.Main
```

Run from the project root so the application can locate its `data` directory.

## User roles

**Students:** Register or log in as a student, manage study tasks, complete quizzes, review flashcards, monitor progress and receive study recommendations.

**Teachers:** Register with the configured invitation code or log in as a teacher. Manage learning content and review quiz performance across the shared learning community. This prototype does not assign students to individual teacher classes.

## Project structure

```text
StudySync/
├── src/
│   ├── account/       # Accounts, authentication and profiles
│   ├── planner/       # Study planning and task management
│   ├── quiz/          # Quizzes, flashcards and learning content
│   ├── analytics/     # Performance analysis and study recommendations
│   └── studysync/     # Application entry point, dashboards and theme
├── data/              # Learning content and local text-file storage
├── docs/              # Project documentation
├── .gitignore
└── README.md
```

## Programming concepts

- **Encapsulation:** Account and learning objects expose methods for accessing and updating their data.
- **Inheritance:** `Student` and `Teacher` extend the abstract `Account` class. Quiz question subclasses extend `Question`.
- **Polymorphism:** Account roles and question behaviour are implemented through overridden methods.
- **Arrays:** Object arrays and counters are used instead of Java Collections for storing records.
- **Exception handling:** Custom exceptions such as `InvalidLoginException`, `InvalidQuestionException` and `QuestionBankFullException` handle invalid operations.
- **File I/O:** Records are saved to text files and loaded when the application starts.

## Study assistant

The study assistant uses rule-based decision logic to analyse quiz performance, weaker subjects and study tasks. It generates personalised study recommendations and suggested activities without an external AI API. It is not a generative AI chatbot.

## Data storage and privacy

Shared quiz questions and flashcards are stored in `data/questions.txt` and `data/flashcards.txt`. Local account records, quiz results and individual planner records are stored in text files and should not be committed to the public repository. Use dummy accounts for demonstrations and submissions. Teacher access restrictions are application-level controls for this educational desktop prototype, not production-grade security against direct local file access.

## Team contributions

| Member | Responsibility |
| --- | --- |
| Member 1 | Account management, dashboards and system integration |
| Member 2 | Study planner and task management |
| Member 3 | Quizzes, flashcards and learning content |
| Member 4 | Performance analytics and study assistant |

## Testing

The team has tested account registration, role-based login, study planning, quizzes, flashcards, performance analytics, teacher content management, profile updates and data persistence. A clean-clone installation check should be completed before submission.

## Academic project

Developed as a group project for WIX1002 Fundamentals of Programming.
