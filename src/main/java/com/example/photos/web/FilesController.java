package com.example.photos.web;

import com.example.photos.model.FileMetadata;
import com.example.photos.repo.FileMetadataRepository;
import com.example.photos.service.*;
import com.example.photos.util.SignatureUtils;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.time.Instant;
import java.util.*;

@RestController
@RequestMapping("/files")
public class FilesController {
    private final UploadService uploadService;
    private final DownloadService downloadService;
    private final PreviewService previewService;
    private final PermissionService permissionService;
    private final FileMetadataRepository repo;

    public FilesController(UploadService uploadService,
                           DownloadService downloadService,
                           PreviewService previewService,
                           PermissionService permissionService,
                           FileMetadataRepository repo) {
        this.uploadService = uploadService;
        this.downloadService = downloadService;
        this.previewService = previewService;
        this.permissionService = permissionService;
        this.repo = repo;
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ApiResponse<Map<String,Object>> upload(@RequestParam("file") MultipartFile file,
                                                  @RequestHeader("X-USER-ID") String ownerId,
                                                  @RequestHeader(value = "X-REQUEST-ID", required = false) String requestId) throws Exception {
        UploadService.Result res = uploadService.upload(ownerId, file);
        Map<String,Object> data = new HashMap<>();
        data.put("metadata", res.metadata());
        data.put("uploadId", res.uploadId());
        return ApiResponse.ok(data, requestId);
    }

    @PostMapping(path = "/batch", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ApiResponse<List<Map<String,Object>>> uploadBatch(@RequestParam("files") MultipartFile[] files,
                                                             @RequestHeader("X-USER-ID") String ownerId,
                                                             @RequestHeader(value = "X-REQUEST-ID", required = false) String requestId) throws Exception {
        List<Map<String,Object>> list = new ArrayList<>();
        for (MultipartFile f : files) {
            UploadService.Result res = uploadService.upload(ownerId, f);
            Map<String,Object> data = new HashMap<>();
            data.put("metadata", res.metadata());
            data.put("uploadId", res.uploadId());
            list.add(data);
        }
        return ApiResponse.ok(list, requestId);
    }

    @GetMapping("/{id}")
    public ResponseEntity<byte[]> download(@PathVariable Long id,
                                           @RequestHeader(value = "Range", required = false) String range,
                                           @RequestHeader("X-USER-ID") String requesterId,
                                           @RequestParam(value = "sig", required = false) String sig,
                                           @RequestParam(value = "exp", required = false) Long exp) throws Exception {
        FileMetadata meta = repo.findById(id).orElseThrow();
        if (!permissionService.canAccess(meta, requesterId)) {
            // 支持签名链接访问
            if (sig == null || exp == null || Instant.now().getEpochSecond() > exp) {
                throw new SecurityException("访问受限");
            }
            String base = id + ":" + exp;
            String expected = SignatureUtils.hmacSha256("change-me-secret", base);
            if (!expected.equals(sig)) throw new SecurityException("签名校验失败");
        }
        return downloadService.download(id, range);
    }

    @GetMapping("/{id}/preview")
    public ResponseEntity<byte[]> preview(@PathVariable Long id,
                                          @RequestHeader("X-USER-ID") String requesterId) throws Exception {
        FileMetadata meta = repo.findById(id).orElseThrow();
        if (!permissionService.canAccess(meta, requesterId)) throw new SecurityException("访问受限");
        byte[] bytes = previewService.preview(id);
        return ResponseEntity.ok().header(HttpHeaders.CONTENT_TYPE, meta.getContentType()).body(bytes);
    }

    @GetMapping("/{id}/metadata")
    public ApiResponse<FileMetadata> metadata(@PathVariable Long id,
                                              @RequestHeader(value = "X-REQUEST-ID", required = false) String requestId,
                                              @RequestHeader("X-USER-ID") String requesterId) {
        FileMetadata meta = repo.findById(id).orElseThrow();
        if (!permissionService.canAccess(meta, requesterId)) throw new SecurityException("访问受限");
        return ApiResponse.ok(meta, requestId);
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id,
                                    @RequestHeader(value = "X-REQUEST-ID", required = false) String requestId,
                                    @RequestHeader("X-USER-ID") String requesterId) {
        FileMetadata meta = repo.findById(id).orElseThrow();
        if (!permissionService.canAccess(meta, requesterId)) throw new SecurityException("访问受限");
        meta.setStatus("deleted");
        meta.setUpdatedAt(Instant.now());
        repo.save(meta);
        return ApiResponse.ok(null, requestId);
    }

    @GetMapping
    public ApiResponse<List<FileMetadata>> list(@RequestHeader("X-USER-ID") String ownerId,
                                                @RequestHeader(value = "X-REQUEST-ID", required = false) String requestId) {
        return ApiResponse.ok(repo.findByOwnerId(ownerId), requestId);
    }
}
