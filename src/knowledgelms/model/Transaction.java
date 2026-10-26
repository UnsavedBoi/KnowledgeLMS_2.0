package knowledgelms.model;

/**
 * Represents a book issue / return transaction.
 */
public class Transaction {

    private int    transactionId;
    private int    memberId;
    private int    bookId;
    private int    librarianId;
    private String memberName;
    private String bookTitle;
    private String librarianName;
    private String issueDate;
    private String dueDate;
    private String returnDate;      // null = not returned yet
    private double fineAmount;
    private String status;
    private String remarks;

    public Transaction() {}

    // ── Getters & Setters ────────────────────────────────────────────────────
    public int    getTransactionId()             { return transactionId; }
    public void   setTransactionId(int v)        { this.transactionId = v; }

    public int    getMemberId()                  { return memberId; }
    public void   setMemberId(int v)             { this.memberId = v; }

    public int    getBookId()                    { return bookId; }
    public void   setBookId(int v)               { this.bookId = v; }

    public int    getLibrarianId()               { return librarianId; }
    public void   setLibrarianId(int v)          { this.librarianId = v; }

    public String getMemberName()                { return memberName; }
    public void   setMemberName(String v)        { this.memberName = v; }

    public String getBookTitle()                 { return bookTitle; }
    public void   setBookTitle(String v)         { this.bookTitle = v; }

    public String getLibrarianName()             { return librarianName; }
    public void   setLibrarianName(String v)     { this.librarianName = v; }

    public String getIssueDate()                 { return issueDate; }
    public void   setIssueDate(String v)         { this.issueDate = v; }

    public String getDueDate()                   { return dueDate; }
    public void   setDueDate(String v)           { this.dueDate = v; }

    public String getReturnDate()                { return returnDate; }
    public void   setReturnDate(String v)        { this.returnDate = v; }

    public double getFineAmount()                { return fineAmount; }
    public void   setFineAmount(double v)        { this.fineAmount = v; }

    public String getStatus()                    { return status; }
    public void   setStatus(String v)            { this.status = v; }

    public String getRemarks()                   { return remarks; }
    public void   setRemarks(String v)           { this.remarks = v; }

    @Override
    public String toString() {
        return String.format(
            "[%d] Member: %-15s | Book: %-30s | Issued: %s | Due: %s | Status: %-8s | Fine: Rs.%.2f",
            transactionId, memberName, bookTitle, issueDate, dueDate, status, fineAmount);
    }
}
