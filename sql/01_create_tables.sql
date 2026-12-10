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
    FOREIGN KEY (aid, uid) REFERENCES Account(id, ownerID)
);

CREATE TABLE Transactions (
    id                 INT PRIMARY KEY,
    accountID          INT NOT NULL,
    userID             INT NOT NULL,
    categoryType       VARCHAR(50) NOT NULL,
    recurringPaymentID INT NULL,
    amount             NUMERIC(12,2) NOT NULL CHECK (amount > 0),
    date               DATE NOT NULL,
    FOREIGN KEY (categoryType) REFERENCES Category(categoryType)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    FOREIGN KEY (recurringPaymentID) REFERENCES RecurringPayment(id),
    FOREIGN KEY (accountID, userID) REFERENCES Account(id, ownerID)
);
