package com.example.photos.model;

import jakarta.persistence.*;
import lombok.Data;
import java.time.Instant;

@Entity
@Table(name = "file_metadata")
@Data
public class FileMetadata {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String ownerId;
    private String originalName;
    private String storedName;
    private String contentType;
    private long sizeBytes;
    private String checksum;
    private String storagePath;

    @Enumerated(EnumType.STRING)
    private Visibility visibility = Visibility.PRIVATE;

    private String status = "active"; // active/deleted/temp

    private Instant createdAt = Instant.now();
    private Instant updatedAt = Instant.now();
}
