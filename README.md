# CS 166 Personal Finance Database

## Requirements

- PostgreSQL 12 or later, with `psql` available in PowerShell
- Java 17 or later
- Maven 3.8 or later

## Set up PostgreSQL

Create a database role and database once, using a PostgreSQL administrator account. Replace the example password with a local password:

```powershell
psql -U postgres -d postgres -c "CREATE ROLE cs166_user WITH LOGIN PASSWORD 'your-local-password';"
psql -U postgres -d postgres -c "CREATE DATABASE personal_finance_db OWNER cs166_user;"
```

If the role or database already exists, update it instead:

```powershell
psql -U postgres -d postgres -c "ALTER ROLE cs166_user WITH LOGIN PASSWORD 'your-local-password';"
psql -U postgres -d postgres -c "ALTER DATABASE personal_finance_db OWNER TO cs166_user;"
```

In the project folder, configure the credentials for both `psql` and the GUI. These variables apply to the current PowerShell window:

```powershell
$env:DB_USER = "cs166_user"
$env:DB_PASSWORD = "your-local-password"
$env:PGPASSWORD = $env:DB_PASSWORD
```

The GUI connects to `jdbc:postgresql://localhost:5432/personal_finance_db` by default. To use a different JDBC URL, set `DB_URL` before starting it.

## Build and load the database

From the project folder, load the schema, indexes, and regular sample data:

```powershell
psql -v ON_ERROR_STOP=1 -U $env:DB_USER -d personal_finance_db -f database.sql
```

`database.sql` rebuilds the project tables, so it removes existing project data before reloading the sample data. Run it from the project folder because the seed script reads files from `Data`.

The optional performance dataset adds 100,000 transactions:

```powershell
psql -v ON_ERROR_STOP=1 -U $env:DB_USER -d personal_finance_db -f sql\04_bulk_data.sql
```

Running this script again replaces rows in its own ID range (`100001` through `200000`) and leaves the regular sample data alone.

## Run the GUI

With the database loaded and the environment variables set in the same PowerShell window, compile and launch the GUI:

```powershell
mvn compile exec:java "-Dexec.mainClass=Main"
```

Use the user selector at the top of the window, then navigate using the sidebar. On the Reports page, choose a report and press **Run Report**. The first report also requires a month in `YYYY-MM` format.

To check the database connection without opening the GUI:

```powershell
mvn -q compile exec:java "-Dexec.mainClass=db.ConnectionTest"
```

## Run SQL reports and demos

Run the six SQL report queries from the project folder:

```powershell
psql -v ON_ERROR_STOP=1 -U $env:DB_USER -d personal_finance_db -f sql\05_report_queries.sql
```

The script defaults to user `1` and month `2026-11`; change the values near the top of the file to run a different user or month. The GUI's Reports page provides the same six reports.

The integrity demo intentionally attempts invalid writes and prints expected constraint errors. Its transactions are rolled back:

```powershell
psql -U $env:DB_USER -d personal_finance_db -f sql\05_integrity_demo.sql
```

For index testing instructions and the results template, see [EXPLAIN ANALYZE Results](docs/explain_analyze_results.md).
