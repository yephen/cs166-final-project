-- Optional performance dataset: replaces and creates 100,000 synthetic transactions.
-- Run only after 03_seed_data.sql.
DELETE FROM Transactions
WHERE id BETWEEN 100001 AND 200000;

INSERT INTO Transactions
    (id, accountID, userID, categoryType, recurringPaymentID, amount, date)
SELECT
    100000 + g AS id,
    a.id AS accountID,
    a.ownerID AS userID,
    c.categoryType,
    NULL,
    (25 + (g % 25000)) / 100.0,
    DATE '2022-01-01' + ((g % 1500) * INTERVAL '1 day')
FROM generate_series(1, 100000) AS g
JOIN LATERAL (
    SELECT id, ownerID
    FROM Account
    ORDER BY id
    OFFSET (g % (SELECT COUNT(*) FROM Account))
    LIMIT 1
) AS a ON true
JOIN LATERAL (
    SELECT categoryType
    FROM Category
    WHERE categoryType <> 'Salary'
    ORDER BY categoryType
    OFFSET (g % (SELECT COUNT(*) FROM Category WHERE categoryType <> 'Salary'))
    LIMIT 1
) AS c ON true
ON CONFLICT (id) DO NOTHING;

ANALYZE Transactions;

\echo 'Bulk transaction rows in performance ID range:'
SELECT COUNT(*)
FROM Transactions
WHERE id BETWEEN 100001 AND 200000;
