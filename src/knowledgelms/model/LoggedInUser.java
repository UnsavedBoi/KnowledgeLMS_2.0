package knowledgelms.model;

/**
 * Immutable snapshot of the person who has successfully logged in.
 * Works for both library Members (students / faculty) and Librarians (staff).
 * ENCAPSULATION: all fields are private final, exposed only through getters.
 */
public class LoggedInUser {

    public static final String TYPE_MEMBER    = "Member";
    public static final String TYPE_LIBRARIAN = "Librarian";

    private final int    userId;
    private final String fullName;
    private final String email;
    private final String userType;    // TYPE_MEMBER or TYPE_LIBRARIAN
    private final String roleLabel;   // MembershipType for members, Role for librarians

    public LoggedInUser(int userId, String fullName, String email,
                        String userType, String roleLabel) {
        this.userId    = userId;
        this.fullName  = fullName;
        this.email     = email;
        this.userType  = userType;
        this.roleLabel = roleLabel;
    }

    public int    getUserId()    { return userId; }
    public String getFullName()  { return fullName; }
    public String getEmail()     { return email; }
    public String getUserType()  { return userType; }
    public String getRoleLabel() { return roleLabel; }

    public boolean isLibrarian() { return TYPE_LIBRARIAN.equals(userType); }

    /** Objects here are immutable, so an email change produces an updated copy. */
    public LoggedInUser withEmail(String newEmail) {
        return new LoggedInUser(userId, fullName, newEmail, userType, roleLabel);
    }

    public LoggedInUser withFullName(String newFullName) {
        return new LoggedInUser(userId, newFullName, email, userType, roleLabel);
    }

    @Override
    public String toString() {
        return fullName + " (" + roleLabel + ")";
    }
}
