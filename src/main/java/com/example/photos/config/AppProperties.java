package com.example.photos.config;

import java.util.List;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;
import lombok.Data;

@Component
@ConfigurationProperties(prefix = "app")
@Data
public class AppProperties {
    private Storage storage = new Storage();
    private Security security = new Security();
    private Image image = new Image();
    private List<String> whitelistMime;

    @Data
    public static class Storage {
        private String root;
        private String temp;
        private int previewCacheDays;
    }

    @Data
    public static class Security {
        private List<String> refererAllowlist;
        private String signedUrlSecret;
        private int signedUrlTtlSeconds;
    }

    @Data
    public static class Image {
        private int previewWidth;
        private double compressionQuality;
    }
}
