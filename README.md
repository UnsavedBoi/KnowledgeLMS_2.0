================================================================
  KnowledgeLMS_2.0 — Library Management System
  Manipal University Jaipur | RDBMS + Java OOP Mini Project
================================================================

── PROJECT STRUCTURE ──────────────────────────────────────────

  KnowledgeLMS/
  └── src/
      └── knowledgelms/
          ├── Main.java                  ← Entry point / Console UI
          ├── model/
          │   ├── Issuable.java          ← Interface  (OOP)
          │   ├── Member.java            ← Base class (Encapsulation)
          │   ├── StudentMember.java     ← Subclass   (Inheritance)
          │   ├── FacultyMember.java     ← Subclass   (Inheritance)
          │   ├── Book.java
          │   ├── Librarian.java
          │   └── Transaction.java
          ├── dao/
          │   ├── BookDAO.java           ← SQL for Books table
          │   ├── MemberDAO.java         ← SQL for Members table
          │   └── TransactionDAO.java    ← SQL for Transactions table
          ├── service/
          │   └── LibraryService.java   ← Business logic + Exception handling
          └── util/
              ├── DBConnection.java      ← JDBC Singleton
              └── ConsoleUtil.java       ← Console I/O helpers

── OOP CONCEPTS DEMONSTRATED ──────────────────────────────────

  ✔ Encapsulation   — All model classes use private fields + getters/setters
  ✔ Inheritance     — StudentMember and FacultyMember extend Member
  ✔ Interface       — Issuable interface with getBorrowLimit() / getMemberType()
  ✔ Exception Handling — try-catch in all DAO methods; RuntimeException wrapping
                          in service layer; startup DB connection check in Main

── FEATURES ───────────────────────────────────────────────────

  📚 Book Management    — Add books, view catalogue, search by title/author/ISBN
  👤 Member Management  — Register members, update details, view borrow history
  🔄 Issue / Return     — Issue books with borrow-limit & availability checks
                          Return books with automatic fine calculation (Rs.2/day)
  📊 Reports            — Full catalogue, member list, transaction history, overdue

── SETUP INSTRUCTIONS ─────────────────────────────────────────

  STEP 1 — Run the SQL script
    Open MySQL Workbench (or any MySQL client) and run:
      Library_Management_System.sql
    This creates the KnowledgeLMS_2.0 database with all tables and sample data.

  STEP 2 — Add MySQL JDBC Driver
    Download: mysql-connector-j-8.x.x.jar
    From    : https://dev.mysql.com/downloads/connector/j/

    In IntelliJ IDEA:
      File → Project Structure → Libraries → + → Java → select the JAR

    In VS Code:
      Add the JAR path to your .classpath / pom.xml

  STEP 3 — Update DB credentials
    Open:  src/knowledgelms/util/DBConnection.java
    Edit:  private static final String PASSWORD = "root";
           (change "root" to your MySQL password)

  STEP 4 — Compile and Run
    From the src/ directory:

      javac -cp .;mysql-connector-j-8.x.x.jar knowledgelms/Main.java knowledgelms/**/*.java
      java  -cp .;mysql-connector-j-8.x.x.jar knowledgelms.Main

    On Linux/macOS use : instead of ; in the classpath:
      javac -cp .:mysql-connector-j-8.x.x.jar ...

    In IntelliJ IDEA:
      Right-click Main.java → Run 'Main.main()'

── DATABASE CONNECTION ─────────────────────────────────────────

  URL      : jdbc:mysql://localhost:3306/KnowledgeLMS_2.0
  User     : root
  Password : (your MySQL password)

================================================================

── LOGIN (added in this version) ──────────────────────────────

  The program asks for Email + Password before showing the main menu.
  Works for students / members AND library staff (librarians).
  3 wrong attempts = access denied and the program exits.
  Passwords are stored as SHA-256 hashes in the PasswordHash column.

  Compile (CMD, from the src folder - wildcards, so no file list needed):
    javac -cp ".;mysql-connector-j-26.7.0.jar" knowledgelms\*.java knowledgelms\util\*.java knowledgelms\model\*.java knowledgelms\dao\*.java knowledgelms\service\*.java
  Run:
    java -cp ".;mysql-connector-j-26.7.0.jar" knowledgelms.Main

  Existing database?  Run KnowledgeLMS_Login_Migration.sql once.
  New database?       Run Library_Management_System.sql.

── EDIT MY ACCOUNT (main menu option 6) ───────────────────────

  Any logged-in student or staff member can change their OWN
  email and password. Both actions ask for the current password.
    - Email must be a valid address and unique across ALL members AND librarians.
    - New password: minimum 6 characters, typed twice, must differ from the old one.
  No SQL change was needed for this feature (Email / PasswordHash already exist).

── MEMBER MANAGEMENT: STUDENT vs STAFF ────────────────────────

  Staff (librarians) see:   View all / Search / Add new member /
                            Update member details / View member borrow history
  Students (every non-librarian account) see:
                            View all / Search / Update your member details
  "Update your member details" edits ONLY the logged-in student's own
  record (the ID comes from the login session - it is never typed).

── MEMBERSHIP TYPES (Student-only) ────────────────────────────

  Every member is a "Student" - the only membership type. Staff are Librarians.
  The loan period is the same for everyone: 14 days (LibraryService.LOAN_DAYS).
  "Add new member" no longer asks for a type; the service always sets Student.
  Existing database?  Run KnowledgeLMS_Student_Only_Migration.sql once (safe to re-run).
  New database?       Library_Management_System.sql already creates the Student-only version.
