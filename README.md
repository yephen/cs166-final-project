# CS 166 Personal Finance Database

## Project description

This project is a PostgreSQL database for personal-finance tracking. It stores users, accounts, transaction categories, recurring payments, and individual transactions, with seed data and indexes for testing reporting and query performance.

For schema details, data files, integrity constraints, report-query ideas, and index-analysis guidance, see [Project Details](docs/project-details.md).

<!-- TODO: Update this description after the GUI is added so it describes the application's interface and end-to-end user workflows. -->

## Setup

### Requirements

- PostgreSQL 12 or later
- `psql`
- A PostgreSQL login with permission to create, drop, and rebuild tables and indexes

Keep database credentials in local environment variables:

- `DB_USER`
- `DB_PASS`

Do not commit credentials.

### Windows setup

Open PowerShell in the project root.

Create the database role and database as a PostgreSQL administrator:

```powershell
$env:DB_USER = "cs166_user"
$env:DB_PASS = "your-local-password"
psql -U postgres -d postgres -c "CREATE ROLE cs166_user WITH LOGIN PASSWORD 'your-local-password';"
psql -U postgres -d postgres -c "CREATE DATABASE myproject OWNER cs166_user;"
```

Load the schema, indexes, and normal seed data:

```powershell
$env:PGPASSWORD = $env:DB_PASS
psql -v ON_ERROR_STOP=1 -U $env:DB_USER -d myproject -f database.sql
```

To add the optional 100,000-row bulk dataset:

```powershell
psql -v ON_ERROR_STOP=1 -U $env:DB_USER -d myproject -f sql/04_bulk_data.sql
```

To reset and rebuild the database manually:

```powershell
psql -v ON_ERROR_STOP=1 -U $env:DB_USER -d myproject -f sql/99_drop_all.sql
psql -v ON_ERROR_STOP=1 -U $env:DB_USER -d myproject -f sql/01_create_tables.sql
psql -v ON_ERROR_STOP=1 -U $env:DB_USER -d myproject -f sql/02_indexes.sql
psql -v ON_ERROR_STOP=1 -U $env:DB_USER -d myproject -f sql/03_seed_data.sql
```
