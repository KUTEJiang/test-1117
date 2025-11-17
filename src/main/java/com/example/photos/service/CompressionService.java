package com.example.photos.service;

import com.example.photos.config.AppProperties;
import net.coobird.thumbnailator.Thumbnails;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Path;

@Service
public class CompressionService {
    private final AppProperties props;

    public CompressionService(AppProperties props) { this.props = props; }

    @Async
    public void compress(Path path) {
        try {
            Thumbnails.of(path.toFile())
                    .scale(1.0)
                    .outputQuality(props.getImage().getCompressionQuality())
                    .toFile(path.toFile());
        } catch (IOException ignored) {}
    }
}
