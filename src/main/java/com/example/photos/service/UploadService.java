package com.example.photos.service;

import com.example.photos.config.AppProperties;
import com.example.photos.model.FileMetadata;
import com.example.photos.repo.FileMetadataRepository;
import com.example.photos.util.MimeUtils;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.HexFormat;

@Service
public class UploadService {
    private final AppProperties props;
    private final StorageService storage;
    private final ProgressService progressService;
    private final FileMetadataRepository repo;

    public UploadService(AppProperties props, StorageService storage, ProgressService progressService, FileMetadataRepository repo) {
        this.props = props;
        this.storage = storage;
        this.progressService = progressService;
        this.repo = repo;
    }

    public Result upload(String ownerId, MultipartFile file) throws Exception {
        if (file == null || file.isEmpty()) throw new IllegalArgumentException("文件为空");
        if (file.getSize() > 10 * 1024 * 1024) throw new IllegalArgumentException("文件超过10MB限制");
        String originalName = file.getOriginalFilename();
        String ext = (originalName != null && originalName.contains(".")) ? originalName.substring(originalName.lastIndexOf('.') + 1) : null;

        String uploadId = progressService.start(file.getSize());

        Path temp = storage.tempFilePath(ownerId, ext);
        long received = 0;
        String mime;
        MessageDigest sha256 = MessageDigest.getInstance("SHA-256");
        try (InputStream in = file.getInputStream()) {
            byte[] buf = new byte[8192];
            int len;
            // 探测类型（基于Tika）；同时读流写入临时文件
            mime = MimeUtils.detect(in);
            if (props.getWhitelistMime() != null && !props.getWhitelistMime().contains(mime)) {
                throw new IllegalArgumentException("不支持的文件类型:" + mime);
            }
            if (!MimeUtils.isImage(mime)) throw new IllegalArgumentException("仅允许图片类型");
        }
        // 重新读取流并写入（避免Tika消耗流内容，实际生产中应使用可回读流或先缓存）
        try (InputStream in = file.getInputStream()) {
            try (var out = Files.newOutputStream(temp)) {
                byte[] buf = new byte[8192];
                int len;
                while ((len = in.read(buf)) > 0) {
                    out.write(buf, 0, len);
                    sha256.update(buf, 0, len);
                    received += len;
                    progressService.advance(uploadId, len);
                }
            }
        }
        String checksum = HexFormat.of().formatHex(sha256.digest());

        String storedName = temp.getFileName().toString();
        Path finalPath = storage.finalFilePath(ownerId, storedName);
        storage.atomicMove(temp, finalPath);

        FileMetadata meta = new FileMetadata();
        meta.setOwnerId(ownerId);
        meta.setOriginalName(originalName);
        meta.setStoredName(storedName);
        meta.setContentType(mime);
        meta.setSizeBytes(received);
        meta.setChecksum(checksum);
        meta.setStoragePath(finalPath.toString());
        meta.setCreatedAt(Instant.now());
        meta.setUpdatedAt(Instant.now());
        meta = repo.save(meta);

        progressService.success(uploadId);
        return new Result(meta, uploadId);
    }

    public record Result(FileMetadata metadata, String uploadId) {}
}
