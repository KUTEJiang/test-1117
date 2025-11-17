package com.example.photos.model;

import jakarta.persistence.*;
import lombok.Data;
import java.time.Instant;

@Entity
@Table(name = "access_log")
@Data
public class AccessLog {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long fileId;
    private String action; // upload/download/preview/delete
    private String requesterId;
    private String ip;
    private String userAgent;
    private String referer;
    private String status;
    private Instant timestamp = Instant.now();
}
