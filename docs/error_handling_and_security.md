Part F — Error Handling and Security

1. Input Validation

The Personal Finance Manager implements application-level input validation to prevent invalid data from reaching the database.

The account management interface validates:

Required user selection.

Numerical account IDs and balances.

Nonempty account types.

Maximum account type length of 30 characters.

Monetary values with no more than two decimal places.

Balance values within the supported database range.

Invalid inputs produce warning messages without terminating the application or executing the corresponding database operation.

## 2. Database Integrity Constraints

PostgreSQL provides an additional layer of validation through database constraints.

| Constraint | Purpose |
| --- | --- |
| PRIMARY KEY | Prevents duplicate record identifiers. |
| FOREIGN KEY | Maintains referential integrity between tables. |
| NOT NULL | Prevents missing required values. |
| CHECK | Enforces valid transaction amounts and recurring payment counts. |
| UNIQUE | Enforces uniqueness requirements. |

For example, deleting an account associated with existing transactions or recurring payments is prevented by foreign-key constraints.

3. Exception Handling

The Java application uses try-catch blocks to handle invalid inputs and database exceptions.

Specific exceptions and PostgreSQL error codes include:

NumberFormatException: Handles invalid numerical input.

SQLException: Handles database operation failures.

SQLState 23505: Handles duplicate primary key violations.

SQLState 23503: Handles foreign-key violations.

The GUI displays warning, error, and success messages through dialog boxes. Deletion operations also require user confirmation.

Database resources are managed using try-with-resources to automatically close connections, prepared statements, and result sets.

4. Security

SQL Injection Prevention

The reviewed DAO classes use JDBC PreparedStatement objects and parameter binding instead of directly concatenating user input into SQL statements.

Parameter binding methods include setInt(), setString(), and setBigDecimal().

This separates SQL instructions from user-provided values and helps prevent SQL injection.

Credential Management

The database password is retrieved from the DB_PASSWORD environment variable instead of being hardcoded into the Java source code.

User-Specific Operations

Database queries filter financial records using the selected user's ID. Account update and deletion operations additionally verify the account owner through SQL conditions.

Security Limitations

The current application uses user selection rather than authentication. Therefore, user-specific filtering does not constitute access control.

The local database configuration also uses the PostgreSQL administrator account. Future improvements should include authentication, authorization, configurable database connection settings, a dedicated database account with limited privileges, and sanitized database error messages.

## 5. Testing and Verification

Eleven test cases were performed to evaluate successful database
operations, input validation, database integrity, exception handling,
and SQL injection prevention.

| Test | Description | Expected Outcome | Result |
| --- | --- | --- | --- |
| F1 | Valid account insertion | Account successfully created | Pass |
| F2 | Duplicate account ID | Duplicate ID warning | Pass |
| F3 | Invalid numerical balance | Numerical validation warning | Pass |
| F4 | Empty account type | Required field warning | Pass |
| F5 | Excessive account type length | Maximum length warning | Pass |
| F6 | Invalid decimal precision | Balance precision warning | Pass |
| F7 | Valid account update | Account successfully updated | Pass |
| F8 | Deletion of referenced account | Foreign-key violation warning | Pass |
| F9 | Valid account deletion | Account successfully deleted | Pass |
| F10 | Invalid database credentials | Connection error handled | Pass |
| F11 | SQL injection-like input | Input stored as literal text | Pass |

**Overall result:** 11 out of 11 tests passed (100%).

Screenshot evidence for each test is provided in Section 6.

## 6. Screenshot Evidence

### F1 — Valid Account Insertion

![Valid account insertion](./screenshots/part_f/f1_valid_insert.png)

### F2 — Duplicate Primary Key

![Duplicate account ID](./screenshots/part_f/f2_duplicate_id.png)

### F3 — Invalid Numerical Input

![Invalid balance](./screenshots/part_f/f3_invalid_balance.png)

### F4 — Empty Account Type

![Empty account type](./screenshots/part_f/f4_empty_type.png)

### F5 — Excessive Account Type Length

![Excessive account type length](./screenshots/part_f/f5_excessive_length.png)

### F6 — Invalid Decimal Precision

![Invalid decimal precision](./screenshots/part_f/f6_invalid_precision.png)

### F7 — Valid Account Update

![Valid account update](./screenshots/part_f/f7_valid_update.png)

### F8 — Foreign-Key Violation

![Foreign-key violation](./screenshots/part_f/f8_foreign_key_violation.png)

### F9 — Valid Account Deletion

![Valid account deletion](./screenshots/part_f/f9_valid_delete.png)

### F10 — Database Connection Failure

![Database connection failure](./screenshots/part_f/f10_connection_failure.png)

### F11 — SQL Injection Prevention

![SQL injection prevention](./screenshots/part_f/f11_sql_injection.png)

7. Conclusion

The test cases demonstrate that the application handles the tested invalid inputs, enforces database integrity constraints, and provides feedback during successful and unsuccessful database operations.

Parameterized SQL statements, environment-based password management, input validation, and exception handling contribute to application reliability and security. However, these tests do not constitute a comprehensive security audit.