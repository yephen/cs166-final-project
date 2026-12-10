\set users_file 'Data/users-ascii.txt'
\set category_file 'Data/category-ascii.txt'
\set account_file 'Data/account-ascii.txt'
\set recurring_file 'Data/recurringpayment-ascii.txt'
\set transaction_file 'Data/transactions-ascii.txt'

\copy Users (id, fname, lname) FROM :'users_file' WITH (FORMAT csv, DELIMITER '|')
\copy Category (categoryType) FROM :'category_file' WITH (FORMAT csv, DELIMITER '|')
\copy Account (id, accountType, balance, ownerID) FROM :'account_file' WITH (FORMAT csv, DELIMITER '|')
\copy RecurringPayment (id, uid, aid, categoryType, numberOfTimes, amount) FROM :'recurring_file' WITH (FORMAT csv, DELIMITER '|')
\copy Transactions (id, accountID, userID, categoryType, recurringPaymentID, amount, date) FROM :'transaction_file' WITH (FORMAT csv, DELIMITER '|', NULL '')
