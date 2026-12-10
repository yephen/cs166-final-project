CREATE INDEX idx_transactions_account ON Transactions(accountID);
CREATE INDEX idx_transactions_recurring ON Transactions(recurringPaymentID);
CREATE INDEX idx_transactions_category_date ON Transactions(categoryType, date);
CREATE INDEX idx_transactions_user ON Transactions(userID);
CREATE INDEX idx_transactions_date ON Transactions(date);
CREATE INDEX idx_recurring_account ON RecurringPayment(aid);
