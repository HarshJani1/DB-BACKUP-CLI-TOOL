package core;

import java.nio.file.Path;


public interface BackupService {
    void backup() throws Exception;
    void retain(int keep) throws Exception;
    String buildCommandString();
}
