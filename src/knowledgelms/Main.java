package knowledgelms;

import knowledgelms.model.*;
import knowledgelms.model.Librarian;
import knowledgelms.service.LibraryService;
import knowledgelms.util.ConsoleUtil;
import knowledgelms.util.DBConnection;

import java.util.List;
import java.util.Map;
import java.util.Scanner;

/**
 * ╔══════════════════════════════════════════════════════════════╗
 *  KnowledgeLMS_2.0 — Library Management System
 *  Manipal University Jaipur | RDBMS + Java OOP Mini Project
 * ╚══════════════════════════════════════════════════════════════╝
 *
 *  OOP Concepts demonstrated:
 *  ✔ Encapsulation  — private fields + getters/setters in all model classes
 *  ✔ Inheritance    — StudentMember, FacultyMember extend Member
 *  ✔ Interface      — Issuable implemented by Member subclasses
 *  ✔ Exception Handling — try-catch in service and DAO layers
 */
public class  Main {

    private static final LibraryService service = new LibraryService();
    private static final Scanner        sc      = new Scanner(System.in);
    private static LoggedInUser         currentUser;   // set after a successful login

    public static void main(String[] args) {
        showBanner();
        try {
            // Verify DB connection on startup
            DBConnection.getConnection();
            ConsoleUtil.printSuccess("Connected to database KnowledgeLMS_2.0");
        } catch (Exception e) {
            ConsoleUtil.printError("Cannot connect to database: " + e.getMessage());
            ConsoleUtil.printInfo("Check DBConnection.java — update USER / PASSWORD / URL");
            return;
        }

        // Nobody gets past this point without valid credentials
        if (!loginScreen()) {
            DBConnection.closeConnection();
            return;
        }

        boolean running = true;
        while (running) {
            showMainMenu();
            int choice = ConsoleUtil.readInt("Enter choice");

            int next = 4;
            int reportsChoice = currentUser.isLibrarian() ? next++ : -1;
            int librarianChoice = canManageLibrarians() ? next++ : -1;
            int accountChoice = next;

            if (choice == 1) {
                bookMenu();
            } else if (choice == 2) {
                if (currentUser.isLibrarian()) memberMenu(); else studentMemberMenu();
            } else if (choice == 3) {
                transactionMenu();
            } else if (choice == reportsChoice) {
                reportsMenu();
            } else if (choice == librarianChoice) {
                librarianMenu();
            } else if (choice == accountChoice) {
                accountMenu();
            } else if (choice == 0) {
                running = false;
            } else {
                ConsoleUtil.printError("Invalid option. Try again.");
            }
        }
        DBConnection.closeConnection();
        System.out.println(ConsoleUtil.CYAN + ConsoleUtil.BOLD
            + "\n  Goodbye! — KnowledgeLMS_2.0 session ended.\n" + ConsoleUtil.RESET);
    }

    // ════════════════════════════════════════════════════════════════
    //  LOGIN
    // ════════════════════════════════════════════════════════════════
    private static boolean loginScreen() {
        final int maxAttempts = 3;
        ConsoleUtil.printHeader("LOGIN");
        ConsoleUtil.printInfo("Students and staff: sign in with your MUJ email and password.");
        System.out.println();

        for (int attempt = 1; attempt <= maxAttempts; attempt++) {
            String email    = ConsoleUtil.readString("Email");
            String password = ConsoleUtil.readPassword("Password");

            LoggedInUser user = service.login(email, password);
            if (user != null) {
                currentUser = user;
                System.out.println();
                ConsoleUtil.printSuccess("Login successful. Welcome, " + user.getFullName() + "!");
                return true;
            }

            int attemptsLeft = maxAttempts - attempt;
            if (attemptsLeft > 0)
                ConsoleUtil.printError("Invalid email or password. " + attemptsLeft + " attempt(s) left.");
        }
        ConsoleUtil.printError("Too many failed attempts. Access denied.");
        return false;
    }

    /** Asks for a new password; returns null (and explains why) if it is too short. */
    private static String readNewPassword(String label) {
        int min = LibraryService.MIN_PASSWORD_LENGTH;
        String password = ConsoleUtil.readPassword(label + " (min " + min + " characters)");
        if (password.length() < min) {
            ConsoleUtil.printError("Password must be at least " + min + " characters.");
            return null;
        }
        return password;
    }

    // ════════════════════════════════════════════════════════════════
    //  BANNER
    // ════════════════════════════════════════════════════════════════
    private static void showBanner() {
        System.out.println(ConsoleUtil.CYAN + ConsoleUtil.BOLD);
        System.out.println("  ╔══════════════════════════════════════════════════════════╗");
        System.out.println("  ║        MANIPAL UNIVERSITY JAIPUR — RDBMS & OOP LAB       ║");
        System.out.println("  ║        KnowledgeLMS_2.0  Library Management System       ║");
        System.out.println("  ╚══════════════════════════════════════════════════════════╝");
        System.out.println(ConsoleUtil.RESET);
    }

    // ════════════════════════════════════════════════════════════════
    //  MAIN MENU
    // ════════════════════════════════════════════════════════════════
    private static void showMainMenu() {
        ConsoleUtil.printDivider();
        System.out.println(ConsoleUtil.BOLD + "  MAIN MENU" + ConsoleUtil.RESET);
        System.out.println("  Logged in as: " + currentUser);
        ConsoleUtil.printDivider();
        System.out.println("   1. 📚  Book Management");
        System.out.println("   2. 👤  Member Management");
        System.out.println("   3. 🔄  Issue / Return Books");

        int next = 4;
        if (currentUser.isLibrarian()) {
            System.out.println("   " + next++ + ". 📊  Reports");
            if (canManageLibrarians()) {
                System.out.println("   " + next++ + ". 🧑‍💼  Librarian Management");
            }
        }
        System.out.println("   " + next + ". 🔑  Edit My Account");
        System.out.println("   0. 🚪  Exit");
        ConsoleUtil.printDivider();
    }

    private static boolean canManageLibrarians() {
        if (!currentUser.isLibrarian()) return false;
        String role = currentUser.getRoleLabel();
        return "Head Librarian".equalsIgnoreCase(role) || "Senior Staff".equalsIgnoreCase(role);
    }

    // ════════════════════════════════════════════════════════════════
    //  BOOK MENU
    // ════════════════════════════════════════════════════════════════
    private static void bookMenu() {
        boolean back = false;
        while (!back) {
            ConsoleUtil.printHeader("BOOK MANAGEMENT");

            boolean student = !currentUser.isLibrarian();
            int addChoice = -1;
            int deleteChoice = -1;
            int next = 1;

            System.out.println("   " + next++ + ". View all books");
            System.out.println("   " + next++ + ". Search books");
            if (!student) {
                addChoice = next++;
                System.out.println("   " + addChoice + ". Add new book");
                deleteChoice = next++;
                System.out.println("   " + deleteChoice + ". Delete a book");
            }
            System.out.println("   0. Back");
            ConsoleUtil.printDivider();

            int ch = ConsoleUtil.readInt("Choice");
            if (ch == 1) {
                listBooks(service.getAllBooks());
            } else if (ch == 2) {
                searchBooks();
            } else if (ch == addChoice && addChoice != -1) {
                addBook();
            } else if (ch == deleteChoice && deleteChoice != -1) {
                deleteBook();
            } else if (ch == 0) {
                back = true;
            } else {
                ConsoleUtil.printError("Invalid option.");
            }
        }
    }

    private static void listBooks(List<Book> books) {
        System.out.println();
        if (books.isEmpty()) { ConsoleUtil.printInfo("No books found."); return; }
        System.out.printf(ConsoleUtil.BOLD + "  %-5s %-38s %-22s %-14s %-6s%n" + ConsoleUtil.RESET,
                "ID", "Title", "Author", "Category", "Avail");
        ConsoleUtil.printDivider();
        for (Book b : books)
            System.out.printf("  %-5d %-38s %-22s %-14s %d/%d%n",
                b.getBookId(), truncate(b.getTitle(),36), truncate(b.getAuthor(),20),
                truncate(b.getCategoryName(),12), b.getAvailableCopies(), b.getTotalCopies());
        System.out.println();
    }

    private static void searchBooks() {
        String kw = ConsoleUtil.readString("Enter title / author / ISBN keyword");
        listBooks(service.searchBooks(kw));
        ConsoleUtil.pressEnterToContinue();
    }

    private static void addBook() {
        ConsoleUtil.printHeader("ADD NEW BOOK");
        Book b = new Book();
        b.setTitle    (ConsoleUtil.readString("Title"));
        b.setAuthor   (ConsoleUtil.readString("Author"));
        b.setPublisher(ConsoleUtil.readString("Publisher"));
        b.setIsbn     (ConsoleUtil.readString("ISBN"));
        b.setTotalCopies(ConsoleUtil.readInt("Number of copies"));

        // ── Category selection ───────────────────────────────────────────────
        int categoryId = selectOrCreateCategory();

        String result = service.addBook(b, categoryId);
        switch (result) {
            case "OK"             -> ConsoleUtil.printSuccess("Book added successfully!");
            case "DUPLICATE_ISBN" -> ConsoleUtil.printError("ISBN already exists. Each book must have a unique ISBN.");
            default               -> ConsoleUtil.printError("Failed to add book. Please try again.");
        }
        ConsoleUtil.pressEnterToContinue();
    }

    /**
     * Shows existing categories, lets user pick one or create a new one.
     * @return chosen or newly created CategoryID (0 = no category)
     */
    private static int selectOrCreateCategory() {
        java.util.Map<Integer, String> categories = service.getAllCategories();

        System.out.println();
        ConsoleUtil.printDivider();
        System.out.println(ConsoleUtil.BOLD + "  SELECT CATEGORY" + ConsoleUtil.RESET);
        ConsoleUtil.printDivider();

        // Print all existing categories
        categories.forEach((id, name) ->
            System.out.printf("   %-4d %s%n", id, name));

        System.out.println();
        System.out.println("   N.  Create a NEW category");
        System.out.println("   0.  No category / Skip");
        ConsoleUtil.printDivider();

        String input = ConsoleUtil.readString("Enter Category ID (or N to create new, 0 to skip)");

        if (input.equalsIgnoreCase("N")) {
            // Create new category
            String catName = ConsoleUtil.readString("New Category Name");
            String catDesc = ConsoleUtil.readString("Description (optional)");
            int newId = service.addCategory(catName, catDesc.isEmpty() ? null : catDesc);
            if (newId > 0) {
                ConsoleUtil.printSuccess("Category \"" + catName + "\" created with ID " + newId);
                return newId;
            } else {
                ConsoleUtil.printError("Failed to create category. Book will be saved without one.");
                return 0;
            }
        }

        try {
            int chosen = Integer.parseInt(input);
            if (chosen == 0) return 0;
            if (categories.containsKey(chosen)) {
                ConsoleUtil.printInfo("Category selected: " + categories.get(chosen));
                return chosen;
            } else {
                ConsoleUtil.printError("Invalid category ID. Book will be saved without a category.");
                return 0;
            }
        } catch (NumberFormatException e) {
            ConsoleUtil.printError("Invalid input. Book will be saved without a category.");
            return 0;
        }
    }

    private static void deleteBook() {
        ConsoleUtil.printHeader("DELETE A BOOK");

        // Show full book list first so user can pick the right ID
        listBooks(service.getAllBooks());

        int bookId = ConsoleUtil.readInt("Enter Book ID to delete");
        Book b = service.getBookById(bookId);

        if (b == null) {
            ConsoleUtil.printError("No book found with ID " + bookId + ".");
            ConsoleUtil.pressEnterToContinue();
            return;
        }

        // Show book details and ask for confirmation
        System.out.println();
        ConsoleUtil.printInfo("Book selected : " + b.getTitle());
        ConsoleUtil.printInfo("Author        : " + b.getAuthor());
        ConsoleUtil.printInfo("Category      : " + b.getCategoryName());
        System.out.println();
        String confirm = ConsoleUtil.readString(
                ConsoleUtil.RED + "Are you sure you want to DELETE this book? This cannot be undone. (yes/no)" + ConsoleUtil.RESET);

        if (!confirm.equalsIgnoreCase("yes")) {
            ConsoleUtil.printInfo("Deletion cancelled.");
            ConsoleUtil.pressEnterToContinue();
            return;
        }

        String result = service.deleteBook(bookId);
        switch (result) {
            case "OK"         -> ConsoleUtil.printSuccess("Book \"" + b.getTitle() + "\" deleted successfully.");
            case "HAS_ACTIVE" -> ConsoleUtil.printError(
                                    "Cannot delete — this book is currently issued to a member. "
                                  + "Wait for it to be returned first.");
            case "NOT_FOUND"  -> ConsoleUtil.printError("Book not found in database.");
            default           -> ConsoleUtil.printError("Unexpected error. Please try again.");
        }
        ConsoleUtil.pressEnterToContinue();
    }

    // ════════════════════════════════════════════════════════════════
    //  MEMBER MENU
    // ════════════════════════════════════════════════════════════════
    private static void memberMenu() {
        boolean back = false;
        while (!back) {
            ConsoleUtil.printHeader("MEMBER MANAGEMENT");
            System.out.println("   1. View all members");
            System.out.println("   2. Search members");
            System.out.println("   3. Add new member");
            System.out.println("   4. Update member details");
            System.out.println("   5. View member borrow history");
            System.out.println("   0. Back");
            ConsoleUtil.printDivider();
            int ch = ConsoleUtil.readInt("Choice");
            switch (ch) {
                case 1  -> listMembers(service.getAllMembers());
                case 2  -> searchMembers();
                case 3  -> addMember();
                case 4  -> updateMember();
                case 5  -> memberHistory();
                case 0  -> back = true;
                default -> ConsoleUtil.printError("Invalid option.");
            }
        }
    }

    /** Menu for logged-in students / members: no adding members, no borrow-history lookups. */
    private static void studentMemberMenu() {
        boolean back = false;
        while (!back) {
            ConsoleUtil.printHeader("MEMBER MANAGEMENT");
            System.out.println("   1. View all members");
            System.out.println("   2. Search members");
            System.out.println("   3. Update your member details");
            System.out.println("   0. Back");
            ConsoleUtil.printDivider();
            int ch = ConsoleUtil.readInt("Choice");
            switch (ch) {
                case 1  -> listMembers(service.getAllMembers());
                case 2  -> searchMembers();
                case 3  -> updateMyMemberDetails();
                case 0  -> back = true;
                default -> ConsoleUtil.printError("Invalid option.");
            }
        }
    }

    private static void listMembers(List<Member> members) {
        System.out.println();
        if (members.isEmpty()) { ConsoleUtil.printInfo("No members found."); return; }
        System.out.printf(ConsoleUtil.BOLD + "  %-5s %-22s %-12s %-25s %-13s%n" + ConsoleUtil.RESET,
                "ID", "Name", "Type", "Email", "Phone");
        ConsoleUtil.printDivider();
        for (Member m : members)
            System.out.printf("  %-5d %-22s %-12s %-25s %-13s%n",
                m.getMemberId(), truncate(m.getFullName(),20), m.getMembershipType(),
                truncate(m.getEmail(),23), m.getPhone());
        System.out.println();
    }

    private static void searchMembers() {
        String kw = ConsoleUtil.readString("Enter name / email / phone keyword");
        listMembers(service.searchMembers(kw));
        ConsoleUtil.pressEnterToContinue();
    }

    private static void addMember() {
        ConsoleUtil.printHeader("ADD NEW MEMBER");
        Member m = new Member();
        m.setFullName(ConsoleUtil.readString("Full Name"));
        m.setEmail   (ConsoleUtil.readString("Email"));
        m.setPhone   (ConsoleUtil.readString("Phone"));
        m.setAddress (ConsoleUtil.readString("Address"));

        String password = readNewPassword("Set a password");
        if (password == null) { ConsoleUtil.pressEnterToContinue(); return; }

        String result = service.addMember(m, password);
        switch (result) {
            case "OK"        -> ConsoleUtil.printSuccess("Member registered successfully! They can now log in with their email and password.");
            case "DUPLICATE" -> ConsoleUtil.printError("Email or Phone already exists. Each member must have a unique email and phone.");
            default          -> ConsoleUtil.printError("Failed to register member. Please try again.");
        }
        ConsoleUtil.pressEnterToContinue();
    }

    /** Staff only: update ANY member, chosen by Member ID. */
    private static void updateMember() {
        int id = ConsoleUtil.readInt("Enter Member ID to update");
        Member m = service.getMemberById(id);
        if (m == null) { ConsoleUtil.printError("Member not found."); return; }
        editMemberFields(m);
        ConsoleUtil.pressEnterToContinue();
    }

    /** Students: update ONLY their own record - the ID comes from the login session, never from typing. */
    private static void updateMyMemberDetails() {
        ConsoleUtil.printHeader("UPDATE YOUR MEMBER DETAILS");
        Member me = service.getMemberById(currentUser.getUserId());
        if (me == null) {
            ConsoleUtil.printError("Your member record could not be found.");
            ConsoleUtil.pressEnterToContinue();
            return;
        }
        if (editMemberFields(me)) currentUser = currentUser.withFullName(me.getFullName());
        ConsoleUtil.pressEnterToContinue();
    }

    /** Shared by both flows: ask for new values (blank = keep), save, report. Returns true if saved. */
    private static boolean editMemberFields(Member m) {
        System.out.println("  Current: " + m);
        ConsoleUtil.printInfo("Leave blank to keep current value.");
        String name  = ConsoleUtil.readString("New Full Name  [" + m.getFullName() + "]");
        String phone = ConsoleUtil.readString("New Phone      [" + m.getPhone()    + "]");
        String addr  = ConsoleUtil.readString("New Address    [" + m.getAddress()  + "]");
        if (!name.isEmpty())  m.setFullName(name);
        if (!phone.isEmpty()) m.setPhone(phone);
        if (!addr.isEmpty())  m.setAddress(addr);

        String result = service.updateMember(m);
        switch (result) {
            case "OK" -> {
                ConsoleUtil.printSuccess("Member details updated.");
                return true;
            }
            case "DUPLICATE" -> ConsoleUtil.printError("That phone number is already used by another member.");
            default          -> ConsoleUtil.printError("Update failed. Please try again.");
        }
        return false;
    }

    private static void memberHistory() {
        int id = ConsoleUtil.readInt("Enter Member ID");
        Member m = service.getMemberById(id);
        if (m == null) { ConsoleUtil.printError("Member not found."); return; }
        ConsoleUtil.printInfo("Borrow history for: " + m.getFullName());
        listTransactions(service.getMemberHistory(id));
        ConsoleUtil.pressEnterToContinue();
    }

    // ════════════════════════════════════════════════════════════════
    //  TRANSACTION MENU
    // ════════════════════════════════════════════════════════════════
    private static void transactionMenu() {
        boolean back = false;
        while (!back) {
            ConsoleUtil.printHeader("ISSUE / RETURN BOOKS");

            boolean student = !currentUser.isLibrarian();
            boolean headLibrarian = currentUser.isLibrarian()
                    && "Head Librarian".equalsIgnoreCase(currentUser.getRoleLabel());
            boolean seniorOrStaff = currentUser.isLibrarian() && !headLibrarian;

            int issueChoice = -1;
            int returnChoice = -1;
            int next = 1;

            if (student || seniorOrStaff) {
                issueChoice = next++;
                System.out.println("   " + issueChoice + ". " +
                    (student ? "Issue a book from a librarian" : "Issue a book to a member"));
            }
            if (student) {
                returnChoice = next++;
                System.out.println("   " + returnChoice + ". Return a book");
            }

            int activeChoice = next++;
            int overdueChoice = next++;
            System.out.println("   " + activeChoice + ". View all active issues");
            System.out.println("   " + overdueChoice + ". View overdue books");
            System.out.println("   0. Back");
            ConsoleUtil.printDivider();

            int ch = ConsoleUtil.readInt("Choice");
            if (ch == issueChoice && issueChoice != -1) {
                issueBook();
            } else if (ch == returnChoice && returnChoice != -1) {
                returnBook();
            } else if (ch == activeChoice) {
                if (student) {
                    List<Transaction> myActive = service.getMemberHistory(currentUser.getUserId())
                            .stream()
                            .filter(t -> "—".equals(t.getReturnDate()))
                            .toList();
                    if (myActive.isEmpty()) {
                        ConsoleUtil.printInfo("no active issues");
                    } else {
                        listTransactions(myActive);
                    }
                } else {
                    listTransactions(service.getActiveTransactions());
                }
                ConsoleUtil.pressEnterToContinue();
            } else if (ch == overdueChoice) {
                if (student) {
                    List<Transaction> myOverdue = service.getMemberHistory(currentUser.getUserId())
                            .stream()
                            .filter(Main::isOverdueRecord)
                            .toList();
                    if (myOverdue.isEmpty()) {
                        ConsoleUtil.printSuccess("No overdue books! Great.");
                    } else {
                        listTransactions(myOverdue);
                    }
                } else {
                    List<Transaction> overdue = service.getAllTransactions()
                            .stream()
                            .filter(Main::isOverdueRecord)
                            .toList();
                    if (overdue.isEmpty()) {
                        ConsoleUtil.printSuccess("No overdue books! Great.");
                    } else {
                        listTransactions(overdue);
                    }
                }
                ConsoleUtil.pressEnterToContinue();
            } else if (ch == 0) {
                back = true;
            } else {
                ConsoleUtil.printError("Invalid option.");
            }
        }
    }

    private static void issueBook() {
        ConsoleUtil.printHeader("ISSUE A BOOK");
        int memberId    = ConsoleUtil.readInt("Member ID");
        int bookId      = ConsoleUtil.readInt("Book ID");
        int librarianId = ConsoleUtil.readInt("Librarian ID (processing this issue)");

        // Show member and book details before confirming
        Member m = service.getMemberById(memberId);
        Book   b = service.getBookById(bookId);
        if (m == null) { ConsoleUtil.printError("Member ID not found."); ConsoleUtil.pressEnterToContinue(); return; }
        if (b == null) { ConsoleUtil.printError("Book ID not found.");   ConsoleUtil.pressEnterToContinue(); return; }

        System.out.println();
        ConsoleUtil.printInfo("Member : " + m.getFullName() + " [" + m.getMembershipType() + "]");
        ConsoleUtil.printInfo("Book   : " + b.getTitle() + " — Available: " + b.getAvailableCopies());
        System.out.println();

        String confirm = ConsoleUtil.readString("Confirm issue? (y/n)");
        if (!confirm.equalsIgnoreCase("y")) { ConsoleUtil.printInfo("Issue cancelled."); return; }

        String result = service.issueBook(memberId, bookId, librarianId);
        switch (result) {
            case "OK"          -> ConsoleUtil.printSuccess("Book issued successfully! Due in "
                                    + LibraryService.LOAN_DAYS + " days.");
            case "LIMIT"       -> ConsoleUtil.printError("Member has reached their borrow limit.");
            case "UNAVAILABLE" -> ConsoleUtil.printError("No copies of this book are currently available.");
            case "NOT_FOUND"   -> ConsoleUtil.printError("Member or Book not found in database.");
            default            -> ConsoleUtil.printError("An unexpected error occurred.");
        }
        ConsoleUtil.pressEnterToContinue();
    }

    private static void returnBook() {
        ConsoleUtil.printHeader("RETURN A BOOK");
        int txnId  = ConsoleUtil.readInt("Transaction ID");
        int bookId = ConsoleUtil.readInt("Book ID (to update availability)");

        double fine = service.returnBook(txnId, bookId);
        if (fine < 0) {
            ConsoleUtil.printError("Transaction not found or book already returned.");
        } else if (fine == 0) {
            ConsoleUtil.printSuccess("Book returned on time. No fine.");
        } else {
            ConsoleUtil.printSuccess("Book returned. Fine Amount: Rs." + String.format("%.2f", fine));
        }
        ConsoleUtil.pressEnterToContinue();
    }

    private static void listTransactions(List<Transaction> txns) {
        System.out.println();
        if (txns.isEmpty()) { ConsoleUtil.printInfo("No records found."); return; }
        System.out.printf(ConsoleUtil.BOLD + "  %-5s %-18s %-6s %-28s %-12s %-10s %-9s %-8s%n" + ConsoleUtil.RESET,
                "TxnID", "Member", "BookID", "Book", "Issued", "Due", "Status", "Fine");
        ConsoleUtil.printDivider();
        for (Transaction t : txns)
            System.out.printf("  %-5d %-18s %-6d %-28s %-12s %-10s %-9s Rs.%-6.2f%n",
                t.getTransactionId(), truncate(t.getMemberName(),16),
                t.getBookId(), truncate(t.getBookTitle(),26),
                t.getIssueDate(), t.getDueDate(), t.getStatus(), t.getFineAmount());
        System.out.println();
    }

    private static void listOverdue() {
        List<Transaction> list = service.getOverdueTransactions();
        System.out.println();
        if (list.isEmpty()) { ConsoleUtil.printSuccess("No overdue books! Great."); return; }
        ConsoleUtil.printError("OVERDUE BOOKS — " + list.size() + " record(s)");
        listTransactions(list);
    }

    private static boolean isOverdueRecord(Transaction t) {
        if ("Overdue".equalsIgnoreCase(t.getStatus())) return true;
        if (t.getFineAmount() > 0) return true;
        try {
            boolean unreturned = "—".equals(t.getReturnDate());
            boolean pastDue = java.time.LocalDate.parse(t.getDueDate()).isBefore(java.time.LocalDate.now());
            return unreturned && pastDue;
        } catch (Exception e) {
            return false;
        }
    }

    // ════════════════════════════════════════════════════════════════
    //  LIBRARIAN MENU
    // ════════════════════════════════════════════════════════════════
    private static void librarianMenu() {
        boolean back = false;
        while (!back) {
            ConsoleUtil.printHeader("LIBRARIAN MANAGEMENT");
            System.out.println("   1. View all librarians");
            System.out.println("   2. Search librarians");
            System.out.println("   3. Add a librarian");
            System.out.println("   4. Delete a librarian");
            System.out.println("   0. Back");
            ConsoleUtil.printDivider();
            int ch = ConsoleUtil.readInt("Choice");
            switch (ch) {
                case 1  -> { listAllLibrarians(); ConsoleUtil.pressEnterToContinue(); }
                case 2  -> searchLibrarians();
                case 3  -> addLibrarian();
                case 4  -> deleteLibrarian();
                case 0  -> back = true;
                default -> ConsoleUtil.printError("Invalid option.");
            }
        }
    }

    // ── Print librarians table ────────────────────────────────────────────────
    private static void listAllLibrarians() {
        listLibrarians(service.getAllLibrarians());
    }

    private static void searchLibrarians() {
        String kw = ConsoleUtil.readString("Enter name / email / phone / role keyword");
        listLibrarians(service.searchLibrarians(kw));
        ConsoleUtil.pressEnterToContinue();
    }

    private static void listLibrarians(List<Librarian> librarians) {
        System.out.println();
        if (librarians.isEmpty()) {
            ConsoleUtil.printInfo("No librarians found.");
            return;
        }
        System.out.printf(ConsoleUtil.BOLD + "  %-6s %-22s %-20s %-30s%n" + ConsoleUtil.RESET,
                "ID", "Name", "Role", "Email");
        ConsoleUtil.printDivider();
        for (Librarian l : librarians)
            System.out.printf("  %-6d %-22s %-20s %-30s%n",
                l.getLibrarianId(),
                truncate(l.getFullName(), 20),
                l.getRole(),
                l.getEmail());
        System.out.println();
    }

    // ── Add a new librarian ───────────────────────────────────────────────────
    private static void addLibrarian() {
        ConsoleUtil.printHeader("ADD NEW LIBRARIAN");
        Librarian l = new Librarian();
        l.setFullName(ConsoleUtil.readString("Full Name"));
        l.setEmail   (ConsoleUtil.readString("Email"));
        l.setPhone   (ConsoleUtil.readString("Phone"));
        System.out.println("  Roles: Head Librarian | Senior Staff | Staff | Assistant");
        l.setRole    (ConsoleUtil.readString("Role"));

        String password = readNewPassword("Set a password");
        if (password == null) { ConsoleUtil.pressEnterToContinue(); return; }

        String result = service.addLibrarian(l, password);
        switch (result) {
            case "OK"        -> ConsoleUtil.printSuccess("Librarian \"" + l.getFullName() + "\" added successfully!");
            case "DUPLICATE" -> ConsoleUtil.printError("Email or Phone already exists. Each librarian must have a unique email and phone.");
            default          -> ConsoleUtil.printError("Failed to add librarian. Please try again.");
        }
        ConsoleUtil.pressEnterToContinue();
    }

    // ── Delete a librarian ────────────────────────────────────────────────────
    private static void deleteLibrarian() {
        ConsoleUtil.printHeader("DELETE A LIBRARIAN");

        // Show list first so user can pick the right ID
        listAllLibrarians();

        int id = ConsoleUtil.readInt("Enter Librarian ID to delete");
        Librarian l = service.getLibrarianById(id);

        if (l == null) {
            ConsoleUtil.printError("No librarian found with ID " + id + ".");
            ConsoleUtil.pressEnterToContinue();
            return;
        }

        // Show details and confirm
        System.out.println();
        ConsoleUtil.printInfo("Librarian : " + l.getFullName());
        ConsoleUtil.printInfo("Role      : " + l.getRole());
        ConsoleUtil.printInfo("Email     : " + l.getEmail());
        System.out.println();
        String confirm = ConsoleUtil.readString(
                ConsoleUtil.RED + "Are you sure you want to DELETE this librarian? (yes/no)" + ConsoleUtil.RESET);

        if (!confirm.equalsIgnoreCase("yes")) {
            ConsoleUtil.printInfo("Deletion cancelled.");
            ConsoleUtil.pressEnterToContinue();
            return;
        }

        String result = service.deleteLibrarian(id);
        switch (result) {
            case "OK"               -> ConsoleUtil.printSuccess("Librarian \"" + l.getFullName() + "\" deleted successfully.");
            case "HAS_TRANSACTIONS" -> ConsoleUtil.printError(
                                        "Cannot delete — this librarian has existing transaction records. "
                                      + "Deleting would break transaction history.");
            case "NOT_FOUND"        -> ConsoleUtil.printError("Librarian not found in database.");
            default                 -> ConsoleUtil.printError("Unexpected error. Please try again.");
        }
        ConsoleUtil.pressEnterToContinue();
    }

    // ════════════════════════════════════════════════════════════════
    //  EDIT MY ACCOUNT  (any logged-in student or staff member)
    // ════════════════════════════════════════════════════════════════
    private static void accountMenu() {
        boolean back = false;
        while (!back) {
            ConsoleUtil.printHeader("EDIT MY ACCOUNT");
            ConsoleUtil.printInfo("Name  : " + currentUser.getFullName());
            ConsoleUtil.printInfo("Email : " + currentUser.getEmail());
            System.out.println();
            System.out.println("   1. Change email");
            System.out.println("   2. Change password");
            System.out.println("   0. Back");
            ConsoleUtil.printDivider();
            int ch = ConsoleUtil.readInt("Choice");
            switch (ch) {
                case 1  -> changeMyEmail();
                case 2  -> changeMyPassword();
                case 0  -> back = true;
                default -> ConsoleUtil.printError("Invalid option.");
            }
        }
    }

    private static void changeMyEmail() {
        ConsoleUtil.printHeader("CHANGE EMAIL");
        String newEmail        = ConsoleUtil.readString("New email");
        String currentPassword = ConsoleUtil.readPassword("Current password (to confirm it is you)");

        String result = service.changeEmail(currentUser, currentPassword, newEmail);
        switch (result) {
            case "OK" -> {
                currentUser = currentUser.withEmail(newEmail);
                ConsoleUtil.printSuccess("Email updated. Use " + newEmail + " the next time you log in.");
            }
            case "WRONG_PASSWORD" -> ConsoleUtil.printError("Incorrect current password. Email not changed.");
            case "INVALID_EMAIL"  -> ConsoleUtil.printError("That does not look like a valid email address.");
            case "SAME_EMAIL"     -> ConsoleUtil.printError("That is already your email.");
            case "DUPLICATE"      -> ConsoleUtil.printError("That email is already used by another account.");
            default               -> ConsoleUtil.printError("Could not update email. Please try again.");
        }
        ConsoleUtil.pressEnterToContinue();
    }

    private static void changeMyPassword() {
        ConsoleUtil.printHeader("CHANGE PASSWORD");
        String currentPassword = ConsoleUtil.readPassword("Current password");
        String newPassword     = readNewPassword("New password");
        if (newPassword == null) { ConsoleUtil.pressEnterToContinue(); return; }

        String confirmation = ConsoleUtil.readPassword("Confirm new password");
        if (!newPassword.equals(confirmation)) {
            ConsoleUtil.printError("Passwords do not match. Password not changed.");
            ConsoleUtil.pressEnterToContinue();
            return;
        }

        String result = service.changePassword(currentUser, currentPassword, newPassword);
        switch (result) {
            case "OK"             -> ConsoleUtil.printSuccess("Password changed. Use the new password the next time you log in.");
            case "WRONG_PASSWORD" -> ConsoleUtil.printError("Incorrect current password. Password not changed.");
            case "SAME_PASSWORD"  -> ConsoleUtil.printError("The new password must be different from the current one.");
            case "TOO_SHORT"      -> ConsoleUtil.printError("Password must be at least " + LibraryService.MIN_PASSWORD_LENGTH + " characters.");
            default               -> ConsoleUtil.printError("Could not change password. Please try again.");
        }
        ConsoleUtil.pressEnterToContinue();
    }

    // ════════════════════════════════════════════════════════════════
    //  REPORTS MENU
    // ════════════════════════════════════════════════════════════════
    private static void reportsMenu() {
        boolean back = false;
        while (!back) {
            ConsoleUtil.printHeader("REPORTS");
            System.out.println("   1. All books catalogue");
            System.out.println("   2. All members list");
            System.out.println("   3. Complete transaction history");
            System.out.println("   4. Overdue books report");
            System.out.println("   0. Back");
            ConsoleUtil.printDivider();
            int ch = ConsoleUtil.readInt("Choice");
            switch (ch) {
                case 1  -> { listBooks(service.getAllBooks());           ConsoleUtil.pressEnterToContinue(); }
                case 2  -> { listMembers(service.getAllMembers());       ConsoleUtil.pressEnterToContinue(); }
                case 3  -> { listTransactions(service.getAllTransactions()); ConsoleUtil.pressEnterToContinue(); }
                case 4  -> { listOverdue();                             ConsoleUtil.pressEnterToContinue(); }
                case 0  -> back = true;
                default -> ConsoleUtil.printError("Invalid option.");
            }
        }
    }

    // ── Utility ──────────────────────────────────────────────────────────────
    private static String truncate(String s, int max) {
        if (s == null) return "—";
        return s.length() > max ? s.substring(0, max - 1) + "…" : s;
    }
}
