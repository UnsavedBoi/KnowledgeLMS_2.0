package knowledgelms.service;

import knowledgelms.dao.*;
import knowledgelms.model.*;

import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

/**
 * Service layer — sits between the console UI and the DAOs.
 * Contains business rules (borrow limits, due-day defaults, etc.)
 * Demonstrates EXCEPTION HANDLING.
 */
public class LibraryService {

    /** Single source of truth for the password-length rule (also used by the console UI). */
    public static final int MIN_PASSWORD_LENGTH = 6;

    /** How many days a member may keep an issued book (same for every member). */
    public static final int LOAN_DAYS = 14;

    private static final Pattern EMAIL_PATTERN =
        Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9-]+(\\.[A-Za-z0-9-]+)*\\.[A-Za-z]{2,}$");

    private final BookDAO        bookDAO        = new BookDAO();
    private final MemberDAO      memberDAO      = new MemberDAO();
    private final TransactionDAO transactionDAO = new TransactionDAO();
    private final CategoryDAO    categoryDAO    = new CategoryDAO();
    private final LibrarianDAO   librarianDAO   = new LibrarianDAO();
    private final AuthDAO        authDAO        = new AuthDAO();

    // ── BOOK operations ──────────────────────────────────────────────────────

    public List<Book> getAllBooks() {
        try { return bookDAO.getAllBooks(); }
        catch (SQLException e) { throw new RuntimeException("Error fetching books: " + e.getMessage(), e); }
    }

    public List<Book> searchBooks(String keyword) {
        try { return bookDAO.searchBooks(keyword); }
        catch (SQLException e) { throw new RuntimeException("Error searching books: " + e.getMessage(), e); }
    }

    public Book getBookById(int id) {
        try { return bookDAO.getBookById(id); }
        catch (SQLException e) { throw new RuntimeException("Error fetching book: " + e.getMessage(), e); }
    }

    public String addBook(Book b, int categoryId) {
        try {
            boolean ok = bookDAO.addBook(b, categoryId);
            return ok ? "OK" : "ERROR";
        } catch (SQLException e) {
            if (e.getMessage() != null && e.getMessage().contains("Duplicate entry")) {
                return "DUPLICATE_ISBN";
            }
            throw new RuntimeException("Error adding book: " + e.getMessage(), e);
        }
    }

    public String deleteBook(int bookId) {
        try { return bookDAO.deleteBook(bookId); }
        catch (SQLException e) { throw new RuntimeException("Error deleting book: " + e.getMessage(), e); }
    }

    // ── CATEGORY operations ──────────────────────────────────────────────────

    public Map<Integer, String> getAllCategories() {
        try { return categoryDAO.getAllCategories(); }
        catch (SQLException e) { throw new RuntimeException("Error fetching categories: " + e.getMessage(), e); }
    }

    public int addCategory(String name, String description) {
        try { return categoryDAO.addCategory(name, description); }
        catch (SQLException e) { throw new RuntimeException("Error adding category: " + e.getMessage(), e); }
    }

    // ── AUTHENTICATION ───────────────────────────────────────────────────────

    /**
     * Verify email + password for a Member or a Librarian.
     * @return the logged-in user, or null if the credentials are wrong.
     */
    public LoggedInUser login(String email, String password) {
        try { return authDAO.authenticate(email, password); }
        catch (SQLException e) { throw new RuntimeException("Error during login: " + e.getMessage(), e); }
    }

    // ── ACCOUNT self-service (a logged-in user edits their OWN account) ──────

    /**
     * Change the logged-in user's email. The current password must be supplied.
     * @return "OK", "WRONG_PASSWORD", "INVALID_EMAIL", "SAME_EMAIL", "DUPLICATE" or "ERROR"
     */
    public String changeEmail(LoggedInUser user, String currentPassword, String newEmail) {
        try {
            if (!authDAO.verifyPassword(user, currentPassword)) return "WRONG_PASSWORD";
            if (!isValidEmail(newEmail))                         return "INVALID_EMAIL";
            if (newEmail.equalsIgnoreCase(user.getEmail()))      return "SAME_EMAIL";
            if (authDAO.isEmailTaken(newEmail))                  return "DUPLICATE";
            return authDAO.updateEmail(user, newEmail) ? "OK" : "ERROR";
        } catch (SQLException e) {
            if (e.getMessage() != null && e.getMessage().contains("Duplicate entry")) return "DUPLICATE";
            throw new RuntimeException("Error changing email: " + e.getMessage(), e);
        }
    }

    /**
     * Change the logged-in user's password. The current password must be supplied.
     * @return "OK", "WRONG_PASSWORD", "TOO_SHORT", "SAME_PASSWORD" or "ERROR"
     */
    public String changePassword(LoggedInUser user, String currentPassword, String newPassword) {
        try {
            if (!authDAO.verifyPassword(user, currentPassword)) return "WRONG_PASSWORD";
            if (newPassword.length() < MIN_PASSWORD_LENGTH)     return "TOO_SHORT";
            if (newPassword.equals(currentPassword))            return "SAME_PASSWORD";
            return authDAO.updatePassword(user, newPassword) ? "OK" : "ERROR";
        } catch (SQLException e) {
            throw new RuntimeException("Error changing password: " + e.getMessage(), e);
        }
    }

    private static boolean isValidEmail(String email) {
        return email != null && email.length() <= 150 && EMAIL_PATTERN.matcher(email).matches();
    }

    // ── LIBRARIAN operations ─────────────────────────────────────────────────

    public List<Librarian> getAllLibrarians() {
        try { return librarianDAO.getAllLibrarians(); }
        catch (SQLException e) { throw new RuntimeException("Error fetching librarians: " + e.getMessage(), e); }
    }

    public Librarian getLibrarianById(int id) {
        try { return librarianDAO.getLibrarianById(id); }
        catch (SQLException e) { throw new RuntimeException("Error fetching librarian: " + e.getMessage(), e); }
    }

    public List<Librarian> searchLibrarians(String keyword) {
        try { return librarianDAO.searchLibrarians(keyword); }
        catch (SQLException e) { throw new RuntimeException("Error searching librarians: " + e.getMessage(), e); }
    }

    public String addLibrarian(Librarian l, String password) {
        try {
            boolean ok = librarianDAO.addLibrarian(l, password);
            return ok ? "OK" : "ERROR";
        } catch (SQLException e) {
            if (e.getMessage() != null && e.getMessage().contains("Duplicate entry"))
                return "DUPLICATE";
            throw new RuntimeException("Error adding librarian: " + e.getMessage(), e);
        }
    }

    public String deleteLibrarian(int librarianId) {
        try { return librarianDAO.deleteLibrarian(librarianId); }
        catch (SQLException e) { throw new RuntimeException("Error deleting librarian: " + e.getMessage(), e); }
    }

    // ── MEMBER operations ────────────────────────────────────────────────────

    public List<Member> getAllMembers() {
        try { return memberDAO.getAllMembers(); }
        catch (SQLException e) { throw new RuntimeException("Error fetching members: " + e.getMessage(), e); }
    }

    public List<Member> searchMembers(String keyword) {
        try { return memberDAO.searchMembers(keyword); }
        catch (SQLException e) { throw new RuntimeException("Error searching members: " + e.getMessage(), e); }
    }

    public Member getMemberById(int id) {
        try { return memberDAO.getMemberById(id); }
        catch (SQLException e) { throw new RuntimeException("Error fetching member: " + e.getMessage(), e); }
    }

    public String addMember(Member m, String password) {
        try {
            m.setMembershipType(Member.TYPE_STUDENT);   // every member is a Student
            boolean ok = memberDAO.addMember(m, password);
            return ok ? "OK" : "ERROR";
        } catch (SQLException e) {
            if (e.getMessage() != null && e.getMessage().contains("Duplicate entry"))
                return "DUPLICATE";
            throw new RuntimeException("Error adding member: " + e.getMessage(), e);
        }
    }

    /** @return "OK", "DUPLICATE" (phone/email already used) or "ERROR" */
    public String updateMember(Member m) {
        try {
            return memberDAO.updateMember(m) ? "OK" : "ERROR";
        } catch (SQLException e) {
            if (e.getMessage() != null && e.getMessage().contains("Duplicate entry")) return "DUPLICATE";
            throw new RuntimeException("Error updating member: " + e.getMessage(), e);
        }
    }

    // ── TRANSACTION operations ───────────────────────────────────────────────

    /**
     * Issue a book — enforces borrow limit and book availability.
     * @return  "OK"           on success
     *          "LIMIT"        if member has reached their borrow limit
     *          "UNAVAILABLE"  if no copies available
     *          "NOT_FOUND"    if member/book doesn't exist
     */
    public String issueBook(int memberId, int bookId, int librarianId) {
        try {
            Member member = memberDAO.getMemberById(memberId);
            Book   book   = bookDAO.getBookById(bookId);

            if (member == null || book == null) return "NOT_FOUND";
            if (!book.isAvailable())            return "UNAVAILABLE";

            int activeCount = memberDAO.activeIssueCount(memberId);
            if (activeCount >= member.getBorrowLimit()) return "LIMIT";

            boolean ok = transactionDAO.issueBook(memberId, bookId, librarianId, LOAN_DAYS);
            if (ok) bookDAO.decrementAvailable(bookId);
            return ok ? "OK" : "ERROR";
        } catch (SQLException e) {
            throw new RuntimeException("Error issuing book: " + e.getMessage(), e);
        }
    }

    /**
     * Return a book — calculates fine automatically.
     * @return fine amount, or -1 if transaction not found / already returned.
     */
    public double returnBook(int transactionId, int bookId) {
        try {
            double fine = transactionDAO.returnBook(transactionId);
            if (fine >= 0) bookDAO.incrementAvailable(bookId);
            return fine;
        } catch (SQLException e) {
            throw new RuntimeException("Error returning book: " + e.getMessage(), e);
        }
    }

    public List<Transaction> getActiveTransactions() {
        try { return transactionDAO.getActiveTransactions(); }
        catch (SQLException e) { throw new RuntimeException("Error fetching transactions: " + e.getMessage(), e); }
    }

    public List<Transaction> getOverdueTransactions() {
        try { return transactionDAO.getOverdueTransactions(); }
        catch (SQLException e) { throw new RuntimeException("Error fetching overdue: " + e.getMessage(), e); }
    }

    public List<Transaction> getMemberHistory(int memberId) {
        try { return transactionDAO.getMemberHistory(memberId); }
        catch (SQLException e) { throw new RuntimeException("Error fetching history: " + e.getMessage(), e); }
    }

    public List<Transaction> getAllTransactions() {
        try { return transactionDAO.getAllTransactions(); }
        catch (SQLException e) { throw new RuntimeException("Error fetching all transactions: " + e.getMessage(), e); }
    }
}
