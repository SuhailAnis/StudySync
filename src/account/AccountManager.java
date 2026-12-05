package account;

import java.io.*;
import java.security.*;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public class AccountManager {

    private Student[] students = new Student[1000];
    private int studentCount = 0;

    private static final String FILE_NAME = "data/students.txt";

    // Constructor
    public AccountManager() throws IOException {
        loadStudents();
    }

    // Register a new student
    public Student register(String name, String email,
                            String password)
            throws IOException {

        name = name.trim();
        email = email.trim().toLowerCase(
            java.util.Locale.ROOT
        );

        if (name.isEmpty() || email.isEmpty()
                || password.isEmpty()) {
            throw new IllegalArgumentException(
                "All fields are required."
            );
        }

        if (name.matches("(?s).*[|\\r\\n].*")
                || email.matches("(?s).*[|\\r\\n].*")) {
            throw new IllegalArgumentException(
                "Invalid characters in name or email."
            );
        }

        if (!email.matches("[^\\s@]+@[^\\s@]+\\.[^\\s@]+")) {
            throw new IllegalArgumentException(
                "Please enter a valid email address."
            );
        }

        if (password.length() < 8) {
            throw new IllegalArgumentException(
                "Password must contain at least 8 characters."
            );
        }

        if (findStudent(email) != null) {
            throw new IllegalArgumentException(
                "This email is already registered."
            );
        }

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

        students[studentCount] = student;
        studentCount++;

        try {
            saveStudents();
        } catch (IOException e) {
            students[--studentCount] = null;
            throw e;
        }

        return student;
    }

    // Login validation
    public Student login(String email, String password)
            throws InvalidLoginException {

        Student student = findStudent(email.trim());

        if (student == null ||
            !verifyPassword(password,
                            student.getPasswordHash())) {

            throw new InvalidLoginException(
                "Incorrect email or password."
            );
        }

        return student;
    }

    // Search for a student by email
    public Student findStudent(String email) {

        for (int i = 0; i < studentCount; i++) {

            if (students[i].getEmail()
                    .equalsIgnoreCase(email)) {

                return students[i];
            }
        }

        return null;
    }

    // Generate a password hash with a random salt
    private String hashPassword(String password) {

        byte[] salt = new byte[16];
        new SecureRandom().nextBytes(salt);

        byte[] hash = deriveHash(password, salt);

        return Base64.getEncoder().encodeToString(salt)
            + ":" +
            Base64.getEncoder().encodeToString(hash);
    }

    // Check whether a password matches
    private boolean verifyPassword(String password,
                                   String storedHash) {

        try {
            String[] parts = storedHash.split(":");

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

    // Password hashing algorithm
    private byte[] deriveHash(String password, byte[] salt) {

        PBEKeySpec spec = new PBEKeySpec(
            password.toCharArray(), salt, 600000, 256
        );

        try {
            SecretKeyFactory factory =
                SecretKeyFactory.getInstance(
                    "PBKDF2WithHmacSHA256"
                );

            return factory.generateSecret(spec).getEncoded();

        } catch (GeneralSecurityException e) {

            throw new IllegalStateException(
                "Password hashing failed.", e
            );

        } finally {
            spec.clearPassword();
        }
    }

    // Save student accounts to a text file
    public void saveStudents() throws IOException {

        java.nio.file.Path target =
            java.nio.file.Path.of(FILE_NAME);

        java.nio.file.Files.createDirectories(
            target.getParent()
        );

        java.nio.file.Path temp =
            java.nio.file.Files.createTempFile(
                target.getParent(), "students-", ".tmp"
            );

        try {
            try (BufferedWriter writer =
                 java.nio.file.Files.newBufferedWriter(temp)) {

                for (int i = 0; i < studentCount; i++) {

                    writer.write(students[i].toFileString());
                    writer.newLine();
                }
            }

            java.nio.file.Files.move(
                temp, target,
                java.nio.file.StandardCopyOption.REPLACE_EXISTING
            );

        } finally {
            java.nio.file.Files.deleteIfExists(temp);
        }
    }

    // Load student accounts from the text file
    private void loadStudents() throws IOException {

        File file = new File(FILE_NAME);

        if (!file.exists()) {
            return;
        }

        try (BufferedReader reader =
             java.nio.file.Files.newBufferedReader(file.toPath())) {

            String line;

            while ((line = reader.readLine()) != null) {

                if (line.isBlank()) {
                    continue;
                }

                String[] details = line.split("\\|", -1);

                if (details.length != 4 ||
                    studentCount >= students.length) {

                    throw new IOException(
                        "Invalid student account file."
                    );
                }

                students[studentCount] = new Student(
                    details[0],
                    details[1],
                    details[2],
                    details[3]
                );

                studentCount++;
            }
        }
    }

    // Return total registered students
    public int getStudentCount() {
        return studentCount;
    }

    public void updateProfile(Student student, 
        String name, String email)
        throws IOException {
            
        name = name.trim();

        email = email.trim().toLowerCase(
            java.util.Locale.ROOT
        );

        if (name.isEmpty() || email.isEmpty()) {

            throw new IllegalArgumentException(
                "All fields are required."
            );
        }

        if (name.matches("(?s).*[|\\r\\n].*")
                || email.matches("(?s).*[|\\r\\n].*")) {

            throw new IllegalArgumentException(
                "Invalid characters in name or email."
            );
        }

        if (!email.matches("[^\\s@]+@[^\\s@]+\\.[^\\s@]+")) {

            throw new IllegalArgumentException(
                "Please enter a valid email address."
            );
        }

        Student existingStudent = findStudent(email);

        if (existingStudent != null
                && existingStudent != student) {

            throw new IllegalArgumentException(
                "This email is already registered."
            );
        }

        String oldName = student.getName();
        String oldEmail = student.getEmail();

        student.setName(name);
        student.setEmail(email);

        try {

            saveStudents();

        } catch (IOException e) {

            student.setName(oldName);
            student.setEmail(oldEmail);

            throw e;
        }
    }

}
