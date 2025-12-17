package core;


import db.BackupStrategy;
import io.CompressionService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import util.FileUtils;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class BackupServiceImpl implements BackupService {


    private static final Logger logger = LoggerFactory.getLogger(BackupServiceImpl.class);
    private final BackupStrategy strategy;
    private final Path outDir;
    private final String compression; // gzip or none
    private final String password;

    public BackupServiceImpl(BackupStrategy strategy, Path outDir, String compression, String password) {
        this.strategy = strategy;
        this.outDir = outDir;
        this.compression = compression == null ? "gzip" : compression;
        this.password = password;
    }


    @Override
    public void backup() throws Exception {
        List<String> cmd = strategy.buildCommand();


        Map<String, String> env = new HashMap<>();
        strategy.populateAuthEnv(env, password);


        String prefix = strategy.filenamePrefix();
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss"));
        String finalFilename = String.format("%s_%s.sql%s", prefix, timestamp, "gzip".equalsIgnoreCase(compression) ? ".gz" : "");
        Path finalPath = outDir.resolve(finalFilename);
        Path tmpPath = FileUtils.createTempFile(outDir, finalFilename + ".tmp");


        logger.info("Starting backup. Temp file: {}", tmpPath);


        Process process = null;
        String stderr = null;
        try {
            process = ProcessExecutor.startProcess(cmd, env);
            try (InputStream in = process.getInputStream()) {
                if ("gzip".equalsIgnoreCase(compression)) {
                    CompressionService.streamToGzip(in, tmpPath);
                } else {
                    CompressionService.streamToFile(in, tmpPath);
                }
            }

            stderr = ProcessExecutor.captureAndWaitForExit(process);
            int exit = process.exitValue();
            if (exit != 0) {
                logger.error("Process exited with code {}. Stderr: {}", exit, stderr);
                Files.deleteIfExists(tmpPath);
                throw new RuntimeException("Backup process failed with exit code " + exit);
            }

            FileUtils.atomicMove(tmpPath, finalPath);
            FileUtils.setOwnerOnlyPermissions(finalPath);
            logger.info("Backup written to {}", finalPath);


        } catch (Exception e) {
            logger.error("Exception during backup: {}", e.getMessage());
            if (process != null && process.isAlive()) {
                process.destroyForcibly();
            }
            Files.deleteIfExists(tmpPath);
            throw e;
        }
    }


    @Override
    public void retain(int keep) throws Exception {
        FileUtils.deleteOldFiles(outDir, strategy.filenamePrefix(), keep);
    }


    @Override
    public String buildCommandString() {
        List<String> cmd = strategy.buildCommand();
        return String.join(" ", cmd);
    }
}
