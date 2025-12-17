package db;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;


public class MySQLBackupStrategy implements BackupStrategy {


    private final String host;
    private final Integer port;
    private final String user;
    private final String database;


    public MySQLBackupStrategy(String host, Integer port, String user, String database) {
        this.host = host == null || host.isBlank() ? "localhost" : host;
        this.port = port == null ? 3306 : port;
        this.user = user;
        this.database = database;
    }



    @Override
    public List<String> buildCommand() {
        List<String> cmd = new ArrayList<>();
        cmd.add("mysqldump");
        cmd.add("-h"); cmd.add(host);
        cmd.add("-P"); cmd.add(String.valueOf(port));
        if (user != null && !user.isBlank()) { cmd.add("-u"); cmd.add(user); }
        cmd.add("--single-transaction");
        cmd.add("--quick");
        cmd.add("--skip-lock-tables");
        cmd.add(database);
        return cmd;
    }


    @Override
    public void populateAuthEnv(Map<String, String> env, String password) {
        if (password != null) {
            env.put("MYSQL_PWD", password);
        }
    }

    @Override
    public String filenamePrefix() {
        return "mysql_" + database;
    }
}
