
# StudySync Integration Guidelines

## 1. Technologies

- Java
- Java Swing for GUI
- Arrays and counters for object storage
- Text files for permanent data storage
- GitHub for collaboration

## 2. Module Responsibilities

Member 1: Account Management and System Integration
Member 2: Study Planner
Member 3: Quizzes and Flashcards
Member 4: Analytics and AI Study Assistant

## 3. Shared Student ID

All modules must use the logged-in student's unique ID.

Example: ST0001

The student ID connects account, planner, quiz and
analytics records.

## 4. Proposed Data Formats

All data files are stored inside the data folder.
Use the pipe character (|) as the separator.
Store one record per line without a header.
Do not allow pipe characters or line breaks inside fields.
Use YYYY-MM-DD for dates.

### subjects.txt

Format:
studentId|subjectId|subjectName

Example:
ST0001|S001|Java

### tasks.txt

Format:
studentId|taskId|subjectId|taskName|deadline|priority|status

Example:
ST0001|T001|S001|Revise Arrays|2026-12-10|HIGH|PENDING

Priority values:
LOW, MEDIUM, HIGH

Status values:
PENDING, COMPLETED

### quiz_results.txt

Format:
studentId|subjectId|topic|score|totalMarks|date

Example:
ST0001|S001|Arrays|7|10|2026-12-05

### flashcards.txt

Format:
studentId|flashcardId|subjectId|question|answer

Example:
ST0001|F001|S001|What is an array?|A fixed-size collection of elements

## 5. GUI Integration

All module pages should extend JPanel.

Proposed panel constructors:

PlannerPanel(String studentId)
QuizPanel(String studentId)
FlashcardPanel(String studentId)
ProgressPanel(String studentId)
AIPanel(String studentId)

Use the shared Theme.java for consistent colours,
fonts and buttons.

## 6. GitHub Branches

Member 1: feature/account
Member 2: feature/planner
Member 3: feature/learning
Member 4: feature/analytics

Each member should develop and test their own module
before merging it into the main branch.

## 7. Data Privacy

Only display records belonging to the logged-in student.
Do not upload real student account data or passwords.

## 8. Integration Status

These guidelines are proposed and must be confirmed
by all team members before final integration.
