# DB Backup CLI Tool

A small, reliable command-line utility to create compressed backups for **Postgres** and **MySQL** databases. Designed to be run from cron, CI pipelines, or ad-hoc from your workstation.

---

## Features

* Create timestamped SQL dumps for Postgres or MySQL
* Built-in gzip compression (or no compression)
* Keep a configurable number of backups (retention)
* Supports reading DB password from environment variable
* Dry-run mode to print the generated command without executing
* Verbose logging and exit codes for automation

---

## Requirements

* Java 17+ (or the JDK used when building the project)
* Maven (for building the JAR) or a prebuilt JAR
* `pg_dump` available on PATH for Postgres backups
* `mysqldump` available on PATH for MySQL backups

---

## Build

1. Clone the repository:

```bash
git clone https://github.com/HarshJani1/DB-BACKUP-CLI-TOOL.git
cd DB-BACKUP-CLI-TOOL
```

2. Build the executable JAR with Maven:

```bash
mvn clean package
```

After building, the runnable JAR will be under `target/` (for example `target/db-backup-1.0.0.jar`).

> **For use:** first build the JAR file and then run the tool as shown below.

---

## Usage

Run the JAR with `java -jar` and pass the flags described in the table below.

```bash
java -jar target/db-backup-1.0.0.jar --db=postgres --database=mydb --user=dbuser --out=/backups --compress=gzip --retain=7 --host=localhost
```

### Example — Postgres (prompt for password)

```bash
java -jar target/db-backup-1.0.0.jar --db=postgres --database=example_db --user=postgres --out=/var/backups
```

### Example — MySQL (password from env)

```bash
export DB_PASS=SuperSecret
java -jar target/db-backup-1.0.0.jar --db=mysql --database=myapp --user=root --password-from-env=DB_PASS --out=./backups --compress=none
```

---

## CLI Options (table)

| Option                                 | Description                                                                                                     |                                          |
| -------------------------------------- | --------------------------------------------------------------------------------------------------------------- | ---------------------------------------- |
| `--compress=<compress>`                | `gzip                                                                                                           | none`— compression type (default:`gzip`) |
| `--database=<database>`                | Database name to back up                                                                                        |                                          |
| `--db=<dbType>`                        | `postgres                                                                                                       | mysql` — database engine                 |
| `--dry-run`                            | Print the command that would be executed and exit (do not run)                                                  |                                          |
| `-h`, `--help`                         | Show help message and exit                                                                                      |                                          |
| `--host=<host>`                        | DB host (default: `localhost`)                                                                                  |                                          |
| `--out=<outDir>`                       | Output directory for backups (will be created if missing)                                                       |                                          |
| `--password[=<password>]`              | Database password (optional). If omitted and `--password-from-env` not set, the tool will prompt interactively. |                                          |
| `--password-from-env=<passwordEnvVar>` | Environment variable name that holds DB password (e.g. `DB_PASS`)                                               |                                          |
| `--port=<port>`                        | DB port (defaults: Postgres `5432`, MySQL `3306`)                                                               |                                          |
| `--retain=<retain>`                    | Number of backups to keep (optional) — older backups will be deleted beyond this count                          |                                          |
| `--user=<user>`                        | DB user                                                                                                         |                                          |
| `-V`, `--version`                      | Print version information and exit                                                                              |                                          |
| `--verbose`                            | Enable verbose logging                                                                                          |                                          |

---

## Best practices

* Use `--password-from-env` in automation (CI, cronjobs) instead of `--password` on the CLI to avoid leaking secrets in process lists.
* Keep the output directory on a different disk or mount point to protect against primary disk failures.
* Use `--retain` to prevent unbounded disk usage.
* Test `--dry-run` when adding new cron jobs to verify the exact command.

---

## Troubleshooting

* If `pg_dump` or `mysqldump` is not found, install the corresponding client tools or update your PATH.
* Permission errors writing to `--out` can be solved by choosing a directory writable by the user running the job.
* If backups are empty, verify the database user has `SELECT` and sufficient permissions for dumping.

---

## Contributing

Pull requests are welcome. For bug fixes and features, open an issue first to discuss scope and design.

---

## License

MIT

---

If you want, I can also create a sample cron entry and a systemd service file for automated backups — tell me the schedule you prefer.
