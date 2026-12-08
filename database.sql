DROP TABLE IF EXISTS Transactions;
DROP TABLE IF EXISTS RecurringPayment;
DROP TABLE IF EXISTS Account;
DROP TABLE IF EXISTS Category;
DROP TABLE IF EXISTS Users;


CREATE TABLE Users (
    id    INT PRIMARY KEY,
    fname TEXT NOT NULL,
    lname TEXT NOT NULL
);

CREATE TABLE Category (
    categoryType VARCHAR(50) PRIMARY KEY
);

CREATE TABLE Account (
    id          INT PRIMARY KEY,
    accountType VARCHAR(30) NOT NULL,
    balance     NUMERIC(12,2) NOT NULL DEFAULT 0,
    ownerID     INT NOT NULL,
    FOREIGN KEY (ownerID) REFERENCES Users(id),
    UNIQUE (id, ownerID)
);

CREATE TABLE RecurringPayment (
    id            INT PRIMARY KEY,
    uid           INT NOT NULL,
    aid           INT NOT NULL,
    categoryType  VARCHAR(50) NOT NULL,
    numberOfTimes INT NOT NULL CHECK (numberOfTimes > 0),
    amount        NUMERIC(12,2) NOT NULL CHECK (amount > 0),
    FOREIGN KEY (categoryType) REFERENCES Category(categoryType)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    -- Business rule check to ensure no fraud happens
    FOREIGN KEY (aid, uid) REFERENCES Account(id, ownerID)
);

CREATE TABLE Transactions (
    id                 INT PRIMARY KEY,
    accountID          INT NOT NULL,
    userID             INT NOT NULL,
    categoryType       VARCHAR(50) NOT NULL,
    recurringPaymentID INT NULL,   -- NULL for one-off transactions
    amount             NUMERIC(12,2) NOT NULL CHECK (amount > 0),
    date               DATE NOT NULL,
    FOREIGN KEY (categoryType) REFERENCES Category(categoryType)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    FOREIGN KEY (recurringPaymentID) REFERENCES RecurringPayment(id),
    -- The user making the transaction must own the account
    FOREIGN KEY (accountID, userID) REFERENCES Account(id, ownerID)
);

-- Indexes on foreign keys that are commonly joined or filtered on
CREATE INDEX idx_transactions_account   ON Transactions(accountID);
CREATE INDEX idx_transactions_recurring ON Transactions(recurringPaymentID);
CREATE INDEX idx_recurring_account      ON RecurringPayment(aid);

-- ---------------------------------------------------------------
-- Sample data (insert parents before children)
-- ---------------------------------------------------------------
INSERT INTO Users VALUES (1, 'Ana', 'Lopez'), (2, 'Sam', 'Lee');

INSERT INTO Category VALUES ('Groceries'), ('Rent'), ('Salary');

INSERT INTO Account VALUES
    (10, 'checking', 1500.00, 1),
    (11, 'savings',  4000.00, 1),
    (20, 'checking',  800.00, 2);

INSERT INTO RecurringPayment VALUES (100, 1, 10, 'Rent', 12, 950.00);

INSERT INTO Transactions VALUES
    (1000, 10, 1, 'Groceries', NULL, 62.40, '2026-11-02'),
    (1001, 10, 1, 'Rent',      100,  950.00, '2026-11-01');

-- ---------------------------------------------------------------
-- Test: this should FAIL (user 2 does not own account 10)
-- ---------------------------------------------------------------