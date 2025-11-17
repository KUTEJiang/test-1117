package com.example.photos.service;

import lombok.Data;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class ProgressService {
    private final Map<String, Progress> progresses = new ConcurrentHashMap<>();

    public String start(long totalBytes) {
        String id = UUID.randomUUID().toString();
        Progress p = new Progress();
        p.setUploadId(id);
        p.setTotalBytes(totalBytes);
        p.setStatus("running");
        p.setUpdatedAt(Instant.now());
        progresses.put(id, p);
        return id;
    }

    public void advance(String id, long delta) {
        Progress p = progresses.get(id);
        if (p != null) {
            p.setReceivedBytes(p.getReceivedBytes() + delta);
            p.setUpdatedAt(Instant.now());
        }
    }

    public void success(String id) {
        Progress p = progresses.get(id);
        if (p != null) {
            p.setStatus("success");
            p.setUpdatedAt(Instant.now());
        }
    }

    public void error(String id) {
        Progress p = progresses.get(id);
        if (p != null) {
            p.setStatus("error");
            p.setUpdatedAt(Instant.now());
        }
    }

    public Progress get(String id) { return progresses.get(id); }

    @Data
    public static class Progress {
        private String uploadId;
        private long receivedBytes;
        private long totalBytes;
        private String status;
        private Instant updatedAt;
    }
}
