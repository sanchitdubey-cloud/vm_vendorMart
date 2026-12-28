package com.vendormart.service;

import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.Locale;
import java.util.Set;

/**
 * Hardened image upload validator:
 * - Size limit (5 MB)
 * - Allowed MIME types & file extensions
 * - Magic-byte file signature inspection (blocks renamed executables/scripts/HTML)
 * - ImageIO decode verification for JPG/PNG
 * - Filename sanitization against path traversal
 */
@Component
public class FileUploadValidator {

    public static final long MAX_BYTES = 5L * 1024L * 1024L;
    private static final int MAX_DIMENSION_PX = 8000;

    private static final Set<String> ALLOWED_MIME_TYPES = Set.of(
            "image/jpeg", "image/jpg", "image/png", "image/webp"
    );
    private static final Set<String> ALLOWED_EXTENSIONS = Set.of(
            "jpg", "jpeg", "png", "webp"
    );

    public ValidatedUpload validateImage(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Please choose an image file to upload.");
        }
        if (file.getSize() > MAX_BYTES) {
            throw new IllegalArgumentException("Banner image must be 5 MB or smaller.");
        }

        String rawMime = file.getContentType() == null ? "" : file.getContentType().toLowerCase(Locale.ROOT).trim();
        if (!ALLOWED_MIME_TYPES.contains(rawMime)) {
            throw new IllegalArgumentException("Unsupported image format. Upload JPG, PNG, or WebP.");
        }

        String safeName = sanitizeFilename(file.getOriginalFilename());
        String ext = extractExtension(safeName);
        if (!ALLOWED_EXTENSIONS.contains(ext)) {
            throw new IllegalArgumentException("Invalid file extension '." + ext + "'. Allowed: jpg, jpeg, png, webp.");
        }

        byte[] bytes;
        try {
            bytes = file.getBytes();
        } catch (IOException ex) {
            throw new IllegalStateException("Failed to read uploaded banner file: " + ex.getMessage(), ex);
        }

        String detectedMime = detectMimeByMagicBytes(bytes);
        if (detectedMime == null) {
            throw new IllegalArgumentException("Uploaded file content does not match a valid JPG, PNG, or WebP image.");
        }

        // Decode check for JPEG/PNG via standard JDK ImageIO (WebP has no built-in JDK decoder)
        if ("image/jpeg".equals(detectedMime) || "image/png".equals(detectedMime)) {
            verifyDecodableImage(bytes);
        }

        return new ValidatedUpload(detectedMime, bytes, safeName);
    }

    public String sanitizeFilename(String originalFilename) {
        if (originalFilename == null || originalFilename.isBlank()) {
            return "banner.jpg";
        }
        // Strip any directory components (Windows or Unix)
        String base = originalFilename.replace('\\', '/');
        int lastSlash = base.lastIndexOf('/');
        if (lastSlash >= 0) {
            base = base.substring(lastSlash + 1);
        }
        // Allow only safe filename characters
        base = base.replaceAll("[^a-zA-Z0-9._-]", "_");
        if (base.isBlank() || base.startsWith(".")) {
            return "banner.jpg";
        }
        return base.length() > 160 ? base.substring(base.length() - 160) : base;
    }

    public String detectMimeByMagicBytes(byte[] bytes) {
        if (bytes == null || bytes.length < 12) {
            return null;
        }
        // JPEG: FF D8 FF
        if ((bytes[0] & 0xFF) == 0xFF && (bytes[1] & 0xFF) == 0xD8 && (bytes[2] & 0xFF) == 0xFF) {
            return "image/jpeg";
        }
        // PNG: 89 50 4E 47 0D 0A 1A 0A
        if ((bytes[0] & 0xFF) == 0x89 && bytes[1] == 0x50 && bytes[2] == 0x4E && bytes[3] == 0x47
                && bytes[4] == 0x0D && bytes[5] == 0x0A && bytes[6] == 0x1A && bytes[7] == 0x0A) {
            return "image/png";
        }
        // WebP: "RIFF" ???? "WEBP"
        if (bytes[0] == 'R' && bytes[1] == 'I' && bytes[2] == 'F' && bytes[3] == 'F'
                && bytes[8] == 'W' && bytes[9] == 'E' && bytes[10] == 'B' && bytes[11] == 'P') {
            return "image/webp";
        }
        return null;
    }

    private void verifyDecodableImage(byte[] bytes) {
        try {
            BufferedImage img = ImageIO.read(new ByteArrayInputStream(bytes));
            if (img == null) {
                throw new IllegalArgumentException("Uploaded file appears corrupted or is not a readable image.");
            }
            if (img.getWidth() <= 0 || img.getHeight() <= 0
                    || img.getWidth() > MAX_DIMENSION_PX || img.getHeight() > MAX_DIMENSION_PX) {
                throw new IllegalArgumentException("Image dimensions must be between 1×1 and 8000×8000 pixels.");
            }
        } catch (IOException ex) {
            throw new IllegalArgumentException("Unable to decode uploaded image: " + ex.getMessage(), ex);
        }
    }

    private String extractExtension(String filename) {
        int idx = filename.lastIndexOf('.');
        if (idx < 0 || idx == filename.length() - 1) {
            return "";
        }
        return filename.substring(idx + 1).toLowerCase(Locale.ROOT);
    }

    public record ValidatedUpload(String contentType, byte[] data, String safeFilename) {}
}
