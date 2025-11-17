package com.example.photos;

import com.example.photos.model.FileMetadata;
import com.example.photos.service.UploadService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.mock.web.MockMultipartFile;

@SpringBootTest
@TestPropertySource(properties = {
        "app.storage.root=./target/photos",
        "app.storage.temp=./target/photos/tmp",
        "app.whitelist-mime[0]=image/jpeg"
})
public class UploadServiceTests {

    @Autowired
    private UploadService uploadService;

    @Test
    void testUploadJpeg() throws Exception {
        byte[] jpegHeader = new byte[]{(byte)0xFF, (byte)0xD8, (byte)0xFF, 0x00};
        MultipartFile file = new MockMultipartFile("file", "test.jpg", "image/jpeg", jpegHeader);
        UploadService.Result res = uploadService.upload("u1", file);
        FileMetadata meta = res.metadata();
        Assertions.assertNotNull(meta.getId());
        Assertions.assertEquals("image/jpeg", meta.getContentType());
    }
}
