/** Base class for every account. Stores only the password HASH. */
public abstract class User {
    private final String username;
    private final String passwordHash;

    public User(String username, String passwordHash) {
        this.username = username;
        this.passwordHash = passwordHash;
    }

    public boolean login(String username, String password) {
        return this.username.equals(username) && passwordHash.equals(PasswordUtil.hash(password));
    }

    public String getUsername() {
        return username;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    /** Each subclass says what role it is (polymorphism). */
    public abstract String getRole();
}
