# EXPLAIN ANALYZE Results

These are the two queries used to check the indexes. Load the sample data and run `sql/04_bulk_data.sql` first, then run `ANALYZE Transactions;`.

The results below are from one local run on PostgreSQL 19 with 100,575 transactions (575 sample rows and 100,000 bulk rows). Timings and buffer counts are machine- and cache-dependent; use them as an example, not as guaranteed performance.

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

- Execution time: 8.794 ms
- Planning time: 19.766 ms
- Scan type and plan: `HashAggregate` over a `Bitmap Heap Scan`; the bitmap used the existing `idx_transactions_category_date` index.
- Estimated rows compared with actual rows: 24,144 estimated; 24,283 actual.
- Buffers: 365 shared hits; no shared reads. The bitmap index scan reported 15 index searches.

### After adding `idx_transactions_date`

- Execution time: 10.454 ms
- Planning time: 6.705 ms
- Scan type and plan: `HashAggregate` over a `Bitmap Heap Scan` using `idx_transactions_date`.
- Estimated rows compared with actual rows: 24,198 estimated; 24,283 actual.
- Buffers: 269 shared hits and 22 shared reads.

What changed: PostgreSQL used the existing category/date index before the date-only index was added, then switched to the date index. Execution was slower in this run, so the date-only index did not improve this query on this dataset. Cache state and the existing composite index affect this comparison.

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

- Execution time: 7.629 ms
- Planning time: 7.099 ms
- Scan type and plan: `GroupAggregate` over a `Bitmap Heap Scan` using `idx_transactions_date`; the scan filtered out 25,116 rows.
- Estimated rows compared with actual rows: 1,932 estimated; 1,933 actual after filtering.
- Buffers: 291 shared hits and 3 shared reads.

### After adding `idx_transactions_category_date`

- Execution time: 1.961 ms
- Planning time: 6.715 ms
- Scan type and plan: `GroupAggregate` over a `Bitmap Heap Scan` using `idx_transactions_category_date`.
- Estimated rows compared with actual rows: 1,933 estimated and actual.
- Buffers: 269 shared hits and 4 shared reads.

What changed: The composite index applied both filter conditions in the index scan, avoiding the large date-only result set and subsequent category filter. Execution time was about 74% lower in this run.

## Notes

Indexes take storage and can make inserts or updates take longer. They can still be useful when the query only needs a small part of a large table. For a small table or a filter that matches lots of rows, PostgreSQL may choose a sequential scan instead.
