package com.example.photos.web;

import com.example.photos.service.ProgressService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/progress")
public class ProgressController {
    private final ProgressService progressService;

    public ProgressController(ProgressService progressService) {
        this.progressService = progressService;
    }

    @GetMapping("/{uploadId}")
    public ApiResponse<ProgressService.Progress> get(@PathVariable String uploadId,
                                                     @RequestHeader(value = "X-REQUEST-ID", required = false) String requestId) {
        return ApiResponse.ok(progressService.get(uploadId), requestId);
    }
}
