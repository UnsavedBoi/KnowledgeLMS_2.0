package knowledgelms.model;

/**
 * Base class — ENCAPSULATION via private fields + getters/setters.
 * Parent of StudentMember and FacultyMember (INHERITANCE).
 */
public class Member implements Issuable {

    /** The only membership type in the system - every member is a Student. */
    public static final String TYPE_STUDENT = "Student";

    private int    memberId;
    private String fullName;
    private String email;
    private String phone;
    private String address;
    private String membershipDate;
    private String membershipType;

    public Member() {}

    public Member(int memberId, String fullName, String email,
                  String phone, String address,
                  String membershipDate, String membershipType) {
        this.memberId       = memberId;
        this.fullName       = fullName;
        this.email          = email;
        this.phone          = phone;
        this.address        = address;
        this.membershipDate = membershipDate;
        this.membershipType = membershipType;
    }

    // ── Issuable interface ───────────────────────────────────────────────────
    @Override public int    getBorrowLimit() { return 3; }          // default
    @Override public String getMemberType()  { return membershipType; }

    // ── Getters & Setters ────────────────────────────────────────────────────
    public int    getMemberId()       { return memberId; }
    public void   setMemberId(int v)  { this.memberId = v; }

    public String getFullName()          { return fullName; }
    public void   setFullName(String v)  { this.fullName = v; }

    public String getEmail()          { return email; }
    public void   setEmail(String v)  { this.email = v; }

    public String getPhone()          { return phone; }
    public void   setPhone(String v)  { this.phone = v; }

    public String getAddress()          { return address; }
    public void   setAddress(String v)  { this.address = v; }

    public String getMembershipDate()          { return membershipDate; }
    public void   setMembershipDate(String v)  { this.membershipDate = v; }

    public String getMembershipType()          { return membershipType; }
    public void   setMembershipType(String v)  { this.membershipType = v; }

    @Override
    public String toString() {
        return String.format("[%d] %-20s | %-10s | %s | %s",
                memberId, fullName, membershipType, email, phone);
    }
}
