package planner;

import java.io.*;

public class StudyPlannerManager {
    private static final int MAX_TASKS = 100;
    private static final int MAX_SUBJECTS = 30;
    private static final String FILE_PATH = "data/planner_tasks.txt";
    private static final String DEFAULT_STUDENT_ID = "STU001";

    private StudyItem[] tasks;
    private int taskCount;

    private String[] subjects;
    private int subjectCount;

    public StudyPlannerManager() {
        tasks = new StudyItem[MAX_TASKS];
        taskCount = 0;

        subjects = new String[MAX_SUBJECTS];
        subjectCount = 0;

        addSubjectInternal("WIX1002 - FOP");
        addSubjectInternal("Mathematics");
        addSubjectInternal("Computer Systems");

        loadTasksFromFile();
    }

    private void addSubjectInternal(String subjectName) {
        if (subjectName == null || subjectName.trim().isEmpty()) return;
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

    public void addSubject(String subjectName) throws InvalidTaskInputException, PlannerStorageFullException {
        if (subjectName == null || subjectName.trim().isEmpty()) {
            throw new InvalidTaskInputException("Subject name cannot be empty.");
        }
        String clean = subjectName.trim();
        for (int i = 0; i < subjectCount; i++) {
            if (subjects[i].equalsIgnoreCase(clean)) {
                throw new InvalidTaskInputException("Subject '" + clean + "' already exists.");
            }
        }
        if (subjectCount >= MAX_SUBJECTS) {
            throw new PlannerStorageFullException("Maximum subject limit (" + MAX_SUBJECTS + ") reached.");
        }
        subjects[subjectCount++] = clean;
    }

    public String[] getSubjects() {
        String[] activeSubjects = new String[subjectCount];
        for (int i = 0; i < subjectCount; i++) {
            activeSubjects[i] = subjects[i];
        }
        return activeSubjects;
    }

    public void addTask(String category, String subject, String title, String deadline,
                        String priority, String extraDetail)
            throws InvalidTaskInputException, PlannerStorageFullException {

        if (taskCount >= MAX_TASKS) {
            throw new PlannerStorageFullException("Task storage is full (max " + MAX_TASKS + " tasks).");
        }
        if (subject == null || subject.trim().isEmpty()) {
            throw new InvalidTaskInputException("Please select or add a subject.");
        }
        if (title == null || title.trim().isEmpty()) {
            throw new InvalidTaskInputException("Task title cannot be empty.");
        }
        if (deadline == null || !deadline.trim().matches("\\d{4}-\\d{2}-\\d{2}")) {
            throw new InvalidTaskInputException("Invalid deadline format! Use YYYY-MM-DD (e.g., 2026-12-10).");
        }
        if (title.contains("|") || extraDetail.contains("|")) {
            throw new InvalidTaskInputException("Input cannot contain the '|' character.");
        }

        String cleanExtra = (extraDetail == null || extraDetail.trim().isEmpty()) ? "General" : extraDetail.trim();
        String id = "T" + String.format("%03d", taskCount + 1);

        StudyItem newItem;
        if ("Assignment".equalsIgnoreCase(category)) {
            newItem = new AssignmentTask(DEFAULT_STUDENT_ID, id, subject.trim(), title.trim(), deadline.trim(), priority, false, cleanExtra);
        } else {
            newItem = new ExamPrepTask(DEFAULT_STUDENT_ID, id, subject.trim(), title.trim(), deadline.trim(), priority, false, cleanExtra);
        }

        tasks[taskCount++] = newItem;
        addSubjectInternal(subject);
        saveTasksToFile();
    }

    public void toggleTaskCompletion(int index) throws InvalidTaskInputException {
        if (index < 0 || index >= taskCount) {
            throw new InvalidTaskInputException("Please select a valid task from the table.");
        }
        tasks[index].setCompleted(!tasks[index].isCompleted());
        saveTasksToFile();
    }

    public void deleteTask(int index) throws InvalidTaskInputException {
        if (index < 0 || index >= taskCount) {
            throw new InvalidTaskInputException("Please select a valid task to delete.");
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

    public void saveTasksToFile() {
        File file = new File(FILE_PATH);
        if (file.getParentFile() != null) {
            file.getParentFile().mkdirs();
        }
        try (PrintWriter writer = new PrintWriter(new FileWriter(file))) {
            for (int i = 0; i < taskCount; i++) {
                writer.println(tasks[i].toFileString());
            }
        } catch (IOException e) {
            System.err.println("Error saving planner tasks: " + e.getMessage());
        }
    }

    public void loadTasksFromFile() {
        File file = new File(FILE_PATH);
        if (!file.exists()) {
            return;
        }
        taskCount = 0;
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null && taskCount < MAX_TASKS) {
                String[] parts = line.split("\\|");
                if (parts.length == 9) {
                    String type = parts[0];
                    String studentId = parts[1];
                    String id = parts[2];
                    String subject = parts[3];
                    String title = parts[4];
                    String deadline = parts[5];
                    String priority = parts[6];
                    boolean completed = Boolean.parseBoolean(parts[7]);
                    String extra = parts[8];

                    if ("ASSIGNMENT".equals(type)) {
                        tasks[taskCount++] = new AssignmentTask(studentId, id, subject, title, deadline, priority, completed, extra);
                    } else if ("EXAMPREP".equals(type)) {
                        tasks[taskCount++] = new ExamPrepTask(studentId, id, subject, title, deadline, priority, completed, extra);
                    }
                    addSubjectInternal(subject);
                }
            }
        } catch (IOException e) {
            System.err.println("Error loading planner tasks: " + e.getMessage());
        }
    }
}