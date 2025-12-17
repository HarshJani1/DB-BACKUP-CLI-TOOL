package core;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;


import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.List;
import java.util.Map;


public class ProcessExecutor {
    private static final Logger logger = LoggerFactory.getLogger(ProcessExecutor.class);


    public static Process startProcess(List<String> command, Map<String, String> extraEnv) throws IOException {
        ProcessBuilder pb = new ProcessBuilder(command);
        Map<String, String> env = pb.environment();
        if (extraEnv != null) {
            env.putAll(extraEnv);
        }
        pb.redirectErrorStream(false); // we capture stderr separately
        logger.debug("Starting process: {}", String.join(" ", command));
        return pb.start();
    }

    public static String captureAndWaitForExit(Process process) throws InterruptedException, IOException {
// Capture stderr into a string while the process runs
        StringBuilder stderr = new StringBuilder();
        Thread errThread = new Thread(() -> {
            try (InputStream is = process.getErrorStream();
                 InputStreamReader isr = new InputStreamReader(is);
                 BufferedReader br = new BufferedReader(isr)) {
                String line;
                while ((line = br.readLine()) != null) {
                    stderr.append(line).append('\n');
                    logger.warn("[PROC-ERR] {}", line);
                }
            } catch (IOException e) {
                logger.debug("Error reading stderr: {}", e.getMessage());
            }
        });
        errThread.setDaemon(true);
        errThread.start();


        int exit = process.waitFor();
        errThread.join();
        logger.debug("Process exited with code {}", exit);
        return stderr.toString();
    }

}
