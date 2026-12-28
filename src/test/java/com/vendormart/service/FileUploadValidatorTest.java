package com.vendormart.service;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.*;

class FileUploadValidatorTest {

    private final FileUploadValidator validator = new FileUploadValidator();

    @Test
    void acceptsValidPngImage() throws Exception {
        BufferedImage img = new BufferedImage(10, 10, BufferedImage.TYPE_INT_RGB);
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        ImageIO.write(img, "png", out);

        MockMultipartFile file = new MockMultipartFile(
                "bannerFile", "../../my banner!.png", "image/png", out.toByteArray());

        FileUploadValidator.ValidatedUpload result = validator.validateImage(file);
        assertEquals("image/png", result.contentType());
        assertEquals("my_banner_.png", result.safeFilename());
        assertTrue(result.data().length > 0);
    }

    @Test
    void rejectsSpoofedNonImageWithFakeMimeHeader() {
        byte[] fakeScript = "<script>alert('xss')</script>".getBytes(StandardCharsets.UTF_8);
        MockMultipartFile file = new MockMultipartFile(
                "bannerFile", "evil.png", "image/png", fakeScript);

        assertThrows(IllegalArgumentException.class, () -> validator.validateImage(file));
    }

    @Test
    void rejectsDisallowedExtension() {
        MockMultipartFile file = new MockMultipartFile(
                "bannerFile", "shell.php", "image/jpeg", new byte[]{1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12});

        assertThrows(IllegalArgumentException.class, () -> validator.validateImage(file));
    }

    @Test
    void sanitizesPathTraversalFilenames() {
        assertEquals("banner.jpg", validator.sanitizeFilename(""));
        assertEquals("passwd.png", validator.sanitizeFilename("..\\..\\etc\\passwd.png"));
    }
}
