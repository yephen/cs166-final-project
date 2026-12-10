-- C1: Expected constraint violations for demo purposes.
-- Run only in a disposable database. Every block rolls back.

\echo 'Primary key violation'
BEGIN;
INSERT INTO Users (id, fname, lname) VALUES (1, 'Duplicate', 'PrimaryKey');
ROLLBACK;

\echo 'Unique/composite key violation'
BEGIN;
INSERT INTO Account (id, accountType, balance, ownerID) VALUES (10, 'checking', 0, 1);
ROLLBACK;

\echo 'NOT NULL violation'
BEGIN;
INSERT INTO Users (id, fname, lname) VALUES (900001, NULL, 'MissingFirstName');
ROLLBACK;

\echo 'CHECK violation'
BEGIN;
INSERT INTO Transactions
  (id, accountID, userID, categoryType, recurringPaymentID, amount, date)
VALUES
  (900002, 10, 1, 'Groceries', NULL, 0, '2026-12-08');
ROLLBACK;

\echo 'Foreign key violation'
BEGIN;
INSERT INTO Transactions
  (id, accountID, userID, categoryType, recurringPaymentID, amount, date)
VALUES
  (900003, 10, 1, 'MissingCategory', NULL, 25, '2026-12-08');
ROLLBACK;

\echo 'Composite foreign key ownership violation'
BEGIN;
INSERT INTO Transactions
  (id, accountID, userID, categoryType, recurringPaymentID, amount, date)
VALUES
  (900004, 10, 2, 'Groceries', NULL, 25, '2026-12-08');
ROLLBACK;

\echo 'String-length violation'
BEGIN;
INSERT INTO Category (categoryType) VALUES ('ThisCategoryNameIsMuchLongerThanFiftyCharactersForTheDemo');
ROLLBACK;

\echo 'Delete-restricted violation'
BEGIN;
DELETE FROM Category WHERE categoryType = 'Groceries';
ROLLBACK;
