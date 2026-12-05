
package planner;

import java.io.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

public class StudyPlannerManager {

    private static final int MAX_TASKS = 100;
    private static final int MAX_SUBJECTS = 30;

    private final String studentId;
    private final String taskFilePath;
    private final String subjectFilePath;

    private StudyItem[] tasks;
    private int taskCount;

    private String[] subjects;
    private int subjectCount;

    public StudyPlannerManager(String studentId) {

        if (studentId == null ||
            !studentId.matches("[A-Za-z0-9_-]+")) {

            throw new IllegalArgumentException(
                "Invalid student ID."
            );
        }

        this.studentId = studentId;

        taskFilePath =
            "data/planner_tasks_" + studentId + ".txt";

        subjectFilePath =
            "data/planner_subjects_" + studentId + ".txt";

        tasks = new StudyItem[MAX_TASKS];
        taskCount = 0;

        subjects = new String[MAX_SUBJECTS];
        subjectCount = 0;

        addSubjectInternal("WIX1002 - FOP");
        addSubjectInternal("Mathematics");
        addSubjectInternal("Computer Systems");

        loadSubjectsFromFile();
        loadTasksFromFile();
    }

    private boolean invalidField(String value) {

        return value != null &&
            (value.contains("|") ||
             value.contains("\n") ||
             value.contains("\r"));
    }

    private void addSubjectInternal(String subjectName) {

        if (subjectName == null ||
            subjectName.trim().isEmpty() ||
            invalidField(subjectName)) {
            return;
        }

        String clean = subjectName.trim();

        for (int i = 0; i < subjectCount; i++) {

            if (subjects[i].equalsIgnoreCase(clean)) {
                return;
            }
        }

        if (subjectCount < MAX_SUBJECTS) {
            subjects[subjectCount++] = clean;
        }
    }

    public void addSubject(String subjectName)
            throws InvalidTaskInputException,
                   PlannerStorageFullException {

        if (subjectName == null ||
            subjectName.trim().isEmpty()) {

            throw new InvalidTaskInputException(
                "Subject name cannot be empty."
            );
        }

        if (invalidField(subjectName)) {

            throw new InvalidTaskInputException(
                "Subject contains invalid characters."
            );
        }

        String clean = subjectName.trim();

        for (int i = 0; i < subjectCount; i++) {

            if (subjects[i].equalsIgnoreCase(clean)) {

                throw new InvalidTaskInputException(
                    "Subject '" + clean + "' already exists."
                );
            }
        }

        if (subjectCount >= MAX_SUBJECTS) {

            throw new PlannerStorageFullException(
                "Maximum subject limit reached."
            );
        }

        subjects[subjectCount++] = clean;

        saveSubjectsToFile();
    }

    public String[] getSubjects() {

        String[] result = new String[subjectCount];

        for (int i = 0; i < subjectCount; i++) {
            result[i] = subjects[i];
        }

        return result;
    }

    private String generateTaskId() {

        int number = 1;

        while (true) {

            String id = "T" + String.format("%03d", number);
            boolean exists = false;

            for (int i = 0; i < taskCount; i++) {

                if (tasks[i].getTaskId().equals(id)) {
                    exists = true;
                    break;
                }
            }

            if (!exists) {
                return id;
            }

            number++;
        }
    }

    public void addTask(String category,
                        String subject,
                        String title,
                        String deadline,
                        String priority,
                        String extraDetail)
            throws InvalidTaskInputException,
                   PlannerStorageFullException {

        if (taskCount >= MAX_TASKS) {

            throw new PlannerStorageFullException(
                "Task storage is full."
            );
        }

        if (subject == null || subject.trim().isEmpty()) {

            throw new InvalidTaskInputException(
                "Please select or add a subject."
            );
        }

        if (title == null || title.trim().isEmpty()) {

            throw new InvalidTaskInputException(
                "Task title cannot be empty."
            );
        }

        if (deadline == null ||
            !deadline.trim().matches("\\d{4}-\\d{2}-\\d{2}")) {

            throw new InvalidTaskInputException(
                "Use deadline format YYYY-MM-DD."
            );
        }

        try {
            LocalDate.parse(deadline.trim());

        } catch (DateTimeParseException e) {

            throw new InvalidTaskInputException(
                "Please enter a valid calendar date."
            );
        }

        if (invalidField(subject) ||
            invalidField(title) ||
            invalidField(priority) ||
            invalidField(extraDetail)) {

            throw new InvalidTaskInputException(
                "Input contains invalid characters."
            );
        }

        if (!"High".equalsIgnoreCase(priority) &&
            !"Medium".equalsIgnoreCase(priority) &&
            !"Low".equalsIgnoreCase(priority)) {

            throw new InvalidTaskInputException(
                "Please select a valid priority."
            );
        }

        String cleanExtra =
            (extraDetail == null || extraDetail.trim().isEmpty())
            ? "General"
            : extraDetail.trim();

        String id = generateTaskId();

        StudyItem newItem;

        if ("Assignment".equalsIgnoreCase(category)) {

            newItem = new AssignmentTask(
                studentId,
                id,
                subject.trim(),
                title.trim(),
                deadline.trim(),
                priority,
                false,
                cleanExtra
            );

        } else if ("Exam Prep".equalsIgnoreCase(category)) {

            newItem = new ExamPrepTask(
                studentId,
                id,
                subject.trim(),
                title.trim(),
                deadline.trim(),
                priority,
                false,
                cleanExtra
            );

        } else {

            throw new InvalidTaskInputException(
                "Invalid task category."
            );
        }

        tasks[taskCount++] = newItem;

        addSubjectInternal(subject);

        saveTasksToFile();
        saveSubjectsToFile();
    }

    public void toggleTaskCompletion(int index)
            throws InvalidTaskInputException {

        if (index < 0 || index >= taskCount) {

            throw new InvalidTaskInputException(
                "Please select a valid task."
            );
        }

        tasks[index].setCompleted(
            !tasks[index].isCompleted()
        );

        saveTasksToFile();
    }

    public void deleteTask(int index)
            throws InvalidTaskInputException {

        if (index < 0 || index >= taskCount) {

            throw new InvalidTaskInputException(
                "Please select a valid task to delete."
            );
        }

        for (int i = index; i < taskCount - 1; i++) {
            tasks[i] = tasks[i + 1];
        }

        tasks[--taskCount] = null;

        saveTasksToFile();
    }

    public StudyItem[] getAllTasks() {

        StudyItem[] result = new StudyItem[taskCount];

        for (int i = 0; i < taskCount; i++) {
            result[i] = tasks[i];
        }

        return result;
    }

    public int getTaskCount() {
        return taskCount;
    }

    public int getPendingCount() {

        int pending = 0;

        for (int i = 0; i < taskCount; i++) {

            if (!tasks[i].isCompleted()) {
                pending++;
            }
        }

        return pending;
    }

    public int getCompletedCount() {
        return taskCount - getPendingCount();
    }

    public int getSubjectCount() {
        return subjectCount;
    }

    public String getStudentId() {
        return studentId;
    }

    public void saveTasksToFile() {

        File file = new File(taskFilePath);

        if (file.getParentFile() != null) {
            file.getParentFile().mkdirs();
        }

        try (BufferedWriter writer =
                 new BufferedWriter(new FileWriter(file))) {

            for (int i = 0; i < taskCount; i++) {

                writer.write(tasks[i].toFileString());
                writer.newLine();
            }

        } catch (IOException e) {

            System.err.println(
                "Error saving planner tasks: " + e.getMessage()
            );
        }
    }

    public void loadTasksFromFile() {

        File file = new File(taskFilePath);

        if (!file.exists()) {
            return;
        }

        taskCount = 0;

        try (BufferedReader reader =
                 new BufferedReader(new FileReader(file))) {

            String line;

            while ((line = reader.readLine()) != null &&
                   taskCount < MAX_TASKS) {

                String[] parts = line.split("\\|", -1);

                if (parts.length != 9) {
                    continue;
                }

                if (!studentId.equals(parts[1])) {
                    continue;
                }

                String type = parts[0];
                String id = parts[2];
                String subject = parts[3];
                String title = parts[4];
                String deadline = parts[5];
                String priority = parts[6];

                boolean completed =
                    Boolean.parseBoolean(parts[7]);

                String extra = parts[8];

                if ("ASSIGNMENT".equals(type)) {

                    tasks[taskCount++] = new AssignmentTask(
                        studentId, id, subject, title,
                        deadline, priority, completed, extra
                    );

                } else if ("EXAMPREP".equals(type)) {

                    tasks[taskCount++] = new ExamPrepTask(
                        studentId, id, subject, title,
                        deadline, priority, completed, extra
                    );

                } else {
                    continue;
                }

                addSubjectInternal(subject);
            }

        } catch (IOException e) {

            System.err.println(
                "Error loading planner tasks: " + e.getMessage()
            );
        }
    }

    public void saveSubjectsToFile() {

        File file = new File(subjectFilePath);

        if (file.getParentFile() != null) {
            file.getParentFile().mkdirs();
        }

        try (BufferedWriter writer =
                 new BufferedWriter(new FileWriter(file))) {

            for (int i = 0; i < subjectCount; i++) {

                writer.write(subjects[i]);
                writer.newLine();
            }

        } catch (IOException e) {

            System.err.println(
                "Error saving subjects: " + e.getMessage()
            );
        }
    }

    public void loadSubjectsFromFile() {

        File file = new File(subjectFilePath);

        if (!file.exists()) {
            return;
        }

        try (BufferedReader reader =
                 new BufferedReader(new FileReader(file))) {

            String line;

            while ((line = reader.readLine()) != null) {
                addSubjectInternal(line);
            }

        } catch (IOException e) {

            System.err.println(
                "Error loading subjects: " + e.getMessage()
            );
        }
    }
}
