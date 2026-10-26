-- ============================================================
--  KnowledgeLMS_2.0 — LOGIN MIGRATION  (safe to run more than once)
--  Upgrades an EXISTING database and keeps all your current data.
--
--  Every step checks what is already done and skips it, so it
--  works on a fresh old-style database AND after a half-finished
--  earlier run. It never overwrites a password that is already set.
--  Users can now change their own email and password inside the app
--  (Edit My Account), so this script must never reset them.
--
--  Starting from scratch instead?  Run Library_Management_System.sql
-- ============================================================

USE `KnowledgeLMS_2.0`;

-- Workbench "safe update mode" blocks UPDATEs on non-key columns.
SET SQL_SAFE_UPDATES = 0;


-- ------------------------------------------------------------
-- STEP 1 : Add PasswordHash to each table ONLY if it is missing
-- ------------------------------------------------------------
SET @sql = IF(
    (SELECT COUNT(*) FROM information_schema.COLUMNS
      WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'Members'
        AND COLUMN_NAME = 'PasswordHash') = 0,
    'ALTER TABLE Members ADD COLUMN PasswordHash CHAR(64) NULL',
    'SELECT ''Members.PasswordHash already exists - skipped'' AS info');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @sql = IF(
    (SELECT COUNT(*) FROM information_schema.COLUMNS
      WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'Librarians'
        AND COLUMN_NAME = 'PasswordHash') = 0,
    'ALTER TABLE Librarians ADD COLUMN PasswordHash CHAR(64) NULL',
    'SELECT ''Librarians.PasswordHash already exists - skipped'' AS info');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;


-- ------------------------------------------------------------
-- STEP 1b : Members are "Student" only now - collapse any old
--           Standard / Premium / Senior rows, THEN lock the column
--           down to 'Student' only (same result as a fresh install).
--           Re-running this when everyone is already Student is
--           harmless: both statements below have nothing left to do.
-- ------------------------------------------------------------
UPDATE Members SET MembershipType = 'Student' WHERE MembershipType <> 'Student';

-- MODIFY COLUMN replaces the type, default AND inline CHECK in one
-- statement, so there is no constraint name to look up or guess - this
-- works the same way on a fresh database and on one that still has the
-- old four-value rule. Safe to run again: it just rewrites the column
-- to the same definition.
ALTER TABLE Members
    MODIFY COLUMN MembershipType VARCHAR(50) NOT NULL DEFAULT 'Student'
    CHECK (MembershipType = 'Student');

-- ------------------------------------------------------------
-- STEP 2 : Passwords for the original users (stored as SHA-256
--          hashes). Only fills rows that have no password yet.
-- ------------------------------------------------------------
UPDATE Members SET PasswordHash = SHA2('parth2509', 256) WHERE Email = 'parth.tripathi@muj.ac.in' AND PasswordHash IS NULL;
UPDATE Members SET PasswordHash = SHA2('aanya1001', 256) WHERE Email = 'aanya.singh@muj.ac.in'    AND PasswordHash IS NULL;
UPDATE Members SET PasswordHash = SHA2('rohit1002', 256) WHERE Email = 'rohit.verma@muj.ac.in'    AND PasswordHash IS NULL;
UPDATE Members SET PasswordHash = SHA2('sneha1003', 256) WHERE Email = 'sneha.gupta@muj.ac.in'    AND PasswordHash IS NULL;
UPDATE Members SET PasswordHash = SHA2('karan1004', 256) WHERE Email = 'karan.joshi@muj.ac.in'    AND PasswordHash IS NULL;
UPDATE Members SET PasswordHash = SHA2('meera1005', 256) WHERE Email = 'meera.pillai@muj.ac.in'   AND PasswordHash IS NULL;
UPDATE Members SET PasswordHash = SHA2('arjun1006', 256) WHERE Email = 'arjun.malhotra@muj.ac.in' AND PasswordHash IS NULL;
UPDATE Members SET PasswordHash = SHA2('divya1007', 256) WHERE Email = 'divya.rao@muj.ac.in'      AND PasswordHash IS NULL;

UPDATE Librarians SET PasswordHash = SHA2('anita2001',  256) WHERE Email = 'anita.sharma@muj.ac.in'  AND PasswordHash IS NULL;
UPDATE Librarians SET PasswordHash = SHA2('rajesh2002', 256) WHERE Email = 'rajesh.kumar@muj.ac.in'  AND PasswordHash IS NULL;
UPDATE Librarians SET PasswordHash = SHA2('priya2003',  256) WHERE Email = 'priya.mehta@muj.ac.in'   AND PasswordHash IS NULL;
UPDATE Librarians SET PasswordHash = SHA2('suresh2004', 256) WHERE Email = 'suresh.nair@muj.ac.in'   AND PasswordHash IS NULL;

-- ------------------------------------------------------------
-- STEP 3 : Anyone you added yourself through the app earlier
--          gets a temporary password.
--          Log in with:  their email  +  muj@12345
-- ------------------------------------------------------------
UPDATE Members    SET PasswordHash = SHA2('muj@12345', 256) WHERE PasswordHash IS NULL;
UPDATE Librarians SET PasswordHash = SHA2('muj@12345', 256) WHERE PasswordHash IS NULL;


-- ------------------------------------------------------------
-- STEP 4 : Every row now has a password -> make it mandatory
--          (same result if it was already mandatory)
-- ------------------------------------------------------------
ALTER TABLE Members    MODIFY PasswordHash CHAR(64) NOT NULL;
ALTER TABLE Librarians MODIFY PasswordHash CHAR(64) NOT NULL;

SET SQL_SAFE_UPDATES = 1;


-- ------------------------------------------------------------
-- CHECK : both counts should be 0, both columns NOT nullable
-- ------------------------------------------------------------
SELECT
    (SELECT COUNT(*) FROM Members    WHERE PasswordHash IS NULL) AS members_without_password,
    (SELECT COUNT(*) FROM Librarians WHERE PasswordHash IS NULL) AS librarians_without_password;

SELECT TABLE_NAME, COLUMN_NAME, COLUMN_TYPE, IS_NULLABLE
  FROM information_schema.COLUMNS
 WHERE TABLE_SCHEMA = DATABASE() AND COLUMN_NAME = 'PasswordHash';

-- ------------------------------------------------------------
-- TROUBLESHOOTING (optional) - remove the leading "-- " to use
--
-- Why can't someone log in?  See what their row holds
-- (use Librarians instead of Members for staff):
--   SELECT Email, PasswordHash IS NULL AS is_null,
--          PasswordHash = SHA2('the-password-they-type', 256) AS password_matches
--     FROM Members WHERE Email = 'someone@muj.ac.in';
--
-- Reset a forgotten or wrong password by hand:
--   UPDATE Members SET PasswordHash = SHA2('new-password', 256)
--    WHERE Email = 'someone@muj.ac.in';
--   COMMIT;
-- ------------------------------------------------------------

-- ============================================================
-- END OF MIGRATION
-- ============================================================
