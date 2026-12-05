
package account;

public class Student {

    // Student attributes
    private String studentId;
    private String name;
    private String email;
    private String passwordHash;

    // Constructor
    public Student(String studentId, String name,
                   String email, String passwordHash) {

        this.studentId = studentId;
        this.name = name;
        this.email = email;
        this.passwordHash = passwordHash;
    }

    // Getter methods
    public String getStudentId() {
        return studentId;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    // Setter methods
    public void setName(String name) {
        this.name = name;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    // Convert student information into file format
    public String toFileString() {
        return studentId + "|" + name + "|" +
               email + "|" + passwordHash;
    }

    @Override
    public String toString() {
        return studentId + " - " + name;
    }
}
