# CS 166 Personal Finance Database

## About

This project is a database for keeping track of users, their accounts, and their transactions. It also has categories and recurring payments. The database is the main part of this project. The GUI is being worked on separately.

More information about the tables, reports, and indexes is in [Project Details](docs/project-details.md).

## Setup

You need PostgreSQL 12 or later and `psql` installed. You also need a PostgreSQL role that can create tables and indexes.

The database login should be set with local environment variables. Do not put the password in the project files.

In PowerShell, from the project folder:

```powershell
$env:DB_USER = "cs166_user"
$env:DB_PASS = "your-local-password"
```

If you are setting up the role and database for the first time, run these as a PostgreSQL administrator:

```powershell
psql -U postgres -d postgres -c "CREATE ROLE cs166_user WITH LOGIN PASSWORD 'your-local-password';"
psql -U postgres -d postgres -c "CREATE DATABASE myproject OWNER cs166_user;"
```

If they already exist, update the password and database owner instead:

```powershell
psql -U postgres -d postgres -c "ALTER ROLE cs166_user WITH LOGIN PASSWORD 'your-local-password';"
psql -U postgres -d postgres -c "ALTER DATABASE myproject OWNER TO cs166_user;"
```

Load the tables, indexes, and regular sample data:

```powershell
$env:PGPASSWORD = $env:DB_PASS
psql -v ON_ERROR_STOP=1 -U $env:DB_USER -d myproject -f database.sql
```

Run the command from the project folder because the seed script reads data files using paths relative to that folder.

There is also a larger dataset for testing the indexes. It adds 100,000 transactions:

```powershell
psql -v ON_ERROR_STOP=1 -U $env:DB_USER -d myproject -f sql/04_bulk_data.sql
```

Running this script again replaces the rows in its ID range (`100001` through `200000`) and leaves the regular sample data alone.

To rebuild the database manually, run these from the project folder:

```powershell
psql -v ON_ERROR_STOP=1 -U $env:DB_USER -d myproject -f sql/99_drop_all.sql
psql -v ON_ERROR_STOP=1 -U $env:DB_USER -d myproject -f sql/01_create_tables.sql
psql -v ON_ERROR_STOP=1 -U $env:DB_USER -d myproject -f sql/02_indexes.sql
psql -v ON_ERROR_STOP=1 -U $env:DB_USER -d myproject -f sql/03_seed_data.sql
```

## Running the reports and constraint demo

The report queries can be run with:

```powershell
psql -v ON_ERROR_STOP=1 -U $env:DB_USER -d myproject -f sql/05_report_queries.sql
```

The script uses user `1` and month `2026-11` by default. Edit the values near the top of the file if you want to run the reports for a different user or month.

To see examples of database constraints rejecting bad data, run:

```powershell
psql -U $env:DB_USER -d myproject -f sql/05_integrity_demo.sql
```

It is expected to print errors for those test statements. They are in transactions that get rolled back.

For the index test instructions and a place to record results, see [EXPLAIN ANALYZE Results](docs/explain_analyze_results.md).
