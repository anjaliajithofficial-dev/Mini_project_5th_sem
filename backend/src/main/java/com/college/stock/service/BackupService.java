// src/main/java/com/college/stock/service/BackupService.java
package com.college.stock.service;

import com.college.stock.entity.BackupLog;
import com.college.stock.repo.BackupLogRepository;
import com.college.stock.toc.TocEventPublisher;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.nio.file.*;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Map;

@Service
public class BackupService {

    private static final Logger log = LoggerFactory.getLogger(BackupService.class);

    private final BackupLogRepository logs;
    private final TocEventPublisher toc;

    @Value("${spring.datasource.url}")
    private String dbUrl;

    @Value("${spring.datasource.username}")
    private String dbUser;

    @Value("${spring.datasource.password}")
    private String dbPass;

    @Value("${app.backup-dir:backups}")
    private String backupDir;

    @Value("${app.backup.retention-days:30}")
    private int retentionDays;

    public BackupService(BackupLogRepository logs, TocEventPublisher toc) {
        this.logs = logs;
        this.toc = toc;
    }

    // ---- Called by /api/admin/backups (manual trigger)
    @Transactional
    public BackupLog createBackup() {
        String fileName = "backup-" + LocalDate.now(ZoneOffset.UTC)
                + "-" + System.currentTimeMillis() + ".sql";
        Path dir = Paths.get(backupDir);
        Path file = dir.resolve(fileName);

        BackupLog entry = BackupLog.builder()
                .fileName(fileName)
                .status("FAILED")
                .build();

        try {
            Files.createDirectories(dir);
            String dbName = extractDbName(dbUrl);

            boolean dumped = tryMysqldump(dbName, file);
            if (!dumped) {
                // Fallback: write a placeholder so the demo works without mysqldump
                Files.writeString(file,
                        "-- Fallback backup: mysqldump not available on PATH.\n"
                      + "-- Database: " + dbName + "\n"
                      + "-- Generated: " + Instant.now() + "\n");
                entry.setStatus("PARTIAL");
                entry.setMessage("mysqldump unavailable — wrote placeholder");
            } else {
                entry.setStatus("SUCCESS");
                entry.setMessage("Backup completed");
            }

            entry.setFileSize(Files.size(file));
        } catch (Exception e) {
            log.error("Backup failed", e);
            entry.setStatus("FAILED");
            entry.setMessage("Error: " + e.getMessage());
        }

        entry = logs.save(entry);

        toc.publish("BACKUP_CREATED", "BackupLog", entry.getId(),
                Map.of("fileName", entry.getFileName(),
                       "status", entry.getStatus(),
                       "size", entry.getFileSize()));

        return entry;
    }

    // ---- Daily at 2 AM
    @Scheduled(cron = "0 0 2 * * *")
    public void dailyBackup() {
        log.info("Scheduled backup starting");
        try {
            BackupLog entry = createBackup();
            log.info("Scheduled backup finished: {} → {}", entry.getFileName(), entry.getStatus());
            purgeOldBackups(retentionDays);
        } catch (Exception e) {
            log.error("Scheduled backup failed", e);
        }
    }

    // ---- Purge backups older than retentionDays
    public int purgeOldBackups(int days) {
        Path dir = Paths.get(backupDir);
        if (!Files.exists(dir)) return 0;

        Instant cutoff = Instant.now().minusSeconds(days * 86400L);
        int removed = 0;

        try (DirectoryStream<Path> stream = Files.newDirectoryStream(dir, "backup-*.sql")) {
            for (Path p : stream) {
                if (Files.getLastModifiedTime(p).toInstant().isBefore(cutoff)) {
                    try {
                        Files.delete(p);
                        removed++;
                    } catch (IOException e) {
                        log.warn("Could not delete old backup {}", p, e);
                    }
                }
            }
        } catch (IOException e) {
            log.warn("Purge failed", e);
        }
        log.info("Purged {} old backup(s) older than {} days", removed, days);
        return removed;
    }

    public List<Path> listBackups() {
        Path dir = Paths.get(backupDir);
        if (!Files.exists(dir)) return List.of();
        try (DirectoryStream<Path> stream = Files.newDirectoryStream(dir, "backup-*.sql")) {
            return java.util.stream.StreamSupport.stream(stream.spliterator(), false)
                    .sorted()
                    .toList();
        } catch (IOException e) {
            return List.of();
        }
    }

    // ---- helpers
    private boolean tryMysqldump(String dbName, Path outFile) {
        try {
            ProcessBuilder pb = new ProcessBuilder(
                    "mysqldump",
                    "-u" + dbUser,
                    "-p" + dbPass,
                    "--databases", dbName,
                    "-r", outFile.toAbsolutePath().toString()
            );
            pb.redirectErrorStream(true);
            Process proc = pb.start();
            boolean finished = proc.waitFor(30, java.util.concurrent.TimeUnit.SECONDS);
            if (!finished) {
                proc.destroyForcibly();
                return false;
            }
            return proc.exitValue() == 0 && Files.exists(outFile);
        } catch (Exception e) {
            log.warn("mysqldump not available: {}", e.getMessage());
            return false;
        }
    }

    private String extractDbName(String jdbcUrl) {
        // jdbc:mysql://host:port/dbname?params
        try {
            String noPrefix = jdbcUrl.substring(jdbcUrl.indexOf("//") + 2);
            String afterSlash = noPrefix.substring(noPrefix.indexOf("/") + 1);
            int q = afterSlash.indexOf('?');
            return q >= 0 ? afterSlash.substring(0, q) : afterSlash;
        } catch (Exception e) {
            return "stock_portal";
        }
    }
}