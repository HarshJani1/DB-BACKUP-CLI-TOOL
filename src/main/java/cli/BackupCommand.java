package cli;

import core.BackupService;
import core.BackupServiceImpl;
import db.MySQLBackupStrategy;
import db.PostgresBackupStrategy;
import picocli.CommandLine.Command;
import picocli.CommandLine.Option;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.concurrent.Callable;

@Command(
        name = "db-backup",
        mixinStandardHelpOptions = true,
        version = "0.1.0",
        description = "Create compressed backups for Postgres or MySQL databases."
)
public class BackupCommand implements Callable<Integer> {

    private static final Logger logger = LoggerFactory.getLogger(BackupCommand.class);

    @Option(names = "--db", required = true, description = "postgres|mysql")
    String dbType;

    @Option(names = "--host", description = "DB host (default: localhost)")
    String host = "localhost";

    @Option(names = "--port", description = "DB port")
    Integer port;

    @Option(names = "--user", description = "DB user")
    String user;

    @Option(names = "--database", required = true, description = "Database name")
    String database;

    @Option(names = "--out", description = "Output directory for backups")
    Path outDir = Paths.get("backups");

    @Option(names = "--compress", description = "gzip|none (default: gzip)")
    String compress = "gzip";

    @Option(
            names = "--password",
            description = "Database password (will prompt if not provided)",
            interactive = true,
            arity = "0..1"
    )
    String password;

    @Option(
            names = "--password-from-env",
            description = "Name of environment variable that holds DB password"
    )
    String passwordEnvVar;

    @Option(names = "--retain", description = "Number of backups to keep (optional)")
    Integer retain;

    @Option(names = "--dry-run", description = "Print command and exit")
    boolean dryRun;

    @Option(names = "--verbose", description = "Verbose logging")
    boolean verbose;

    @Override
    public Integer call() throws Exception {

        // Resolve password (strict priority order)
        if (password == null || password.isBlank()) {
            if (passwordEnvVar != null && !passwordEnvVar.isBlank()) {
                password = System.getenv(passwordEnvVar);
            } else {
                password = System.getenv("DB_PASSWORD");
            }
        }

        if (password == null || password.isBlank()) {
            throw new IllegalStateException(
                    "Database password not provided. Use --password, --password-from-env, or set DB_PASSWORD."
            );
        }

        // Ensure output directory exists
        if (!Files.exists(outDir)) {
            Files.createDirectories(outDir);
        }

        BackupService service;

        if ("postgres".equalsIgnoreCase(dbType)) {
            PostgresBackupStrategy strategy =
                    new PostgresBackupStrategy(host, port, user, database);
            service = new BackupServiceImpl(strategy, outDir, compress, password);

        } else if ("mysql".equalsIgnoreCase(dbType)) {
            MySQLBackupStrategy strategy =
                    new MySQLBackupStrategy(host, port, user, database);
            service = new BackupServiceImpl(strategy, outDir, compress, password);

        } else {
            logger.error("Unsupported db type: {}", dbType);
            return 1;
        }

        if (dryRun) {
            System.out.println("Dry-run command: " + service.buildCommandString());
            return 0;
        }

        try {
            service.backup();
            if (retain != null && retain > 0) {
                service.retain(retain);
            }
            logger.info("Backup completed successfully.");
            return 0;
        } catch (Exception e) {
            logger.error("Backup failed: {}", e.getMessage());
            if (verbose) {
                e.printStackTrace();
            }
            return 1;
        }
    }
}
