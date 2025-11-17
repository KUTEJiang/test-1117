package com.example.photos.service;

import com.example.photos.config.AppProperties;
import com.example.photos.model.FileMetadata;
import com.example.photos.repo.FileMetadataRepository;
import net.coobird.thumbnailator.Thumbnails;
import org.springframework.cache.CacheManager;
import org.springframework.cache.caffeine.CaffeineCache;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

@Service
public class PreviewService {
    private final AppProperties props;
    private final FileMetadataRepository repo;

    public PreviewService(AppProperties props, FileMetadataRepository repo) {
        this.props = props;
        this.repo = repo;
    }

    public byte[] preview(Long id) throws IOException {
        FileMetadata meta = repo.findById(id).orElseThrow();
        Path path = Path.of(meta.getStoragePath());
        try (ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            Thumbnails.of(path.toFile())
                    .size(props.getImage().getPreviewWidth(), props.getImage().getPreviewWidth())
                    .outputQuality(props.getImage().getCompressionQuality())
                    .toOutputStream(baos);
            return baos.toByteArray();
        }
    }
}
