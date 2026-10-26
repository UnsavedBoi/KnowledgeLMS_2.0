package knowledgelms.model;

/**
 * Represents a library staff member.
 */
public class Librarian {

    private int    librarianId;
    private String fullName;
    private String email;
    private String phone;
    private String role;
    private String joinDate;

    public Librarian() {}

    public Librarian(int librarianId, String fullName, String email,
                     String phone, String role, String joinDate) {
        this.librarianId = librarianId;
        this.fullName    = fullName;
        this.email       = email;
        this.phone       = phone;
        this.role        = role;
        this.joinDate    = joinDate;
    }

    public int    getLibrarianId()           { return librarianId; }
    public void   setLibrarianId(int v)      { this.librarianId = v; }

    public String getFullName()              { return fullName; }
    public void   setFullName(String v)      { this.fullName = v; }

    public String getEmail()                 { return email; }
    public void   setEmail(String v)         { this.email = v; }

    public String getPhone()                 { return phone; }
    public void   setPhone(String v)         { this.phone = v; }

    public String getRole()                  { return role; }
    public void   setRole(String v)          { this.role = v; }

    public String getJoinDate()              { return joinDate; }
    public void   setJoinDate(String v)      { this.joinDate = v; }

    @Override
    public String toString() {
        return String.format("[%d] %-20s | %-18s | %s", librarianId, fullName, role, email);
    }
}
