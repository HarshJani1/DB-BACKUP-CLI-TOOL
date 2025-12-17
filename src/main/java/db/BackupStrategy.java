package db;

import java.util.List;
import java.util.Map;


public interface BackupStrategy {
    List<String> buildCommand();
    void populateAuthEnv(Map<String, String> env, String password);
    String filenamePrefix();
}
