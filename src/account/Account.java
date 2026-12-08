
package account;

public abstract class Account {

    private final String accountId;
    private String name;
    private String email;
    private String passwordHash;

    public Account(String accountId, String name,
                   String email, String passwordHash) {

        this.accountId = accountId;
        this.name = name;
        this.email = email;
        this.passwordHash = passwordHash;
    }

    public String getAccountId() {
        return accountId;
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

    public void setName(String name) {
        this.name = name;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public abstract AccountRole getRole();

    public String toFileString() {
        return accountId + "|" + name + "|" +
               email + "|" + passwordHash;
    }

    @Override
    public String toString() {
        return accountId + " - " + name;
    }
}
