# EXPLAIN ANALYZE Results

These are the two queries we plan to use to check the indexes. Load the sample data and run `sql/04_bulk_data.sql` first, then run `ANALYZE;`.

The PostgreSQL client was not available when this file was written, so there are no real results filled in yet. Run the tests on the database and fill in the values below.

For each query, first drop the index being tested, run `ANALYZE;`, and run the query with `EXPLAIN (ANALYZE, BUFFERS)`. That is the before result. Then recreate the index, run `ANALYZE;` again, and run the query again. Save both outputs and compare the scan type, row estimates, execution time, and buffers.

## Query 1: filter by date

Before:

```sql
DROP INDEX IF EXISTS idx_transactions_date;
ANALYZE;
```

```sql
EXPLAIN (ANALYZE, BUFFERS)
SELECT accountID, COUNT(*), SUM(amount)
FROM Transactions
WHERE date BETWEEN DATE '2025-01-01' AND DATE '2025-12-31'
GROUP BY accountID;
```

After:

```sql
CREATE INDEX idx_transactions_date ON Transactions(date);
ANALYZE;
```

Run the same `EXPLAIN` query again.

### Before adding `idx_transactions_date`

- Execution time:
- Planning time:
- Scan type and plan:
- Estimated rows compared with actual rows:
- Buffers:

### After adding `idx_transactions_date`

- Execution time:
- Planning time:
- Scan type and plan:
- Estimated rows compared with actual rows:
- Buffers:

What changed:

## Query 2: filter by category and date

Before:

```sql
DROP INDEX IF EXISTS idx_transactions_category_date;
ANALYZE;
```

```sql
EXPLAIN (ANALYZE, BUFFERS)
SELECT categoryType, COUNT(*), SUM(amount)
FROM Transactions
WHERE categoryType = 'Groceries'
  AND date >= DATE '2025-01-01'
GROUP BY categoryType;
```

After:

```sql
CREATE INDEX idx_transactions_category_date
    ON Transactions(categoryType, date);
ANALYZE;
```

Run the same `EXPLAIN` query again.

### Before adding `idx_transactions_category_date`

- Execution time:
- Planning time:
- Scan type and plan:
- Estimated rows compared with actual rows:
- Buffers:

### After adding `idx_transactions_category_date`

- Execution time:
- Planning time:
- Scan type and plan:
- Estimated rows compared with actual rows:
- Buffers:

What changed:

## Notes

Indexes take storage and can make inserts or updates take longer. They can still be useful when the query only needs a small part of a large table. For a small table or a filter that matches lots of rows, PostgreSQL may choose a sequential scan instead.
