package util;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;


import java.io.IOException;
import java.nio.file.*;
import java.nio.file.attribute.PosixFilePermission;
import java.nio.file.attribute.PosixFilePermissions;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;


public class FileUtils {
    private static final Logger logger = LoggerFactory.getLogger(FileUtils.class);


    public static Path createTempFile(Path dir, String filename) throws IOException {
        Path tmp = dir.resolve(filename + ".tmp");
        if (Files.exists(tmp)) {
            Files.delete(tmp);
        }
        Files.createFile(tmp);
        return tmp;
    }

    public static void atomicMove(Path source, Path target) throws IOException {
        try {
            Files.move(source, target, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        } catch (AtomicMoveNotSupportedException e) {
            logger.warn("Atomic move not supported, falling back to non-atomic move.");
            Files.move(source, target, StandardCopyOption.REPLACE_EXISTING);
        }
    }


    public static void setOwnerOnlyPermissions(Path p) {
        try {
// Try POSIX-style permissions if supported
            Set<PosixFilePermission> perms = PosixFilePermissions.fromString("rw-------");
            Files.setPosixFilePermissions(p, perms);
        } catch (UnsupportedOperationException | IOException e) {
            logger.debug("Could not set POSIX permissions: {}", e.getMessage());
// Windows or other FS: ignore
        }
    }



    public static void deleteOldFiles(Path dir, String prefix, int keep) throws IOException {
        if (!Files.isDirectory(dir)) return;
        List<Path> files = new ArrayList<>();
        try (DirectoryStream<Path> ds = Files.newDirectoryStream(dir, prefix + "_*.sql*")) {
            for (Path p : ds) files.add(p);
        }
        files.sort(Comparator.comparing(Path::getFileName).reversed()); // newest first
        if (files.size() <= keep) return;
        List<Path> toDelete = files.stream().skip(keep).collect(Collectors.toList());
        for (Path d : toDelete) {
            try {
                Files.deleteIfExists(d);
                logger.info("Deleted old backup: {}", d);
            } catch (IOException e) {
                logger.warn("Failed to delete {}: {}", d, e.getMessage());
            }
        }
    }
}
