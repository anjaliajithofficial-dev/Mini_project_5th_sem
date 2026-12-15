package com.college.stock.service;

import org.springframework.stereotype.Service;
import java.io.File;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Service
public class BackupService {
    private final Path dir = Paths.get("backups").toAbsolutePath();

    public BackupService() {
        try {
            Files.createDirectories(dir);
        } catch (Exception ignored) {
        }
    }

    public String createBackup() throws Exception {
        String name = "db_" + LocalDateTime.now().format(
                DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss")) + ".sql";
        Path file = dir.resolve(name);
        ProcessBuilder pb = new ProcessBuilder(
                "mysqldump", "-u", "root", "college_stock_db");
        pb.redirectOutput(file.toFile());
        pb.redirectErrorStream(true);
        Process p = pb.start();
        p.waitFor();
        if (Files.exists(file) && Files.size(file) > 0)
            return name;
        throw new RuntimeException("Backup failed");
    }

    public List<Map<String, String>> list() {
        List<Map<String, String>> out = new ArrayList<>();
        File[] files = dir.toFile().listFiles();
        if (files == null)
            return out;
        for (File f : files) {
            Map<String, String> m = new HashMap<>();
            m.put("name", f.getName());
            m.put("size", String.valueOf(f.length()));
            m.put("date", new Date(f.lastModified()).toString());
            out.add(m);
        }
        return out;
    }

    public void delete(String name) {
        try {
            Files.deleteIfExists(dir.resolve(name));
        } catch (Exception ignored) {
        }
    }

    public Path resolve(String name) {
        return dir.resolve(name);
    }
}