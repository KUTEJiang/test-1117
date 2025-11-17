package com.example.photos.service;

import com.example.photos.config.AppProperties;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.*;
import java.time.LocalDate;
import java.util.UUID;

@Service
public class StorageService {
    private final AppProperties props;

    public StorageService(AppProperties props) {
        this.props = props;
        initDirs();
    }

    public void initDirs() {
        try {
            Files.createDirectories(Path.of(props.getStorage().getRoot()));
            Files.createDirectories(Path.of(props.getStorage().getTemp()));
        } catch (IOException e) {
            throw new RuntimeException("初始化存储目录失败: " + e.getMessage(), e);
        }
    }

    public Path tempFilePath(String ownerId, String ext) {
        String name = UUID.randomUUID() + (ext != null ? ("." + ext) : "");
        return Path.of(props.getStorage().getTemp(), name);
    }

    public Path finalFilePath(String ownerId, String storedName) {
        LocalDate d = LocalDate.now();
        Path dir = Path.of(props.getStorage().getRoot(), String.valueOf(d.getYear()), String.format("%02d", d.getMonthValue()), String.format("%02d", d.getDayOfMonth()), ownerId);
        try { Files.createDirectories(dir); } catch (IOException ignored) {}
        return dir.resolve(storedName);
    }

    public void atomicMove(Path from, Path to) {
        try {
            Files.move(from, to, StandardCopyOption.ATOMIC_MOVE);
        } catch (IOException e) {
            throw new RuntimeException("文件移动失败: " + e.getMessage(), e);
        }
    }
}
