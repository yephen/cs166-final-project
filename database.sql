\echo 'Loading CS 166 project database'
\i sql/99_drop_all.sql
\i sql/01_create_tables.sql
\i sql/02_indexes.sql
\i sql/03_seed_data.sql
ANALYZE Users, Category, Account, RecurringPayment, Transactions;
\echo 'Normal seed complete.'
