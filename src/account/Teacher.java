
package account;

public class Teacher extends Account {

    // Constructor
    public Teacher(String teacherId, String name,
                   String email, String passwordHash) {

        super(teacherId, name, email, passwordHash);
    }

    // Return teacher ID
    public String getTeacherId() {
        return getAccountId();
    }

    // Return account role
    @Override
    public AccountRole getRole() {
        return AccountRole.TEACHER;
    }
}
