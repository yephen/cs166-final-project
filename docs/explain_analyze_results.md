
These are the two queries used to check the indexes. Load the sample data and run `sql/04_bulk_data.sql` first, then run `ANALYZE Transactions;`.

The results below are from one local run on PostgreSQL 19 with 100,575 transactions (575 sample rows and 100,000 bulk rows). Timings and buffer counts are machine- and cache-dependent; use them as an example, not as guaranteed performance.

The original dataset contained 575 transactions. Using
`sql/04_bulk_data.sql`, we generated 100,000 additional
transactions, resulting in a total of 100,575 records.

We selected two queries frequently used by the application's
GUI. Both queries were tested using user ID 1 and PostgreSQL's
`EXPLAIN (ANALYZE, BUFFERS)` command.

## Query 1: Recent Transactions

This query retrieves the five most recent transactions for
a selected user on the dashboard.

### SQL Query

```sql
SELECT id, date, categoryType, amount
FROM Transactions
WHERE userID = 1
ORDER BY date DESC, id DESC
LIMIT 5;
```

### Index Created

```sql
CREATE INDEX idx_transactions_user_date_id
ON Transactions(userID, date DESC, id DESC);
```

This composite index supports both filtering by user ID
and ordering by date and transaction ID.

### Before Indexing

- Execution time: 8.794 ms
- Planning time: 19.766 ms
- Scan type and plan: `HashAggregate` over a `Bitmap Heap Scan`; the bitmap used the existing `idx_transactions_category_date` index.
- Estimated rows compared with actual rows: 24,144 estimated; 24,283 actual.
- Buffers: 365 shared hits; no shared reads. The bitmap index scan reported 15 index searches.

- Execution time: 4.958 ms
- Planning time: 0.918 ms
- Scan type: Sequential Scan
- Matching rows: 5,298
- Rows removed by filter: 95,277
- Sorting: Top-N heapsort
- Shared buffer hits: 811

- Execution time: 10.454 ms
- Planning time: 6.705 ms
- Scan type and plan: `HashAggregate` over a `Bitmap Heap Scan` using `idx_transactions_date`.
- Estimated rows compared with actual rows: 24,198 estimated; 24,283 actual.
- Buffers: 269 shared hits and 22 shared reads.

What changed: PostgreSQL used the existing category/date index before the date-only index was added, then switched to the date index. Execution was slower in this run, so the date-only index did not improve this query on this dataset. Cache state and the existing composite index affect this comparison.

- Execution time: 0.035 ms
- Planning time: 0.105 ms
- Scan type: Index Scan
- Shared buffer hits: 4
- Separate sorting: Not required

### Analysis

Before indexing, PostgreSQL scanned the entire Transactions
table and sorted the matching records to retrieve the five
most recent transactions.

After creating the composite index, PostgreSQL retrieved
the required records directly through an Index Scan without
performing a separate sorting operation.

Execution time decreased by 99.29%, representing an
approximately 141.7x measured speedup.

## Query 2: Transaction Totals by Category

This query calculates total transaction amounts by category.
The results are used to generate pie charts on the Dashboard
and Categories pages.

### SQL Query

```sql
SELECT categoryType, SUM(amount) AS total
FROM Transactions
WHERE userID = 1
GROUP BY categoryType
ORDER BY total DESC;
```

### Index Created

```sql
CREATE INDEX idx_transactions_user_category
ON Transactions(userID, categoryType)
INCLUDE (amount);
```

This covering index supports filtering by user ID and
grouping by category while including the amount required
for aggregation.

### Before Indexing

![Query 2 before indexing](screenshots/Q2_before.webp)

- Execution time: 5.802 ms
- Planning time: 0.189 ms
- Scan type: Sequential Scan
- Aggregation: HashAggregate
- Shared buffer hits: 805

### After Indexing

![Query 2 after indexing](screenshots/Q2_after.webp)

- Execution time: 0.963 ms
- Planning time: 0.164 ms
- Scan type: Index Only Scan
- Aggregation: GroupAggregate
- Heap fetches: 0
- Shared buffer hits: 30

### Analysis

Before indexing, PostgreSQL performed a sequential scan
and used hash aggregation to calculate category totals.

After creating the covering index, PostgreSQL switched
to an Index Only Scan and GroupAggregate. Zero heap
fetches indicate that the required data was retrieved
directly from the index during this execution.

Execution time decreased by 83.40%, representing an
approximately 6.02x measured speedup.

## Performance Summary

| Query | Before | After | Reduction | Speedup |
|---|---:|---:|---:|---:|
| Recent Transactions | 4.958 ms | 0.035 ms | 99.29% | 141.7x |
| Category Totals | 5.802 ms | 0.963 ms | 83.40% | 6.02x |

## Indexing Trade-offs

Indexes improve query performance but require additional
storage and maintenance. Insert, update, and delete
operations may become slower because PostgreSQL must
maintain the indexes.

The composite indexes may also overlap with existing
single-column indexes. However, existing indexes should
not be removed without evaluating their usefulness for
other queries.

- Execution time: 7.629 ms
- Planning time: 7.099 ms
- Scan type and plan: `GroupAggregate` over a `Bitmap Heap Scan` using `idx_transactions_date`; the scan filtered out 25,116 rows.
- Estimated rows compared with actual rows: 1,932 estimated; 1,933 actual after filtering.
- Buffers: 291 shared hits and 3 shared reads.

## Experimental Limitations

- Execution time: 1.961 ms
- Planning time: 6.715 ms
- Scan type and plan: `GroupAggregate` over a `Bitmap Heap Scan` using `idx_transactions_category_date`.
- Estimated rows compared with actual rows: 1,933 estimated and actual.
- Buffers: 269 shared hits and 4 shared reads.

What changed: The composite index applied both filter conditions in the index scan, avoiding the large date-only result set and subsequent category filter. Execution time was about 74% lower in this run.

## Conclusion

Both composite indexes significantly improved the
performance of frequently used application queries.
The experiments demonstrate how indexes can reduce
execution time, unnecessary table scans, and buffer
accesses in the Personal Finance Manager application.
