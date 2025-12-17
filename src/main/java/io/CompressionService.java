package io;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;


import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Path;
import java.util.zip.GZIPOutputStream;


public class CompressionService {
    private static final Logger logger = LoggerFactory.getLogger(CompressionService.class);


    public static void streamToGzip(InputStream in, Path outPath) throws IOException {
        try (BufferedInputStream bis = new BufferedInputStream(in);
             FileOutputStream fos = new FileOutputStream(outPath.toFile());
             BufferedOutputStream bos = new BufferedOutputStream(fos);
             GZIPOutputStream gzos = new GZIPOutputStream(bos)) {


            byte[] buffer = new byte[8192];
            int read;
            while ((read = bis.read(buffer)) != -1) {
                gzos.write(buffer, 0, read);
            }
            gzos.finish();
        }
        logger.debug("Streamed and compressed to {}", outPath);
    }

    public static void streamToFile(InputStream in, Path outPath) throws IOException {
        try (BufferedInputStream bis = new BufferedInputStream(in);
             FileOutputStream fos = new FileOutputStream(outPath.toFile());
             BufferedOutputStream bos = new BufferedOutputStream(fos)) {
            byte[] buffer = new byte[8192];
            int read;
            while ((read = bis.read(buffer)) != -1) {
                bos.write(buffer, 0, read);
            }
            bos.flush();
        }
        logger.debug("Streamed to file {}", outPath);
    }
}
