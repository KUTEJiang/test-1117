package com.example.photos.service;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.time.temporal.ChronoUnit;

@Service
public class CleanupService {
    private final Path tempDir;

    public CleanupService(StorageService storageService) {
        this.tempDir = Path.of(System.getProperty("user.dir"), "data", "photos", "tmp");
    }

    @Scheduled(cron = "0 0 * * * *") // 每小时清理一次
    public void cleanTemp() {
        try {
            if (!Files.exists(tempDir)) return;
            Files.list(tempDir).forEach(p -> {
                try {
                    long ageHours = ChronoUnit.HOURS.between(Files.getLastModifiedTime(p).toInstant(), Instant.now());
                    if (ageHours >= 24) {
                        Files.deleteIfExists(p);
                    }
                } catch (IOException ignored) {}
            });
        } catch (IOException ignored) {}
    }
}
