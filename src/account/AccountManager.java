
package account;

import java.io.*;
import java.security.*;
import java.util.Base64;
import java.util.Locale;
import java.nio.file.*;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public class AccountManager {

    // Array-based account storage
    private final Student[] students = new Student[1000];
    private final Teacher[] teachers = new Teacher[100];

    private int studentCount = 0;
    private int teacherCount = 0;

    // Separate account files
    private static final String STUDENT_FILE =
            "data/students.txt";

    private static final String TEACHER_FILE =
            "data/teachers.txt";

    // Constructor
    public AccountManager() throws IOException {
        loadStudents();
        loadTeachers();
    }

    // ==========================================
    // STUDENT REGISTRATION
    // ==========================================

    public Student register(String name, String email,
                            String password)
            throws IOException {

        name = name.trim();
        email = normalizeEmail(email);

        validateRegistration(name, email, password);

        if (studentCount >= students.length) {
            throw new IllegalStateException(
                    "Maximum student capacity reached."
            );
        }

        String studentId = String.format(
                "ST%04d", studentCount + 1
        );

        Student student = new Student(
                studentId,
                name,
                email,
                hashPassword(password)
        );

        students[studentCount++] = student;

        try {
            saveStudents();
        } catch (IOException e) {
            students[--studentCount] = null;
            throw e;
        }

        return student;
    }

    // ==========================================
    // TEACHER REGISTRATION
    // ==========================================

    public Teacher registerTeacher(
            String name,
            String email,
            String password,
            String invitationCode)
            throws IOException {

        String authorizedCode =
                System.getenv("STUDYSYNC_TEACHER_CODE");

        if (authorizedCode == null ||
                authorizedCode.isBlank()) {

            throw new IllegalStateException(
                    "Teacher registration is currently disabled."
            );
        }

        if (!authorizedCode.equals(invitationCode)) {

            throw new IllegalArgumentException(
                    "Invalid teacher invitation code."
            );
        }

        name = name.trim();
        email = normalizeEmail(email);

        validateRegistration(name, email, password);

        if (teacherCount >= teachers.length) {

            throw new IllegalStateException(
                    "Maximum teacher capacity reached."
            );
        }

        String teacherId = String.format(
                "TC%04d", teacherCount + 1
        );

        Teacher teacher = new Teacher(
                teacherId,
                name,
                email,
                hashPassword(password)
        );

        teachers[teacherCount++] = teacher;

        try {
            saveTeachers();
        } catch (IOException e) {
            teachers[--teacherCount] = null;
            throw e;
        }

        return teacher;
    }

    // ==========================================
    // REGISTRATION VALIDATION
    // ==========================================

    private void validateRegistration(
            String name,
            String email,
            String password) {

        validateProfileInformation(name, email);

        if (password == null || password.isEmpty()) {

            throw new IllegalArgumentException(
                    "Password is required."
            );
        }

        if (password.length() < 8) {

            throw new IllegalArgumentException(
                    "Password must contain at least 8 characters."
            );
        }

        if (findAccount(email) != null) {

            throw new IllegalArgumentException(
                    "This email is already registered."
            );
        }
    }

    private void validateProfileInformation(
            String name, String email) {

        if (name.isEmpty() || email.isEmpty()) {

            throw new IllegalArgumentException(
                    "All fields are required."
            );
        }

        if (name.matches("(?s).*[|\\r\\n].*") ||
                email.matches("(?s).*[|\\r\\n].*")) {

            throw new IllegalArgumentException(
                    "Invalid characters in name or email."
            );
        }

        if (!email.matches(
                "[^\\s@]+@[^\\s@]+\\.[^\\s@]+")) {

            throw new IllegalArgumentException(
                    "Please enter a valid email address."
            );
        }
    }

    private String normalizeEmail(String email) {

        return email.trim().toLowerCase(Locale.ROOT);
    }

    // ==========================================
    // EXISTING STUDENT LOGIN
    // ==========================================

    public Student login(String email, String password)
            throws InvalidLoginException {

        Student student = findStudent(email.trim());

        if (student == null ||
                !verifyPassword(
                        password,
                        student.getPasswordHash())) {

            throw new InvalidLoginException(
                    "Incorrect email or password."
            );
        }

        return student;
    }

    // ==========================================
    // TEACHER LOGIN
    // ==========================================

    public Teacher loginTeacher(
            String email, String password)
            throws InvalidLoginException {

        Teacher teacher = findTeacher(email.trim());

        if (teacher == null ||
                !verifyPassword(
                        password,
                        teacher.getPasswordHash())) {

            throw new InvalidLoginException(
                    "Incorrect email or password."
            );
        }

        return teacher;
    }

    // ==========================================
    // ROLE-BASED LOGIN
    // ==========================================

    public Account loginAccount(
            String email, String password)
            throws InvalidLoginException {

        Account account = findAccount(email.trim());

        if (account == null ||
                !verifyPassword(
                        password,
                        account.getPasswordHash())) {

            throw new InvalidLoginException(
                    "Incorrect email or password."
            );
        }

        return account;
    }

    public Account loginAccount(
            String email,
            String password,
            AccountRole role)
            throws InvalidLoginException {

        Account account = loginAccount(email, password);

        if (account.getRole() != role) {

            throw new InvalidLoginException(
                    "Incorrect credentials for the selected account type."
            );
        }

        return account;
    }

    // ==========================================
    // SEARCH ACCOUNTS
    // ==========================================

    public Student findStudent(String email) {

        for (int i = 0; i < studentCount; i++) {

            if (students[i].getEmail()
                    .equalsIgnoreCase(email)) {

                return students[i];
            }
        }

        return null;
    }

    public Teacher findTeacher(String email) {

        for (int i = 0; i < teacherCount; i++) {

            if (teachers[i].getEmail()
                    .equalsIgnoreCase(email)) {

                return teachers[i];
            }
        }

        return null;
    }

    public Account findAccount(String email) {

        Student student = findStudent(email);

        if (student != null) {
            return student;
        }

        return findTeacher(email);
    }

    // ==========================================
    // PASSWORD SECURITY
    // ==========================================

    private String hashPassword(String password) {

        byte[] salt = new byte[16];

        new SecureRandom().nextBytes(salt);

        byte[] hash = deriveHash(password, salt);

        return Base64.getEncoder()
                .encodeToString(salt)
                + ":" +
                Base64.getEncoder()
                .encodeToString(hash);
    }

    private boolean verifyPassword(
            String password, String storedHash) {

        try {

            String[] parts = storedHash.split(":");

            if (parts.length != 2) {
                return false;
            }

            byte[] salt = Base64.getDecoder()
                    .decode(parts[0]);

            byte[] expected = Base64.getDecoder()
                    .decode(parts[1]);

            byte[] actual = deriveHash(password, salt);

            return MessageDigest.isEqual(expected, actual);

        } catch (IllegalArgumentException |
                 IndexOutOfBoundsException e) {

            return false;
        }
    }

    private byte[] deriveHash(
            String password, byte[] salt) {

        PBEKeySpec spec = new PBEKeySpec(
                password.toCharArray(),
                salt,
                600000,
                256
        );

        try {

            SecretKeyFactory factory =
                    SecretKeyFactory.getInstance(
                            "PBKDF2WithHmacSHA256"
                    );

            return factory.generateSecret(spec)
                    .getEncoded();

        } catch (GeneralSecurityException e) {

            throw new IllegalStateException(
                    "Password hashing failed.", e
            );

        } finally {

            spec.clearPassword();
        }
    }

    // ==========================================
    // SAVE ACCOUNTS
    // ==========================================

    public void saveStudents() throws IOException {

        saveAccounts(
                students,
                studentCount,
                STUDENT_FILE,
                "students-"
        );
    }

    public void saveTeachers() throws IOException {

        saveAccounts(
                teachers,
                teacherCount,
                TEACHER_FILE,
                "teachers-"
        );
    }

    private void saveAccounts(
            Account[] accounts,
            int count,
            String fileName,
            String prefix)
            throws IOException {

        Path target = Path.of(fileName);

        Files.createDirectories(target.getParent());

        Path temp = Files.createTempFile(
                target.getParent(),
                prefix,
                ".tmp"
        );

        try {

            try (BufferedWriter writer =
                         Files.newBufferedWriter(temp)) {

                for (int i = 0; i < count; i++) {

                    writer.write(
                            accounts[i].toFileString()
                    );

                    writer.newLine();
                }
            }

            Files.move(
                    temp,
                    target,
                    StandardCopyOption.REPLACE_EXISTING
            );

        } finally {

            Files.deleteIfExists(temp);
        }
    }

    // ==========================================
    // LOAD STUDENTS
    // ==========================================

    private void loadStudents() throws IOException {

        Path file = Path.of(STUDENT_FILE);

        if (!Files.exists(file)) {
            return;
        }

        try (BufferedReader reader =
                     Files.newBufferedReader(file)) {

            String line;

            while ((line = reader.readLine()) != null) {

                if (line.isBlank()) {
                    continue;
                }

                String[] details =
                        line.split("\\|", -1);

                if (details.length != 4 ||
                        studentCount >= students.length) {

                    throw new IOException(
                            "Invalid student account file."
                    );
                }

                students[studentCount++] = new Student(
                        details[0],
                        details[1],
                        details[2],
                        details[3]
                );
            }
        }
    }

    // ==========================================
    // LOAD TEACHERS
    // ==========================================

    private void loadTeachers() throws IOException {

        Path file = Path.of(TEACHER_FILE);

        if (!Files.exists(file)) {
            return;
        }

        try (BufferedReader reader =
                     Files.newBufferedReader(file)) {

            String line;

            while ((line = reader.readLine()) != null) {

                if (line.isBlank()) {
                    continue;
                }

                String[] details =
                        line.split("\\|", -1);

                if (details.length != 4 ||
                        teacherCount >= teachers.length) {

                    throw new IOException(
                            "Invalid teacher account file."
                    );
                }

                teachers[teacherCount++] = new Teacher(
                        details[0],
                        details[1],
                        details[2],
                        details[3]
                );
            }
        }
    }

    // ==========================================
    // ACCOUNT STATISTICS
    // ==========================================

   public int getStudentCount() {
    return studentCount;
}

public int getTeacherCount() {
    return teacherCount;
}

// Retrieve all registered students for the Teacher Portal
public Student[] getAllStudents(Teacher teacher) {

    if (teacher == null ||
            findTeacher(teacher.getEmail()) != teacher) {

        throw new SecurityException(
            "Teacher access required."
        );
    }

    Student[] registeredStudents = new Student[studentCount];

    System.arraycopy(
        students, 0,
        registeredStudents, 0,
        studentCount
    );

    return registeredStudents;
}

    // ==========================================
    // UPDATE PROFILE
    // ==========================================

    public void updateProfile(
            Student student,
            String name,
            String email)
            throws IOException {

        updateProfile((Account) student, name, email);
    }

    public void updateProfile(
            Account account,
            String name,
            String email)
            throws IOException {

        if (account == null ||
                findAccount(account.getEmail()) != account) {

            throw new IllegalArgumentException(
                    "Invalid account."
            );
        }

        name = name.trim();
        email = normalizeEmail(email);

        validateProfileInformation(name, email);

        Account existingAccount = findAccount(email);

        if (existingAccount != null &&
                existingAccount != account) {

            throw new IllegalArgumentException(
                    "This email is already registered."
            );
        }

        String oldName = account.getName();
        String oldEmail = account.getEmail();

        account.setName(name);
        account.setEmail(email);

        try {

            if (account.getRole() == AccountRole.STUDENT) {

                saveStudents();

            } else {

                saveTeachers();
            }

        } catch (IOException e) {

            account.setName(oldName);
            account.setEmail(oldEmail);

            throw e;
        }
    }
}
