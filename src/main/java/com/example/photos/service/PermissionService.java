package com.example.photos.service;

import com.example.photos.model.FileMetadata;
import com.example.photos.model.Visibility;
import org.springframework.stereotype.Service;

@Service
public class PermissionService {
    public boolean canAccess(FileMetadata meta, String requesterId) {
        if (meta.getVisibility() == Visibility.PUBLIC) return true;
        if (meta.getVisibility() == Visibility.PRIVATE) return meta.getOwnerId().equals(requesterId);
        if (meta.getVisibility() == Visibility.SHARED) {
            // 简化：共享策略可扩展，此处仅允许所有者访问
            return meta.getOwnerId().equals(requesterId);
        }
        return false;
    }
}
