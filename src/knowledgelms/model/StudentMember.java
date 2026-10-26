package knowledgelms.model;

/**
 * INHERITANCE — extends Member.
 * Students can borrow up to 3 books for 14 days.
 */
public class StudentMember extends Member {

    private String rollNumber;
    private String programme;     // e.g. B.Tech CSE

    public StudentMember() { super(); }

    public StudentMember(int memberId, String fullName, String email,
                         String phone, String address, String membershipDate,
                         String rollNumber, String programme) {
        super(memberId, fullName, email, phone, address, membershipDate, "Student");
        this.rollNumber = rollNumber;
        this.programme  = programme;
    }

    @Override public int    getBorrowLimit() { return 3; }
    @Override public String getMemberType()  { return "Student"; }

    public String getRollNumber() { return rollNumber; }
    public String getProgramme()  { return programme; }

    @Override
    public String toString() {
        return super.toString() + String.format(" | Roll: %s | %s", rollNumber, programme);
    }
}
