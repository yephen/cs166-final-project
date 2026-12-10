# Project Details

## Tables

- `Users` stores the people who own accounts.
- `Account` stores checking, savings, or credit accounts and their balances.
- `Category` stores the transaction categories.
- `RecurringPayment` stores payments that repeat.
- `Transactions` stores the individual transactions.

The account has a composite key made from `(id, ownerID)`. The recurring payment and transaction tables use it to check that the user really owns the account they are connected to.

## Sample data

The files in `Data` are pipe-separated and loaded with `\copy`:

- `users-ascii.txt`
- `category-ascii.txt`
- `account-ascii.txt`
- `recurringpayment-ascii.txt`
- `transactions-ascii.txt`

The regular data has 20 users, 38 accounts, 37 recurring payments, and 575 transactions. Some transactions have no recurring payment ID because they are one-time transactions.

The optional bulk script adds 100,000 more transactions. It is separate so it does not have to be run for normal setup.

## Constraints

The tables use primary keys, a unique key, `NOT NULL`, positive amount checks, and foreign keys. These help stop invalid rows from being added.

For example, this transaction should fail because account 10 belongs to user 1, not user 2:

```sql
INSERT INTO Transactions
  (id, accountID, userID, categoryType, amount, date)
VALUES
  (999999, 10, 2, 'Groceries', 25.00, '2026-12-08');
```

The other constraint examples are in `sql/05_integrity_demo.sql`. They test primary key, unique, missing value, CHECK, foreign key, too-long category, and delete-restriction errors. Each test is rolled back.

## Report queries

The six report queries are in `sql/05_report_queries.sql`:

1. Find the largest transaction in a month. This joins a transaction to its user, account, and category.
2. Show transaction count, total, and average amount for each category.
3. Find the category or categories with the most transactions. This uses a subquery to find the highest count.
4. Find categories that were used in every account belonging to the selected user. This uses nested `NOT EXISTS`.
5. Rank the user's accounts by how many transactions they have. Accounts with no transactions are included too.
6. Find the month where the user had the largest total of transactions.

The report file has a default user and month near the top. Q4 only returns categories if the user has at least one account.

## Indexes

The database creates these indexes:

- `idx_transactions_account`
- `idx_transactions_recurring`
- `idx_transactions_category_date`
- `idx_transactions_user`
- `idx_transactions_date`
- `idx_recurring_account`

The date index can help when filtering transactions to a smaller date range. The category/date index can help with reports filtering on both of those columns.

For example, the first test query groups transactions by account for one year:

```sql
EXPLAIN (ANALYZE, BUFFERS)
SELECT accountID, COUNT(*), SUM(amount)
FROM Transactions
WHERE date BETWEEN DATE '2025-01-01' AND DATE '2025-12-31'
GROUP BY accountID;
```

The second query looks at Groceries transactions after a certain date:

```sql
EXPLAIN (ANALYZE, BUFFERS)
SELECT categoryType, COUNT(*), SUM(amount)
FROM Transactions
WHERE categoryType = 'Groceries'
  AND date >= DATE '2025-01-01'
GROUP BY categoryType;
```

Compare the query plans before and after creating the indexes. The steps and a results template are in `docs/explain_analyze_results.md`. An index can make a query faster, but it takes extra space and needs to be updated when rows change. PostgreSQL might still use a sequential scan if that looks cheaper.
