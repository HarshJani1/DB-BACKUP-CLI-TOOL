package db;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;


public class PostgresBackupStrategy implements BackupStrategy {


    private final String host;
    private final Integer port;
    private final String user;
    private final String database;


    public PostgresBackupStrategy(String host, Integer port, String user, String database) {
        this.host = host == null || host.isBlank() ? "localhost" : host;
        this.port = port == null ? 5432 : port;
        this.user = user;
        this.database = database;
    }


    @Override
    public List<String> buildCommand() {
        List<String> cmd = new ArrayList<>();
        cmd.add("pg_dump");
        cmd.add("-h"); cmd.add(host);
        cmd.add("-p"); cmd.add(String.valueOf(port));
        if (user != null && !user.isBlank()) { cmd.add("-U"); cmd.add(user); }
// plain text
        cmd.add("-F"); cmd.add("p");
// don't include ownership info by default
        cmd.add("--no-owner");
        cmd.add(database);
        return cmd;
    }


    @Override
    public void populateAuthEnv(Map<String, String> env, String password) {
        if (password != null) {
            env.put("PGPASSWORD", password);
        }
    }


    @Override
    public String filenamePrefix() {
        return "postgres_" + database;
    }
}
