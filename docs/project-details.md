# Project Details

## Domain and entities

- **Users**: account owners.
- **Account**: checking, savings, and credit accounts owned by users.
- **Category**: transaction categories.
- **RecurringPayment**: recurring payment definitions.
- **Transactions**: one-off or recurring transactions.

The composite key `(id, ownerID)` on `Account` ensures that a transaction or recurring payment belongs to an account owned by the recorded user.

## Data files

The pipe-separated data files are loaded with `\copy`:

- `Data/users-ascii.txt`
- `Data/category-ascii.txt`
- `Data/account-ascii.txt`
- `Data/recurringpayment-ascii.txt`
- `Data/transactions-ascii.txt`

The normal seed contains 20 users, 38 accounts, 37 recurring payments, and 575 transactions across multiple dates and categories. The transaction file allows an empty recurring payment ID for one-off transactions.

The optional bulk script generates 100,000 additional transactions and is separate from the normal seed so standard setup remains small and predictable.

## Integrity constraints

The schema demonstrates primary and unique keys, `NOT NULL`, positive amount checks, foreign keys, and delete restrictions.

This ownership violation should fail because account 10 belongs to user 1:

```sql
INSERT INTO Transactions
  (id, accountID, userID, categoryType, amount, date)
VALUES
  (999999, 10, 2, 'Groceries', 25.00, '2026-12-08');
```

## Useful report queries

1. Join users, accounts, and transactions for spending details.
2. Aggregate total and average transaction amount by category.
3. Use a subquery to find users above their account category average.
4. Use relational division to find users with transactions in every required category.
5. Rank accounts by transaction volume.
6. Compare recurring and one-off transaction spending.

## Index performance analysis

Created indexes include:

- `idx_transactions_account`
- `idx_transactions_recurring`
- `idx_transactions_category_date`
- `idx_transactions_user`
- `idx_transactions_date`
- `idx_recurring_account`

### Date-range account activity

```sql
EXPLAIN (ANALYZE, BUFFERS)
SELECT accountID, COUNT(*), SUM(amount)
FROM Transactions
WHERE date BETWEEN DATE '2025-01-01' AND DATE '2025-12-31'
GROUP BY accountID;
```

`idx_transactions_date` should help when the date range is selective. A sequential scan may still win for a low-selectivity range.

### Category/date report

```sql
EXPLAIN (ANALYZE, BUFFERS)
SELECT categoryType, COUNT(*), SUM(amount)
FROM Transactions
WHERE categoryType = 'Groceries'
  AND date >= DATE '2025-01-01'
GROUP BY categoryType;
```

`idx_transactions_category_date` supports filtering on category and date. Compare plans with:

```sql
ANALYZE;
-- Before:
DROP INDEX idx_transactions_category_date;
EXPLAIN (ANALYZE, BUFFERS);

-- After:
CREATE INDEX idx_transactions_category_date
  ON Transactions(categoryType, date);
EXPLAIN (ANALYZE, BUFFERS);
```

Record actual and planning time, estimated versus actual rows, scan type, and buffers in `docs/explain_analyze_results.md`. Indexes add write, storage, and maintenance cost, and PostgreSQL may ignore an index when a sequential scan is cheaper.
