-- B5: executable report and query demonstrations.
\set report_month '2026-11'
\set report_user 1

\echo 'Q1 - Largest monthly transaction with user, account, and category details (multi-table JOIN)'
SELECT t.id AS transaction_id, u.fname, u.lname,
      a.id AS account_id, c.categoryType, t.amount, t.date
FROM Transactions t
JOIN Users u ON u.id = t.userID
JOIN Account a ON a.id = t.accountID AND a.ownerID = t.userID
JOIN Category c ON c.categoryType = t.categoryType
WHERE u.id = :report_user
 AND t.date >= (:'report_month' || '-01')::date
 AND t.date < (:'report_month' || '-01')::date + INTERVAL '1 month'
ORDER BY t.amount DESC, t.id
LIMIT 1;

\echo 'Q2 - Total and average spending by category (aggregate)'
SELECT c.categoryType, COUNT(t.id) AS transaction_count,
      SUM(t.amount) AS total_spent, AVG(t.amount) AS average_amount
FROM Category c
JOIN Transactions t ON t.categoryType = c.categoryType
WHERE t.userID = :report_user
GROUP BY c.categoryType
ORDER BY total_spent DESC, c.categoryType;

\echo 'Q3 - Category with the greatest number of transactions (subquery)'
WITH category_counts AS (
   SELECT t.categoryType, COUNT(*) AS transaction_count
   FROM Transactions t
   WHERE t.userID = :report_user
   GROUP BY t.categoryType
)
SELECT categoryType, transaction_count
FROM category_counts
WHERE transaction_count = (
   SELECT MAX(transaction_count)
   FROM category_counts
)
ORDER BY categoryType;

\echo 'Q4 - Categories used in every account owned by this user (relational division)'
SELECT c.categoryType
FROM Category c
WHERE EXISTS (
   SELECT 1
   FROM Account a
   WHERE a.ownerID = :report_user
)
AND NOT EXISTS (
   SELECT 1
   FROM Account a
   WHERE a.ownerID = :report_user
     AND NOT EXISTS (
         SELECT 1
         FROM Transactions t
         WHERE t.accountID = a.id
           AND t.userID = a.ownerID
           AND t.categoryType = c.categoryType
     )
)
ORDER BY c.categoryType;

\echo 'Q5 - Rank all of this user''s accounts by transaction count (ranking)'
SELECT a.id AS account_id, a.accountType,
      COUNT(t.id) AS transaction_count,
      RANK() OVER (ORDER BY COUNT(t.id) DESC) AS transaction_rank
FROM Account a
LEFT JOIN Transactions t
 ON t.accountID = a.id
AND t.userID = a.ownerID
WHERE a.ownerID = :report_user
GROUP BY a.id, a.accountType
ORDER BY transaction_rank, a.id;

\echo 'Q6 - Month with the greatest total spending (team-choice report)'
SELECT to_char(monthly.month_start, 'YYYY-MM') AS month,
      monthly.total_spent
FROM (
   SELECT date_trunc('month', t.date)::date AS month_start,
          SUM(t.amount) AS total_spent
   FROM Transactions t
   WHERE t.userID = :report_user
   GROUP BY date_trunc('month', t.date)::date
) AS monthly
ORDER BY monthly.total_spent DESC, monthly.month_start
LIMIT 1;
