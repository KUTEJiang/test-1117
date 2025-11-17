package com.example.photos;

import com.example.photos.model.FileMetadata;
import com.example.photos.repo.FileMetadataRepository;
import com.example.photos.service.DownloadService;
import com.example.photos.service.UploadService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.TestPropertySource;

@SpringBootTest
@TestPropertySource(properties = {
        "app.storage.root=./target/photos",
        "app.storage.temp=./target/photos/tmp",
        "app.whitelist-mime[0]=image/jpeg"
})
public class DownloadRangeTests {

    @Autowired
    private UploadService uploadService;
    @Autowired
    private DownloadService downloadService;
    @Autowired
    private FileMetadataRepository repo;

    @Test
    void testRangeDownload() throws Exception {
        byte[] jpegBytes = new byte[]{(byte)0xFF, (byte)0xD8, (byte)0xFF, 0x00, 0x11, 0x22};
        MockMultipartFile file = new MockMultipartFile("file", "r.jpg", "image/jpeg", jpegBytes);
        UploadService.Result res = uploadService.upload("u1", file);
        Long id = res.metadata().getId();

        ResponseEntity<byte[]> rangeResp = downloadService.download(id, "bytes=0-1");
        Assertions.assertEquals(206, rangeResp.getStatusCode().value());
        Assertions.assertEquals(2, rangeResp.getBody().length);
    }
}
