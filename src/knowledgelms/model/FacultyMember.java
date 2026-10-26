package knowledgelms.model;

/**
 * INHERITANCE — extends Member.
 * Faculty can borrow up to 6 books for 30 days.
 */
public class FacultyMember extends Member {

    private String employeeId;
    private String department;

    public FacultyMember() { super(); }

    public FacultyMember(int memberId, String fullName, String email,
                         String phone, String address, String membershipDate,
                         String employeeId, String department) {
        super(memberId, fullName, email, phone, address, membershipDate, "Premium");
        this.employeeId = employeeId;
        this.department = department;
    }

    @Override public int    getBorrowLimit() { return 6; }
    @Override public String getMemberType()  { return "Faculty / Premium"; }

    public String getEmployeeId() { return employeeId; }
    public String getDepartment() { return department; }

    @Override
    public String toString() {
        return super.toString() + String.format(" | EmpID: %s | Dept: %s", employeeId, department);
    }
}
