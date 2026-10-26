# 📚 KnowledgeLMS_2.0 — Library Management System

> A console + JavaFX desktop Library Management System built on a relational MySQL database and Java OOP.
> Developed as an RDBMS Laboratory mini-project at **Manipal University Jaipur**.

[![Java](https://img.shields.io/badge/Java-JDK%2026-orange)](https://www.oracle.com/java/)
[![MySQL](https://img.shields.io/badge/MySQL-8.x-blue)](https://www.mysql.com/)
[![JavaFX](https://img.shields.io/badge/JavaFX-26-green)](https://openjfx.io/)
[![License](https://img.shields.io/badge/License-Academic-lightgrey)]()

---

## ✨ Features

- 📚 **Book Management** — add books, view catalogue, search by title/author/ISBN
- 👤 **Member Management** — register members, update details, view borrow history
- 🔄 **Issue / Return** — issue with borrow-limit & availability checks; return with auto fine (Rs. 2/day)
- 📊 **Reports** — full catalogue, member list, transaction history, overdue books
- 🔐 **Login** — Email + SHA-256 password, 3-attempt limit, role-based access (librarian / student)
- 🔑 **Edit My Account** — change own email/password (with current-password confirmation)
- 🖥️ **Dual UI** — console (Main.java) and JavaFX desktop (MainApp.java)

---

## 🧰 Tech Stack

| Layer | Technology |
|---|---|
| Language | Java (JDK 26) |
| Database | MySQL 8.x |
| JDBC Driver | mysql-connector-j |
| Desktop UI | JavaFX SDK 26 (FXML + CSS) |
| Build/IDE | IntelliJ IDEA / javac |
| Concepts | RDBMS, JDBC, OOP, SHA-256 |

---

## 📁 Project Structure

```
KnowledgeLMS/
├── .gitignore
├── BUILD_AND_RUN.md
├── DEVELOPER_HANDBOOK.html
├── DEVELOPER_HANDBOOK.pdf
├── KnowledgeLMS_Login_Migration.sql   # login upgrade migration
├── Launch_KnowledgeLMS.bat            # JavaFX launcher
├── Library_Management_System.sql       # full DB setup + seed + queries
├── MANIFEST.MF
├── README.md
└── src/
    └── knowledgelms/
        ├── Main.java                  # console entry point / UI
        ├── MainApp.java               # JavaFX entry point
        ├── controller/                # FXML controllers
        │   ├── AccountController.java
        │   ├── BookController.java
        │   ├── LibrarianController.java
        │   ├── LoginController.java
        │   ├── MainController.java
        │   ├── MemberController.java
        │   ├── ReportsController.java
        │   └── TransactionController.java
        ├── dao/                       # SQL access layer
        │   ├── AuthDAO.java
        │   ├── BookDAO.java
        │   ├── CategoryDAO.java
        │   ├── LibrarianDAO.java
        │   ├── MemberDAO.java
        │   └── TransactionDAO.java
        ├── model/                     # entities (OOP)
        │   ├── Book.java
        │   ├── FacultyMember.java
        │   ├── Issuable.java          # interface
        │   ├── Librarian.java
        │   ├── LoggedInUser.java
        │   ├── Member.java            # base class
        │   ├── StudentMember.java     # subclass
        │   └── Transaction.java
        ├── service/
        │   └── LibraryService.java    # business logic
        ├── util/
        │   ├── ConsoleUtil.java
        │   └── DBConnection.java      # JDBC singleton
        └── view/                      # FXML + CSS
            ├── *.fxml
            └── style.css
```

---

## 🗄️ Database Schema

Database: **`KnowledgeLMS_2.0`** — 5 core tables.

| Table | Key Columns | Purpose |
|---|---|---|
| `Categories` | `CategoryID` (PK), `CategoryName` (UNIQUE), `Description` | Book categories |
| `Books` | `BookID` (PK), `Title`, `Author`, `Publisher`, `ISBN` (UNIQUE), `CategoryID` (FK), `TotalCopies`, `AvailableCopies` | Book catalogue |
| `Members` | `MemberID` (PK), `FullName`, `Email` (UNIQUE), `Phone` (UNIQUE), `Address`, `MembershipDate`, `MembershipType`, `PasswordHash` | Student members |
| `Librarians` | `LibrarianID` (PK), `FullName`, `Email` (UNIQUE), `Phone` (UNIQUE), `Role`, `JoinDate`, `PasswordHash` | Library staff |
| `Transactions` | `TransactionID` (PK), `MemberID` (FK), `BookID` (FK), `LibrarianID` (FK), `IssueDate`, `DueDate`, `ReturnDate`, `FineAmount`, `Status`, `Remarks` | Issue/return records |

**Constraints used:** `PRIMARY KEY`, `AUTO_INCREMENT`, `NOT NULL`, `UNIQUE`, `CHECK`, `FOREIGN KEY` (`ON DELETE RESTRICT/SET NULL`, `ON UPDATE CASCADE`).

---

## 🧠 SQL Concepts Demonstrated

### `Library_Management_System.sql` (full setup)

**DDL — Database & Tables**
- `CREATE DATABASE IF NOT EXISTS`, `USE`, `CREATE TABLE`
- Inline & table-level constraints (PK, FK, UNIQUE, CHECK, NOT NULL)
- `ALTER TABLE ... ADD COLUMN` (Remarks, ProfilePhoto, JoinDate)
- `CREATE INDEX` (title, author, member, status)

**DML**
- `INSERT INTO ... VALUES` (categories, books, librarians, members, transactions)
- `UPDATE ... SET ... WHERE` (phone update, overdue fine apply)
- Safe `DELETE` example (commented to preserve referential integrity)

**Views (`CREATE OR REPLACE VIEW`)**
- `vw_ActiveIssues` — issued/overdue books with member & book info
- `vw_BookAvailability` — availability summary
- `vw_OverdueFines` — overdue books with auto-calculated fine (Rs. 2/day via `DATEDIFF`)
- `vw_TransactionHistory` — complete transaction history

**DQL — 15 SELECT Queries**
- `SELECT ... FROM ... LEFT/INNER JOIN ... ON`
- `WHERE`, `GROUP BY`, `HAVING`, `ORDER BY`
- Aggregate functions: `COUNT`, `SUM`, `AVG`, `MAX`, `MIN`
- Subqueries (`WHERE MemberID IN (SELECT ...)`)
- `LIKE` pattern matching, `DATEDIFF`, `* 2.00` fine calculation
- `LEFT JOIN ... IS NULL` (books never issued)

**Cleanup**
- Commented `DROP VIEW` / `DROP TABLE` / `DROP DATABASE` statements

### `KnowledgeLMS_Login_Migration.sql` (upgrade script)

- `information_schema.COLUMNS` lookups to check column existence
- Dynamic SQL: `IF(...)`, `PREPARE stmt FROM @sql`, `EXECUTE stmt`, `DEALLOCATE PREPARE`
- Idempotent `ALTER TABLE ... ADD COLUMN ... IF missing`
- `MODIFY COLUMN` to collapse membership types to `Student` only
- Conditional `UPDATE ... WHERE PasswordHash IS NULL` (never overwrites existing passwords)
- `SET SQL_SAFE_UPDATES = 0/1`
- Verification `SELECT`s (counts of NULL passwords, column nullability)

---

## 🧩 OOP Concepts Demonstrated

- **Encapsulation** — private fields + getters/setters in all model classes
- **Inheritance** — `StudentMember`, `FacultyMember` extend `Member`
- **Interface** — `Issuable` (`getBorrowLimit()`, `getMemberType()`) implemented by Member subclasses
- **Exception Handling** — try-catch in DAO/service layers; startup DB connection check in `Main`

---

## 🔐 Login & Roles

- Login = **Email + Password** (SHA-256 hash stored in `PasswordHash`).
- 3 wrong attempts → access denied.
- **Librarians** (Head Librarian / Senior Staff / Staff / Assistant) → full management menus.
- **Students** → limited menus (view/search/update own details).
- Any logged-in user can change **own email/password** (Edit My Account).

Demo credentials (from seed data): `anita.sharma@muj.ac.in` / `anita2001` (Head Librarian), `parth.tripathi@muj.ac.in` / `parth2509` (Student).

---

## ⚙️ Setup

### 1. Create the database
Run in MySQL client:
```sql
-- new database
SOURCE Library_Management_System.sql;
-- OR upgrade existing
SOURCE KnowledgeLMS_Login_Migration.sql;
```

### 2. Add MySQL JDBC driver
Download `mysql-connector-j` and add the JAR to your classpath / IntelliJ Libraries.

### 3. Update credentials
Edit `src/knowledgelms/util/DBConnection.java`:
```java
private static final String PASSWORD = "root";  // your MySQL password
```

### 4. Compile & run (console)
```bash
# from src/
javac -cp ".;mysql-connector-j-26.7.0.jar" knowledgelms\*.java knowledgelms\util\*.java knowledgelms\model\*.java knowledgelms\dao\*.java knowledgelms\service\*.java
java  -cp ".;mysql-connector-j-26.7.0.jar" knowledgelms.Main
```
On Linux/macOS use `:` instead of `;` in the classpath.

### 5. Run (JavaFX desktop)
Double-click `Launch_KnowledgeLMS.bat` (requires JDK 26 + JavaFX SDK 26 + MySQL connector).

---

## 📊 Database Connection

| Setting | Value |
|---|---|
| URL | `jdbc:mysql://localhost:3306/KnowledgeLMS_2.0` |
| User | `root` |
| Password | (your MySQL password) |

---

## 📝 Notes

- Membership is **Student-only**; staff are Librarians. Loan period = 14 days for everyone (`LibraryService.LOAN_DAYS`).
- `out/`, `.idea/`, `*.class`, `*.jar` are git-ignored (build artifacts).
- The package is `knowledgelms` (lowercase) with entry point `knowledgelms.MainApp`.

---

## 👤 Author

**Parth Tripathi** — Reg. No. 2502052160 | Section O4 | Semester 3rd
Manipal University Jaipur — RDBMS Laboratory
