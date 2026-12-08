
package account;

public class Student extends Account {

    // Constructor
    public Student(String studentId, String name,
                   String email, String passwordHash) {

        super(studentId, name, email, passwordHash);
    }

    // Return student ID
    public String getStudentId() {
        return getAccountId();
    }

    // Return account role
    @Override
    public AccountRole getRole() {
        return AccountRole.STUDENT;
    }
}
