package com.example.photos.service;

import com.example.photos.model.FileMetadata;
import com.example.photos.repo.FileMetadataRepository;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;

@Service
public class DownloadService {
    private final FileMetadataRepository repo;

    public DownloadService(FileMetadataRepository repo) {
        this.repo = repo;
    }

    public ResponseEntity<byte[]> download(Long id, String range) throws IOException {
        FileMetadata meta = repo.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        Path path = Path.of(meta.getStoragePath());
        long total = Files.size(path);
        byte[] all = Files.readAllBytes(path);
        HttpHeaders headers = new HttpHeaders();
        headers.add(HttpHeaders.CONTENT_TYPE, meta.getContentType());
        headers.add(HttpHeaders.ACCEPT_RANGES, "bytes");
        headers.add(HttpHeaders.ETAG, '"' + meta.getChecksum() + '"');
        headers.add(HttpHeaders.LAST_MODIFIED, String.valueOf(meta.getUpdatedAt().toEpochMilli()));

        if (StringUtils.hasText(range) && range.startsWith("bytes=")) {
            String spec = range.substring("bytes=".length());
            String[] parts = spec.split("-");
            long start = parts[0].isEmpty() ? 0 : Long.parseLong(parts[0]);
            long end = parts.length > 1 && !parts[1].isEmpty() ? Long.parseLong(parts[1]) : total - 1;
            if (start > end || end >= total) throw new ResponseStatusException(HttpStatus.REQUESTED_RANGE_NOT_SATISFIABLE);
            int len = (int) (end - start + 1);
            byte[] slice = new byte[len];
            System.arraycopy(all, (int) start, slice, 0, len);
            headers.add(HttpHeaders.CONTENT_RANGE, String.format("bytes %d-%d/%d", start, end, total));
            return new ResponseEntity<>(slice, headers, HttpStatus.PARTIAL_CONTENT);
        }
        return new ResponseEntity<>(all, headers, HttpStatus.OK);
    }
}
