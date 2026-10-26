-- ============================================================
--  LIBRARY MANAGEMENT SYSTEM
--  Manipal University Jaipur — RDBMS Laboratory
--  Student  : Parth Tripathi
--  Reg. No. : 2502052160
--  Section  : O4 | Semester: 3rd
-- ============================================================


-- ============================================================
-- SECTION 1 : DATABASE SETUP
-- ============================================================

CREATE DATABASE IF NOT EXISTS `KnowledgeLMS_2.0`;
USE `KnowledgeLMS_2.0`;


-- ============================================================
-- SECTION 2 : DDL — CREATE TABLES
-- ============================================================

-- Table 1: Categories
CREATE TABLE Categories (
    CategoryID      INT             PRIMARY KEY AUTO_INCREMENT,
    CategoryName    VARCHAR(100)    NOT NULL UNIQUE,
    Description     VARCHAR(255)
);

-- Table 2: Books
CREATE TABLE Books (
    BookID          INT             PRIMARY KEY AUTO_INCREMENT,
    Title           VARCHAR(200)    NOT NULL,
    Author          VARCHAR(150)    NOT NULL,
    Publisher       VARCHAR(150),
    ISBN            VARCHAR(20)     NOT NULL UNIQUE,
    CategoryID      INT,
    TotalCopies     INT             NOT NULL CHECK (TotalCopies >= 0),
    AvailableCopies INT             NOT NULL CHECK (AvailableCopies >= 0),
    CONSTRAINT fk_book_category FOREIGN KEY (CategoryID)
        REFERENCES Categories(CategoryID)
        ON DELETE SET NULL
        ON UPDATE CASCADE
);

-- Table 3: Members
CREATE TABLE Members (
    MemberID        INT             PRIMARY KEY AUTO_INCREMENT,
    FullName        VARCHAR(150)    NOT NULL,
    Email           VARCHAR(150)    NOT NULL UNIQUE,
    Phone           VARCHAR(15)     NOT NULL UNIQUE,
    Address         VARCHAR(255),
    MembershipDate  DATE            NOT NULL DEFAULT (CURRENT_DATE),
    MembershipType  VARCHAR(50)     NOT NULL DEFAULT 'Student'
                                    CHECK (MembershipType = 'Student'),
    PasswordHash    CHAR(64)        NOT NULL          -- SHA-256 hash (login) — never plain text
);

-- Table 4: Librarians
CREATE TABLE Librarians (
    LibrarianID     INT             PRIMARY KEY AUTO_INCREMENT,
    FullName        VARCHAR(150)    NOT NULL,
    Email           VARCHAR(150)    NOT NULL UNIQUE,
    Phone           VARCHAR(15)     NOT NULL UNIQUE,
    Role            VARCHAR(80)     NOT NULL DEFAULT 'Staff'
                                    CHECK (Role IN ('Head Librarian', 'Senior Staff', 'Staff', 'Assistant')),
    PasswordHash    CHAR(64)        NOT NULL          -- SHA-256 hash (login) — never plain text
);

-- Table 5: Transactions
CREATE TABLE Transactions (
    TransactionID   INT             PRIMARY KEY AUTO_INCREMENT,
    MemberID        INT             NOT NULL,
    BookID          INT             NOT NULL,
    LibrarianID     INT             NOT NULL,
    IssueDate       DATE            NOT NULL DEFAULT (CURRENT_DATE),
    DueDate         DATE            NOT NULL,
    ReturnDate      DATE,
    FineAmount      DECIMAL(8, 2)   DEFAULT 0.00   CHECK (FineAmount >= 0),
    Status          VARCHAR(20)     NOT NULL DEFAULT 'Issued'
                                    CHECK (Status IN ('Issued', 'Returned', 'Overdue')),
    CONSTRAINT fk_txn_member    FOREIGN KEY (MemberID)    REFERENCES Members(MemberID)    ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT fk_txn_book      FOREIGN KEY (BookID)      REFERENCES Books(BookID)        ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT fk_txn_librarian FOREIGN KEY (LibrarianID) REFERENCES Librarians(LibrarianID) ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT chk_dates        CHECK (DueDate >= IssueDate),
    CONSTRAINT chk_return_date  CHECK (ReturnDate IS NULL OR ReturnDate >= IssueDate)
);


-- ============================================================
-- SECTION 3 : DDL — ALTER TABLE
-- ============================================================

-- Add Remarks column to Transactions for librarian notes
ALTER TABLE Transactions
    ADD COLUMN Remarks VARCHAR(255) DEFAULT NULL;

-- Add ProfilePhoto column to Members
ALTER TABLE Members
    ADD COLUMN ProfilePhoto VARCHAR(255) DEFAULT NULL;

-- Add JoinDate column to Librarians
ALTER TABLE Librarians
    ADD COLUMN JoinDate DATE DEFAULT NULL;


-- ============================================================
-- SECTION 4 : DDL — INDEXES
-- ============================================================

CREATE INDEX idx_book_title  ON Books(Title);
CREATE INDEX idx_book_author ON Books(Author);
CREATE INDEX idx_txn_member  ON Transactions(MemberID);
CREATE INDEX idx_txn_status  ON Transactions(Status);


-- ============================================================
-- SECTION 5 : DML — INSERT SAMPLE DATA
-- ============================================================

-- Categories
INSERT INTO Categories (CategoryName, Description) VALUES
    ('Fiction',          'Novels, short stories, and imaginative literature'),
    ('Non-Fiction',      'Factual books including biographies and essays'),
    ('Science',          'Books covering natural and applied sciences'),
    ('Technology',       'Computer science, engineering, and IT books'),
    ('History',          'Historical accounts and chronicles'),
    ('Mathematics',      'Pure and applied mathematics'),
    ('Philosophy',       'Logic, ethics, and metaphysical inquiry'),
    ('Reference',        'Encyclopaedias, dictionaries, and atlases');

-- Books
INSERT INTO Books (Title, Author, Publisher, ISBN, CategoryID, TotalCopies, AvailableCopies) VALUES
    ('Database System Concepts',        'Silberschatz & Korth',  'McGraw-Hill',     '978-0073523323', 4, 5, 5),
    ('Introduction to Algorithms',      'Cormen et al.',         'MIT Press',       '978-0262033848', 4, 4, 4),
    ('The Great Gatsby',                'F. Scott Fitzgerald',   'Scribner',        '978-0743273565', 1, 6, 6),
    ('A Brief History of Time',         'Stephen Hawking',       'Bantam Books',    '978-0553380163', 3, 3, 3),
    ('Sapiens',                         'Yuval Noah Harari',     'Harper Collins',  '978-0062316097', 5, 5, 5),
    ('Clean Code',                      'Robert C. Martin',      'Prentice Hall',   '978-0132350884', 4, 4, 4),
    ('Thinking, Fast and Slow',         'Daniel Kahneman',       'Farrar Straus',   '978-0374533557', 7, 3, 3),
    ('Calculus: Early Transcendentals', 'James Stewart',         'Cengage',         '978-1285741550', 6, 4, 4),
    ('To Kill a Mockingbird',           'Harper Lee',            'J.B. Lippincott', '978-0061935466', 1, 5, 5),
    ('The Art of War',                  'Sun Tzu',               'Shambhala',       '978-1590302255', 7, 6, 6);

-- Librarians
-- Login for every user = Email + Password. Passwords are stored as SHA-256 hashes.
-- (Demo passwords below are for lab use only.)
INSERT INTO Librarians (FullName, Email, Phone, Role, JoinDate, PasswordHash) VALUES
    ('Dr. Anita Sharma',  'anita.sharma@muj.ac.in',  '9876543210', 'Head Librarian', '2015-06-01', SHA2('anita2001',  256)),
    ('Rajesh Kumar',      'rajesh.kumar@muj.ac.in',  '9876543211', 'Senior Staff',   '2018-03-15', SHA2('rajesh2002', 256)),
    ('Priya Mehta',       'priya.mehta@muj.ac.in',   '9876543212', 'Staff',          '2020-07-10', SHA2('priya2003',  256)),
    ('Suresh Nair',       'suresh.nair@muj.ac.in',   '9876543213', 'Assistant',      '2022-01-20', SHA2('suresh2004', 256));

-- Members
INSERT INTO Members (FullName, Email, Phone, Address, MembershipDate, MembershipType, PasswordHash) VALUES
    ('Parth Tripathi',   'parth.tripathi@muj.ac.in',  '9000000001', 'Hostel Block A, MUJ', '2024-08-01', 'Student', SHA2('parth2509', 256)),
    ('Aanya Singh',      'aanya.singh@muj.ac.in',     '9000000002', 'Hostel Block B, MUJ', '2024-08-01', 'Student', SHA2('aanya1001', 256)),
    ('Rohit Verma',      'rohit.verma@muj.ac.in',     '9000000003', 'Jaipur, Rajasthan',   '2023-06-15', 'Student', SHA2('rohit1002', 256)),
    ('Sneha Gupta',      'sneha.gupta@muj.ac.in',     '9000000004', 'Jaipur, Rajasthan',   '2023-09-10', 'Student', SHA2('sneha1003', 256)),
    ('Karan Joshi',      'karan.joshi@muj.ac.in',     '9000000005', 'Jaipur, Rajasthan',   '2024-01-05', 'Student', SHA2('karan1004', 256)),
    ('Meera Pillai',     'meera.pillai@muj.ac.in',    '9000000006', 'Kota, Rajasthan',     '2022-11-20', 'Student', SHA2('meera1005', 256)),
    ('Arjun Malhotra',   'arjun.malhotra@muj.ac.in',  '9000000007', 'Delhi',               '2024-03-01', 'Student', SHA2('arjun1006', 256)),
    ('Divya Rao',        'divya.rao@muj.ac.in',       '9000000008', 'Bangalore, Karnataka','2023-07-18', 'Student', SHA2('divya1007', 256));

-- Transactions
INSERT INTO Transactions (MemberID, BookID, LibrarianID, IssueDate, DueDate, ReturnDate, FineAmount, Status) VALUES
    (1, 1, 2, '2025-01-10', '2025-01-24', '2025-01-22', 0.00,  'Returned'),
    (2, 3, 3, '2025-01-15', '2025-01-29', '2025-02-05', 14.00, 'Returned'),
    (3, 5, 2, '2025-02-01', '2025-02-15', '2025-02-15', 0.00,  'Returned'),
    (4, 6, 1, '2025-02-10', '2025-02-24', NULL,         0.00,  'Issued'),
    (5, 2, 3, '2025-02-20', '2025-03-06', NULL,         0.00,  'Issued'),
    (6, 4, 4, '2025-01-05', '2025-01-19', '2025-02-01', 26.00, 'Returned'),
    (7, 7, 2, '2025-03-01', '2025-03-15', NULL,         0.00,  'Overdue'),
    (8, 9, 3, '2025-03-05', '2025-03-19', NULL,         0.00,  'Overdue'),
    (1, 8, 1, '2025-03-10', '2025-03-24', '2025-03-24', 0.00,  'Returned'),
    (3, 10, 4, '2025-03-15', '2025-03-29', NULL,         0.00,  'Issued');

-- Decrement AvailableCopies for unreturned books
UPDATE Books SET AvailableCopies = AvailableCopies - 1 WHERE BookID IN (6, 2, 7, 9, 10);


-- ============================================================
-- SECTION 6 : DML — UPDATE & DELETE
-- ============================================================

-- Update a member's phone number
UPDATE Members
    SET Phone = '9000000099'
    WHERE MemberID = 3;

-- Mark an overdue transaction and apply fine (Rs.2 per day)
UPDATE Transactions
    SET FineAmount = 20.00,
        Status     = 'Overdue',
        Remarks    = 'Member notified via email'
    WHERE TransactionID = 7;

-- Safe DELETE example (commented out to keep referential integrity)
-- DELETE FROM Members WHERE MemberID = 8
--   AND MemberID NOT IN (SELECT MemberID FROM Transactions);


-- ============================================================
-- SECTION 7 : VIEWS
-- ============================================================

-- View 1: Active (issued / overdue) books with member and book info
CREATE OR REPLACE VIEW vw_ActiveIssues AS
SELECT
    t.TransactionID,
    m.FullName          AS MemberName,
    m.MembershipType,
    b.Title             AS BookTitle,
    b.ISBN,
    l.FullName          AS IssuedBy,
    t.IssueDate,
    t.DueDate,
    t.Status
FROM Transactions t
JOIN Members    m ON t.MemberID    = m.MemberID
JOIN Books      b ON t.BookID      = b.BookID
JOIN Librarians l ON t.LibrarianID = l.LibrarianID
WHERE t.Status IN ('Issued', 'Overdue');

-- View 2: Book availability summary
CREATE OR REPLACE VIEW vw_BookAvailability AS
SELECT
    b.BookID,
    b.Title,
    b.Author,
    c.CategoryName,
    b.TotalCopies,
    b.AvailableCopies,
    (b.TotalCopies - b.AvailableCopies) AS IssuedCopies
FROM Books b
LEFT JOIN Categories c ON b.CategoryID = c.CategoryID;

-- View 3: Overdue books with auto-calculated fine (Rs.2/day)
CREATE OR REPLACE VIEW vw_OverdueFines AS
SELECT
    t.TransactionID,
    m.FullName                                      AS MemberName,
    m.Email,
    b.Title                                         AS BookTitle,
    t.IssueDate,
    t.DueDate,
    DATEDIFF(CURRENT_DATE, t.DueDate)               AS DaysOverdue,
    DATEDIFF(CURRENT_DATE, t.DueDate) * 2.00        AS CalculatedFine
FROM Transactions t
JOIN Members m ON t.MemberID = m.MemberID
JOIN Books   b ON t.BookID   = b.BookID
WHERE t.Status = 'Overdue'
  AND t.ReturnDate IS NULL;

-- View 4: Complete transaction history
CREATE OR REPLACE VIEW vw_TransactionHistory AS
SELECT
    t.TransactionID,
    m.FullName          AS MemberName,
    b.Title             AS BookTitle,
    l.FullName          AS LibrarianName,
    t.IssueDate,
    t.DueDate,
    t.ReturnDate,
    t.FineAmount,
    t.Status,
    t.Remarks
FROM Transactions t
JOIN Members    m ON t.MemberID    = m.MemberID
JOIN Books      b ON t.BookID      = b.BookID
JOIN Librarians l ON t.LibrarianID = l.LibrarianID;


-- ============================================================
-- SECTION 8 : DQL — SELECT QUERIES
-- ============================================================

-- Q1: All books with category
SELECT
    b.BookID, b.Title, b.Author, b.Publisher,
    b.ISBN, c.CategoryName, b.TotalCopies, b.AvailableCopies
FROM Books b
LEFT JOIN Categories c ON b.CategoryID = c.CategoryID
ORDER BY c.CategoryName, b.Title;

-- Q2: All members sorted by membership type
SELECT MemberID, FullName, Email, Phone, MembershipDate, MembershipType
FROM Members
ORDER BY MembershipType, FullName;

-- Q3: All currently active transactions
SELECT * FROM vw_ActiveIssues;

-- Q4: Check availability of a specific book by title
SELECT * FROM vw_BookAvailability
WHERE Title LIKE '%Database%';

-- Q5: All overdue books with fine details
SELECT * FROM vw_OverdueFines
ORDER BY DaysOverdue DESC;

-- Q6: Borrowing history of Parth Tripathi
SELECT * FROM vw_TransactionHistory
WHERE MemberName = 'Parth Tripathi'
ORDER BY IssueDate DESC;

-- Q7: Popular books issued more than once
SELECT
    b.Title,
    b.Author,
    COUNT(t.TransactionID) AS TimesIssued
FROM Transactions t
JOIN Books b ON t.BookID = b.BookID
GROUP BY b.BookID, b.Title, b.Author
HAVING COUNT(t.TransactionID) > 1
ORDER BY TimesIssued DESC;

-- Q8: Total fine collected per member
SELECT
    m.FullName,
    m.MembershipType,
    COUNT(t.TransactionID)  AS TotalTransactions,
    SUM(t.FineAmount)       AS TotalFine
FROM Members m
JOIN Transactions t ON m.MemberID = t.MemberID
GROUP BY m.MemberID, m.FullName, m.MembershipType
HAVING SUM(t.FineAmount) > 0
ORDER BY TotalFine DESC;

-- Q9: Books never issued (LEFT JOIN + NULL check)
SELECT b.BookID, b.Title, b.Author, b.AvailableCopies
FROM Books b
LEFT JOIN Transactions t ON b.BookID = t.BookID
WHERE t.BookID IS NULL;

-- Q10: Number of books per category
SELECT
    c.CategoryName,
    COUNT(b.BookID)     AS TotalBooks,
    SUM(b.TotalCopies)  AS TotalCopies
FROM Categories c
LEFT JOIN Books b ON c.CategoryID = b.CategoryID
GROUP BY c.CategoryID, c.CategoryName
ORDER BY TotalBooks DESC;

-- Q11: Librarian-wise transactions handled
SELECT
    l.FullName              AS LibrarianName,
    l.Role,
    COUNT(t.TransactionID)  AS TransactionsHandled
FROM Librarians l
LEFT JOIN Transactions t ON l.LibrarianID = t.LibrarianID
GROUP BY l.LibrarianID, l.FullName, l.Role
ORDER BY TransactionsHandled DESC;

-- Q12: Members who have not returned books (subquery)
SELECT MemberID, FullName, Email, Phone
FROM Members
WHERE MemberID IN (
    SELECT DISTINCT MemberID
    FROM Transactions
    WHERE ReturnDate IS NULL
);

-- Q13: Fine statistics across all returned transactions
SELECT
    AVG(FineAmount)  AS AvgFine,
    MAX(FineAmount)  AS MaxFine,
    MIN(FineAmount)  AS MinFine,
    SUM(FineAmount)  AS TotalFineCollected
FROM Transactions
WHERE Status = 'Returned';

-- Q14: Books with low availability (less than 2 copies left)
SELECT BookID, Title, Author, TotalCopies, AvailableCopies
FROM Books
WHERE AvailableCopies < 2
ORDER BY AvailableCopies ASC;

-- Q15: Full transaction history ordered by date
SELECT * FROM vw_TransactionHistory
ORDER BY IssueDate DESC;


-- ============================================================
-- SECTION 9 : DDL — DROP STATEMENTS (Reset / Cleanup)
-- ============================================================

/*
DROP VIEW  IF EXISTS vw_TransactionHistory;
DROP VIEW  IF EXISTS vw_OverdueFines;
DROP VIEW  IF EXISTS vw_BookAvailability;
DROP VIEW  IF EXISTS vw_ActiveIssues;
DROP TABLE IF EXISTS Transactions;
DROP TABLE IF EXISTS Books;
DROP TABLE IF EXISTS Members;
DROP TABLE IF EXISTS Librarians;
DROP TABLE IF EXISTS Categories;
DROP DATABASE IF EXISTS `KnowledgeLMS_2.0`;
*/


-- ============================================================
-- END OF SCRIPT
-- ============================================================
