package bookshop.model;

/**
 * User is an ABSTRACT class - you can never do "new User(...)" directly.
 * It only exists to be extended by Admin and Staff, which must each
 * provide their own answer for getRole() and canManageBooks().
 */
public abstract class User {
    protected int userId;
    protected String username;
    protected String password;
    protected String fullName;

    public User(String username, String password, String fullName) {
        this.username = username;
        this.password = password;
        this.fullName = fullName;
    }

    public User(int userId, String username, String password, String fullName) {
        this(username, password, fullName);
        this.userId = userId;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    // ABSTRACT METHODS: no body here - every subclass MUST implement these
    public abstract String getRole();
    public abstract boolean canManageBooks();

    @Override
    public String toString() {
        return getRole() + "{id=" + userId + ", username='" + username + "', fullName='" + fullName + "'}";
    }
}